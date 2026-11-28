package br.com.fitway.data

import br.com.fitway.data.local.TrainingDao
import br.com.fitway.data.local.entity.ScheduleEntity
import br.com.fitway.data.local.entity.WaterEntity
import br.com.fitway.data.local.entity.WeeklyPlanEntity
import br.com.fitway.domain.model.DayPlan
import br.com.fitway.domain.model.GoogleAccount
import br.com.fitway.domain.model.PartOfDay
import br.com.fitway.domain.model.TrainingEnvironment
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.domain.model.WeeklyPlan
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutSession
import br.com.fitway.domain.model.historyStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.LocalDate
import kotlin.math.roundToInt

class TrainingRepository(
    private val dao: TrainingDao,
    private val clock: Clock,
) {

    fun today(): LocalDate = LocalDate.now(clock)

    fun observeToday(): Flow<LocalDate> = clock.todayFlow()

    fun observePartOfDay(): Flow<PartOfDay> = clock.partOfDayFlow()

    private fun nowMillis(): Long = clock.millis()

    private val weeklyPlansLock = Mutex()

    fun observeDays(from: LocalDate, to: LocalDate): Flow<List<DayPlan>> =
        combine(
            dao.observeSchedules(from.toEpochDay(), to.toEpochDay()),
            dao.observeSessions(from.toEpochDay(), to.toEpochDay()),
        ) { schedules, sessionEntities ->
            val sessions = sessionEntities.map { it.toDomain() }
            val byDay = schedules.groupBy { it.schedule.epochDay }
            generateSequence(from) { it.plusDays(1) }
                .takeWhile { !it.isAfter(to) }
                .map { date ->
                    val rows = byDay[date.toEpochDay()].orEmpty()
                    val weeklyPlanIds = rows.mapNotNull { row -> row.schedule.weeklyPlanId?.let { row.schedule.id to it } }.toMap()
                    DayPlan.of(date, rows.map { it.schedule.id to it.workout.toDomain() }, sessions, weeklyPlanIds)
                }
                .toList()
        }.onStart { extendWeeklyPlans(to) }.distinctUntilChanged()

    fun observeWeeklyPlans(): Flow<List<WeeklyPlan>> = dao.observeWeeklyPlans().map { list -> list.map { it.toDomain() } }

    private suspend fun <T> withWeeklyPlansLock(block: suspend () -> T): T =
        withContext(Dispatchers.IO) { weeklyPlansLock.withLock { block() } }

    suspend fun scheduleWeekly(workoutId: Long, firstDate: LocalDate) {
        withWeeklyPlansLock {
            val dayOfWeek = firstDate.dayOfWeek.value
            val firstDay = firstDate.toEpochDay()
            dao.insertWeeklyPlan(
                WeeklyPlanEntity(
                    workoutId = workoutId,
                    dayOfWeek = dayOfWeek,
                    startEpochDay = firstDay,
                    generatedUntil = firstDay - 1,
                    createdAt = nowMillis(),
                ),
            )
            val plan = dao.weeklyPlan(workoutId, dayOfWeek) ?: return@withWeeklyPlansLock
            val days = if (firstDay < plan.startEpochDay) (firstDay until plan.startEpochDay step 7).toList() else listOf(firstDay)
            dao.moveWeeklyPlanStart(plan.id, firstDay)
            dao.insertSchedules(days.map { ScheduleEntity(workoutId = workoutId, epochDay = it, createdAt = nowMillis(), weeklyPlanId = plan.id) })
            dao.linkSchedules(plan.id, workoutId, days)
        }
        extendWeeklyPlans(firstDate.plusWeeks(WEEKLY_PLAN_HORIZON_WEEKS))
    }

    suspend fun stopWeekly(planId: Long, from: LocalDate) = withWeeklyPlansLock {
        dao.deleteWeeklyPlan(planId)
        dao.deleteWeeklySchedulesFrom(planId, maxOf(from, today()).toEpochDay())
        dao.unlinkSchedules(planId)
    }

    private suspend fun extendWeeklyPlans(until: LocalDate) = withWeeklyPlansLock {
        val untilDay = until.toEpochDay()
        val earliest = historyStart(today()).toEpochDay()
        for (plan in dao.weeklyPlansBehind(untilDay)) {
            val from = maxOf(plan.generatedUntil + 1, plan.startEpochDay, earliest)
            val days = (from..untilDay).filter { LocalDate.ofEpochDay(it).dayOfWeek.value == plan.dayOfWeek }
            dao.insertSchedules(
                days.map { ScheduleEntity(workoutId = plan.workoutId, epochDay = it, createdAt = nowMillis(), weeklyPlanId = plan.id) },
            )
            dao.advanceWeeklyPlan(plan.id, untilDay)
        }
    }

    suspend fun purgeHistory() {
        val start = historyStart(today()).toEpochDay()
        dao.deleteSessionsBefore(start)
        dao.deleteSchedulesBefore(start)
        dao.deleteWaterBefore(start)
    }

    fun observeDay(date: LocalDate): Flow<DayPlan> = observeDays(date, date).map { it.single() }

    suspend fun completedStepsToday(workoutId: Long, totalSteps: Int): Int =
        dao.bestCompletedSteps(workoutId, today().toEpochDay(), totalSteps) ?: 0

    suspend fun schedule(workoutId: Long, date: LocalDate): Boolean =
        dao.insertSchedule(ScheduleEntity(workoutId = workoutId, epochDay = date.toEpochDay(), createdAt = nowMillis())) != -1L

    suspend fun schedule(entries: List<Pair<Long, LocalDate>>) =
        dao.insertSchedules(
            entries.map { (workoutId, date) ->
                ScheduleEntity(workoutId = workoutId, epochDay = date.toEpochDay(), createdAt = nowMillis())
            },
        )

    suspend fun unschedule(scheduleId: Long) = dao.deleteSchedule(scheduleId)

    suspend fun hasSchedules(): Boolean = dao.scheduleCount() > 0

    suspend fun recordSession(
        workout: Workout,
        completedSteps: Int,
        totalSteps: Int,
        stepsThisRun: Int,
        durationSeconds: Int,
        startedAt: Long,
    ) {
        if (stepsThisRun <= 0 && durationSeconds <= 0) return
        val calories = if (totalSteps <= 0) 0 else (workout.calories * stepsThisRun.toFloat() / totalSteps).roundToInt()
        dao.insertSession(
            WorkoutSession(
                workoutId = workout.id,
                date = today(),
                startedAt = startedAt,
                finishedAt = nowMillis(),
                completedSteps = completedSteps.coerceIn(0, totalSteps),
                totalSteps = totalSteps,
                durationSeconds = durationSeconds,
                calories = calories,
            ).toEntity(),
        )
    }

    fun observeWaterCups(date: LocalDate): Flow<Int> =
        dao.observeWater(date.toEpochDay()).map { it?.cups ?: 0 }

    suspend fun changeWater(date: LocalDate, delta: Int, goal: Int) {
        val current = dao.water(date.toEpochDay())?.cups ?: 0
        dao.upsertWater(WaterEntity(date.toEpochDay(), (current + delta).coerceIn(0, goal)))
    }

    fun observeProfile(): Flow<UserProfile> = dao.observeProfile().map { it?.toDomain() ?: UserProfile() }

    suspend fun profile(): UserProfile = dao.profile()?.toDomain() ?: UserProfile()

    suspend fun updateProfile(transform: (UserProfile) -> UserProfile) {
        dao.upsertProfile(transform(profile()).toEntity())
    }

    suspend fun setPreferredEnvironment(environment: TrainingEnvironment) =
        updateProfile { it.copy(preferredEnvironment = environment) }

    suspend fun completeOnboarding() = updateProfile { it.copy(onboardingDone = true) }

    suspend fun signIn(account: GoogleAccount) = updateProfile { it.copy(account = account, localName = "") }

    suspend fun signInWithName(name: String): Boolean {
        val cleanName = UserProfile.limitName(name.trim().replace(Regex("\\s+"), " ")).trim()
        if (cleanName.isEmpty()) return false
        updateProfile { it.copy(account = null, localName = cleanName) }
        return true
    }

    suspend fun signOut() = updateProfile { it.copy(account = null, localName = "") }

    suspend fun setReminder(enabled: Boolean, minutesOfDay: Int) =
        updateProfile { it.copy(remindersEnabled = enabled, reminderMinutes = minutesOfDay.coerceIn(0, 24 * 60 - 1)) }

    companion object {
        const val WEEKLY_PLAN_HORIZON_WEEKS = 4L
    }
}
