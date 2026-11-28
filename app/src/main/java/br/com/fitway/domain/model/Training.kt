package br.com.fitway.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

data class WorkoutSession(
    val id: Long = 0,
    val workoutId: Long,
    val date: LocalDate,
    val startedAt: Long,
    val finishedAt: Long,
    val completedSteps: Int,
    val totalSteps: Int,
    val durationSeconds: Int,
    val calories: Int,
) {
    val fraction: Float get() = if (totalSteps <= 0) 0f else (completedSteps.toFloat() / totalSteps).coerceIn(0f, 1f)
}

data class ScheduledWorkout(
    val scheduleId: Long,
    val date: LocalDate,
    val workout: Workout,
    val progress: Float,
    val weeklyPlanId: Long? = null,
) {
    val isDone: Boolean get() = progress >= 1f
}

data class WeeklyPlan(
    val id: Long,
    val workoutId: Long,
    val dayOfWeek: DayOfWeek,
    val startDate: LocalDate,
)

fun historyStart(today: LocalDate): LocalDate = today.withDayOfMonth(1).minusMonths(1)

enum class PartOfDay {
    MORNING,

    AFTERNOON,

    EVENING,
    ;

    companion object {
        val starts: List<LocalTime> = listOf(LocalTime.of(5, 0), LocalTime.of(12, 0), LocalTime.of(18, 0))

        fun of(time: LocalTime): PartOfDay = when {
            time < starts[0] -> EVENING
            time < starts[1] -> MORNING
            time < starts[2] -> AFTERNOON
            else -> EVENING
        }
    }
}

enum class DayStatus {
    REST,

    PLANNED,

    DONE,

    MISSED,
}

data class DayPlan(
    val date: LocalDate,
    val scheduled: List<ScheduledWorkout>,
    val sessions: List<WorkoutSession>,
) {
    val caloriesBurned: Int get() = sessions.sumOf { it.calories }
    val trainingSeconds: Int get() = sessions.sumOf { it.durationSeconds }
    val plannedSeconds: Int get() = scheduled.sumOf { it.workout.durationMinutes * 60 }

    val trainingProgress: Float
        get() = when {
            plannedSeconds > 0 ->
                (scheduled.sumOf { it.progress.toDouble() * it.workout.durationMinutes * 60 } / plannedSeconds).toFloat().coerceIn(0f, 1f)
            trainingSeconds > 0 -> 1f
            else -> 0f
        }

    val scheduleProgress: Float
        get() = if (scheduled.isEmpty()) 0f else scheduled.sumOf { it.progress.toDouble() }.toFloat() / scheduled.size

    val nextPending: ScheduledWorkout? get() = scheduled.firstOrNull { !it.isDone }

    fun status(today: LocalDate): DayStatus = when {
        scheduled.isEmpty() -> if (sessions.any { it.fraction >= 1f }) DayStatus.DONE else DayStatus.REST
        scheduled.all { it.isDone } -> DayStatus.DONE
        date.isBefore(today) -> DayStatus.MISSED
        else -> DayStatus.PLANNED
    }

    companion object {
        fun of(
            date: LocalDate,
            schedules: List<Pair<Long, Workout>>,
            sessions: List<WorkoutSession>,
            weeklyPlanIds: Map<Long, Long> = emptyMap(),
        ): DayPlan {
            val daySessions = sessions.filter { it.date == date }
            val best = daySessions.groupBy { it.workoutId }.mapValues { (_, list) -> list.maxOf { it.fraction } }
            return DayPlan(
                date = date,
                scheduled = schedules.map { (scheduleId, workout) ->
                    ScheduledWorkout(scheduleId, date, workout, progress = best[workout.id] ?: 0f, weeklyPlanId = weeklyPlanIds[scheduleId])
                },
                sessions = daySessions,
            )
        }
    }
}

data class GoogleAccount(val name: String, val email: String)

data class UserProfile(
    val account: GoogleAccount? = null,
    val preferredEnvironment: TrainingEnvironment = TrainingEnvironment.GYM,
    val waterGoal: Int = 8,
    val onboardingDone: Boolean = false,
    val remindersEnabled: Boolean = true,
    val reminderMinutes: Int = DEFAULT_REMINDER_MINUTES,
    val localName: String = "",
) {
    val displayName: String get() = account?.name ?: localName

    val isIdentified: Boolean get() = account != null || localName.isNotBlank()

    val firstName: String get() = displayName.trim().substringBefore(' ')

    companion object {
        const val DEFAULT_REMINDER_MINUTES = 7 * 60
        const val MAX_NAME_LENGTH = 40

        fun limitName(text: String): String {
            val cut = text.take(MAX_NAME_LENGTH)
            return if (cut.lastOrNull()?.isHighSurrogate() == true) cut.dropLast(1) else cut
        }
    }
}
