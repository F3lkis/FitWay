package br.com.fitway.data

import br.com.fitway.data.catalog.CatalogSeeder
import br.com.fitway.data.catalog.WorkoutCatalog
import br.com.fitway.data.local.FitWayDatabase
import br.com.fitway.domain.model.DayStatus
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.domain.model.WorkoutSession
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TrainingRepositoryTest {

    private val today = LocalDate.of(2026, 11, 24)
    private val clock = Clock.fixed(today.atTime(12, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
    private val database = FitWayDatabase.inMemory(RuntimeEnvironment.getApplication())
    private val training = TrainingRepository(database.trainingDao(), clock)
    private val workouts = WorkoutRepository(database.workoutDao(), api = FakeApi.instance)
    private val seeder = CatalogSeeder(database, training)

    @After
    fun tearDown() = database.close()

    private suspend fun workout(catalogKey: String): Workout =
        workouts.findWorkout(requireNotNull(database.workoutDao().idOfCatalogKey(catalogKey)))!!

    @Test
    fun seedingCreatesCatalogAndStarterPlanOnce() = runBlocking {
        seeder.seedIfNeeded()
        seeder.seedIfNeeded()

        assertEquals(WorkoutCatalog.workouts.size, database.workoutDao().catalogCount())
        val todayPlan = training.observeDay(today).first()
        assertEquals(listOf("Flexões", "Agachamento", "Prancha"), todayPlan.scheduled.map { it.workout.title })
        assertEquals(4, workouts.observeByKind(WorkoutKind.CHALLENGE).first().size)
        assertEquals(null, training.profile().account)
        assertTrue(training.profile().remindersEnabled)
        assertEquals(7 * 60, training.profile().reminderMinutes)
    }

    @Test
    fun seedingUpdatesRoutinesChangedSinceTheInstalledVersion() = runBlocking {
        seeder.seedIfNeeded()
        val biceps = workout("biceps")
        database.workoutDao().saveWithExercises(
            biceps.copy(rounds = 4, goal = "48 roscas", exercises = biceps.exercises.take(1)).toEntity(updatedAt = 0),
            biceps.exercises.take(1).map { it.toEntity() },
        )
        assertEquals(4, workout("biceps").rounds)

        seeder.seedIfNeeded()

        val updated = workout("biceps")
        assertEquals(biceps.id, updated.id)
        assertEquals(8, updated.rounds)
        assertEquals(3, updated.exercises.size)
    }

    @Test
    fun schedulingTheSameWorkoutTwiceOnADayIsIgnored() = runBlocking {
        seeder.seedIfNeeded()
        val legs = workout("treino-de-pernas")
        val friday = today.plusDays(3)

        assertTrue(training.schedule(legs.id, friday))
        assertFalse(training.schedule(legs.id, friday))
        assertEquals(1, training.observeDay(friday).first().scheduled.count { it.workout.id == legs.id })
    }

    @Test
    fun sessionsUpdateProgressCaloriesAndStatus() = runBlocking {
        seeder.seedIfNeeded()
        val pushups = workout("flexoes")
        val half = pushups.totalSteps / 2

        training.recordSession(pushups, half, pushups.totalSteps, stepsThisRun = half, durationSeconds = 300, startedAt = 0)
        var day = training.observeDay(today).first()
        assertEquals(half.toFloat() / pushups.totalSteps, day.scheduled.first { it.workout.id == pushups.id }.progress, 0.001f)
        assertEquals(DayStatus.PLANNED, day.status(today))
        assertEquals(half, training.completedStepsToday(pushups.id, pushups.totalSteps))

        val rest = pushups.totalSteps - half
        training.recordSession(pushups, pushups.totalSteps, pushups.totalSteps, stepsThisRun = rest, durationSeconds = 300, startedAt = 0)
        day = training.observeDay(today).first()
        assertTrue(day.scheduled.first { it.workout.id == pushups.id }.isDone)
        assertEquals(pushups.calories, day.caloriesBurned)
        assertEquals(600, day.trainingSeconds)
        val plannedTotal = day.scheduled.sumOf { it.workout.durationMinutes }
        assertEquals(pushups.durationMinutes.toFloat() / plannedTotal, day.trainingProgress, 0.001f)
    }

    @Test
    fun dayIsDoneWhenAllScheduledWorkoutsAreCompleteAndMissedWhenPastAndPending() = runBlocking {
        seeder.seedIfNeeded()
        val yesterday = today.minusDays(1)
        training.schedule(workout("abdominais").id, yesterday)
        assertEquals(DayStatus.MISSED, training.observeDay(yesterday).first().status(today))

        for (scheduled in training.observeDay(today).first().scheduled) {
            val total = scheduled.workout.totalSteps
            training.recordSession(scheduled.workout, total, total, total, 60, 0)
        }
        assertEquals(DayStatus.DONE, training.observeDay(today).first().status(today))
        assertEquals(DayStatus.REST, training.observeDay(today.plusDays(2)).first().status(today))
    }

    private suspend fun titlesOn(date: LocalDate): List<String> = training.observeDay(date).first().scheduled.map { it.workout.title }

    @Test
    fun weeklyPlanRepeatsOnTheSameWeekdayAndKeepsRemovedDaysRemoved() = runBlocking {
        seeder.seedIfNeeded()
        val biceps = workout("biceps")
        val friday = today.plusDays(3)

        training.scheduleWeekly(biceps.id, friday)

        val month = training.observeDays(today, today.plusWeeks(4)).first()
        val bicepsDays = month.filter { day -> day.scheduled.any { it.workout.id == biceps.id } }.map { it.date }
        assertEquals(listOf(friday, friday.plusWeeks(1), friday.plusWeeks(2), friday.plusWeeks(3)), bicepsDays)
        assertTrue(month.flatMap { it.scheduled }.filter { it.workout.id == biceps.id }.all { it.weeklyPlanId != null })

        val nextWeek = training.observeDay(friday.plusWeeks(1)).first().scheduled.single { it.workout.id == biceps.id }
        training.unschedule(nextWeek.scheduleId)
        assertFalse("Bíceps" in titlesOn(friday.plusWeeks(1)))
        assertTrue("Bíceps" in titlesOn(friday.plusWeeks(10)))
        assertFalse("Bíceps" in titlesOn(friday.plusWeeks(1)))

        training.scheduleWeekly(biceps.id, friday)
        assertEquals(1, database.trainingDao().observeWeeklyPlans().first().size)
    }

    @Test
    fun stoppingAWeeklyPlanRemovesTheDayAndTheFollowingOnesButKeepsThePast() = runBlocking {
        seeder.seedIfNeeded()
        val biceps = workout("biceps")
        training.scheduleWeekly(biceps.id, today)
        val plan = training.observeWeeklyPlans().first().single()
        val nextWeek = today.plusWeeks(1)
        assertTrue("Bíceps" in titlesOn(nextWeek))

        training.stopWeekly(plan.id, nextWeek)

        assertTrue("Bíceps" in titlesOn(today))
        assertEquals(null, training.observeDay(today).first().scheduled.single { it.workout.id == biceps.id }.weeklyPlanId)
        assertFalse("Bíceps" in titlesOn(nextWeek))
        assertFalse("Bíceps" in titlesOn(today.plusWeeks(8)))
        assertTrue(training.observeWeeklyPlans().first().isEmpty())
    }

    @Test
    fun stoppingFromAPastDayNeverDeletesHistory() = runBlocking {
        seeder.seedIfNeeded()
        val biceps = workout("biceps")
        val lastWeek = today.minusWeeks(1)
        training.scheduleWeekly(biceps.id, lastWeek)
        assertTrue("Bíceps" in titlesOn(lastWeek))
        assertTrue("Bíceps" in titlesOn(today))

        training.stopWeekly(training.observeWeeklyPlans().first().single().id, lastWeek)

        assertTrue("Bíceps" in titlesOn(lastWeek))
        assertFalse("Bíceps" in titlesOn(today))
    }

    @Test
    fun stoppingKeepsDaysThatWereAlreadyTrained() = runBlocking {
        seeder.seedIfNeeded()
        val biceps = workout("biceps")
        training.scheduleWeekly(biceps.id, today)
        training.recordSession(biceps, biceps.totalSteps, biceps.totalSteps, biceps.totalSteps, 600, 0)

        training.stopWeekly(training.observeWeeklyPlans().first().single().id, today)

        val day = training.observeDay(today).first()
        assertTrue(day.scheduled.single { it.workout.id == biceps.id }.isDone)
        assertEquals(null, day.scheduled.single { it.workout.id == biceps.id }.weeklyPlanId)
        assertFalse("Bíceps" in titlesOn(today.plusWeeks(1)))
    }

    @Test
    fun weeklyPlanDoesNotTakeOverOneOffSchedules() = runBlocking {
        seeder.seedIfNeeded()
        val biceps = workout("biceps")
        val inTwoWeeks = today.plusWeeks(2)
        training.schedule(biceps.id, inTwoWeeks)

        training.scheduleWeekly(biceps.id, today)
        assertEquals(null, training.observeDay(inTwoWeeks).first().scheduled.single { it.workout.id == biceps.id }.weeklyPlanId)

        training.stopWeekly(training.observeWeeklyPlans().first().single().id, today.plusWeeks(1))
        assertTrue("Bíceps" in titlesOn(inTwoWeeks))
        assertFalse("Bíceps" in titlesOn(today.plusWeeks(3)))
    }

    @Test
    fun repeatingFromAnEarlierDayMovesThePlanStartBack() = runBlocking {
        seeder.seedIfNeeded()
        val biceps = workout("biceps")
        training.scheduleWeekly(biceps.id, today.plusWeeks(2))
        assertFalse("Bíceps" in titlesOn(today.plusWeeks(1)))

        training.scheduleWeekly(biceps.id, today)

        val plan = training.observeWeeklyPlans().first().single()
        assertEquals(today, plan.startDate)
        for (week in 0L..3L) {
            val item = training.observeDay(today.plusWeeks(week)).first().scheduled.single { it.workout.id == biceps.id }
            assertEquals(plan.id, item.weeklyPlanId)
        }
    }

    @Test
    fun aDayWithACompletedUnscheduledWorkoutCountsAsDone() = runBlocking {
        seeder.seedIfNeeded()
        val biceps = workout("biceps")
        val tomorrow = today.plusDays(1)
        val sunday = today.plusDays(5)
        assertEquals(DayStatus.REST, training.observeDay(sunday).first().status(today))
        database.trainingDao().insertSession(
            WorkoutSession(
                workoutId = biceps.id,
                date = sunday,
                startedAt = 0,
                finishedAt = 0,
                completedSteps = biceps.totalSteps,
                totalSteps = biceps.totalSteps,
                durationSeconds = 600,
                calories = biceps.calories,
            ).toEntity(),
        )
        assertEquals(DayStatus.DONE, training.observeDay(sunday).first().status(today))
        assertEquals(DayStatus.PLANNED, training.observeDay(tomorrow).first().status(today))
    }

    @Test
    fun historyOlderThanThePreviousMonthIsPurged() = runBlocking {
        seeder.seedIfNeeded()
        val pushups = workout("flexoes")
        val firstKept = LocalDate.of(2026, 10, 1)
        val lastDropped = firstKept.minusDays(1)
        for (date in listOf(lastDropped, firstKept)) {
            training.schedule(pushups.id, date)
            training.changeWater(date, +2, goal = 8)
        }
        database.trainingDao().insertSession(
            WorkoutSession(
                workoutId = pushups.id,
                date = lastDropped,
                startedAt = 0,
                finishedAt = 0,
                completedSteps = 1,
                totalSteps = 1,
                durationSeconds = 60,
                calories = 10,
            ).toEntity(),
        )

        training.purgeHistory()

        assertTrue(training.observeDay(lastDropped).first().let { it.scheduled.isEmpty() && it.sessions.isEmpty() })
        assertEquals(0, training.observeWaterCups(lastDropped).first())
        assertEquals(listOf("Flexões"), titlesOn(firstKept))
        assertEquals(2, training.observeWaterCups(firstKept).first())
    }

    @Test
    fun weeklyPlansAreNotRebuiltBeforeTheKeptHistory() = runBlocking {
        seeder.seedIfNeeded()
        val biceps = workout("biceps")
        training.scheduleWeekly(biceps.id, LocalDate.of(2026, 9, 1))

        assertTrue(training.observeDays(LocalDate.of(2026, 9, 2), LocalDate.of(2026, 9, 30)).first().all { it.scheduled.isEmpty() })
        assertTrue("Bíceps" in titlesOn(LocalDate.of(2026, 10, 6)))
    }

    @Test
    fun signingInWithANameTrimsItAndSigningOutClearsIt() = runBlocking {
        seeder.seedIfNeeded()
        assertFalse(training.profile().isIdentified)
        assertFalse(training.signInWithName("   "))
        assertFalse(training.profile().isIdentified)

        assertTrue(training.signInWithName("  Ana   Maria  Lima "))
        assertEquals("Ana Maria Lima", training.profile().displayName)
        assertEquals("Ana", training.profile().firstName)
        assertEquals(null, training.profile().account)

        assertTrue(training.signInWithName("x".repeat(80)))
        assertEquals(40, training.profile().displayName.length)

        training.signOut()
        assertFalse(training.profile().isIdentified)
    }

    @Test
    fun waterIsCappedBetweenZeroAndGoal() = runBlocking {
        repeat(10) { training.changeWater(today, +1, goal = 8) }
        assertEquals(8, training.observeWaterCups(today).first())
        repeat(10) { training.changeWater(today, -1, goal = 8) }
        assertEquals(0, training.observeWaterCups(today).first())
    }
}
