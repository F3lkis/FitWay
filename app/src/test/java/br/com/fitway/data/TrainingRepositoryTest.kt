package br.com.fitway.data

import br.com.fitway.data.catalog.CatalogSeeder
import br.com.fitway.data.catalog.WorkoutCatalog
import br.com.fitway.data.local.FitWayDatabase
import br.com.fitway.domain.model.DayStatus
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind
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

    @Test
    fun waterIsCappedBetweenZeroAndGoal() = runBlocking {
        repeat(10) { training.changeWater(today, +1, goal = 8) }
        assertEquals(8, training.observeWaterCups(today).first())
        repeat(10) { training.changeWater(today, -1, goal = 8) }
        assertEquals(0, training.observeWaterCups(today).first())
    }
}
