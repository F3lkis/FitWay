package br.com.fitway.domain.model

import br.com.fitway.data.catalog.WorkoutCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

class MonthlyReviewTest {

    private val month = YearMonth.of(2026, 11)
    private val today = LocalDate.of(2026, 11, 24)
    private val pushups = WorkoutCatalog.byKey("flexoes")
    private val squat = WorkoutCatalog.byKey("agachamento")

    private fun session(workout: Workout, date: LocalDate, fraction: Float, seconds: Int, calories: Int) = WorkoutSession(
        workoutId = workout.id,
        date = date,
        startedAt = 0,
        finishedAt = 0,
        completedSteps = (workout.totalSteps * fraction).toInt(),
        totalSteps = workout.totalSteps,
        durationSeconds = seconds,
        calories = calories,
    )

    private fun day(dayOfMonth: Int, scheduled: List<Workout>, vararg sessions: WorkoutSession): DayPlan {
        val date = month.atDay(dayOfMonth)
        return DayPlan.of(date, scheduled.mapIndexed { index, workout -> dayOfMonth * 10L + index to workout }, sessions.toList())
    }

    @Test
    fun summarizesSessionsStreakFavoriteAndAgenda() {
        val days = listOf(
            day(2, listOf(pushups), session(pushups, month.atDay(2), 0.5f, 300, 20), session(pushups, month.atDay(2), 1f, 600, 40)),
            day(3, listOf(squat), session(squat, month.atDay(3), 1f, 900, 60)),
            day(4, listOf(pushups), session(pushups, month.atDay(4), 0.4f, 200, 15)),
            day(9, listOf(pushups, squat), session(pushups, month.atDay(9), 1f, 600, 40)),
            day(10, listOf(squat)),
            day(30, listOf(squat)),
        )

        val review = MonthlyReview.of(month, days, today)

        assertEquals(3, review.completedWorkouts)
        assertEquals(4, review.activeDays)
        assertEquals(300 + 600 + 900 + 200 + 600, review.trainingSeconds)
        assertEquals(20 + 40 + 60 + 15 + 40, review.calories)
        assertEquals(pushups.id, review.favoriteWorkoutId)
        assertEquals(3, review.favoriteWorkoutDays)
        assertEquals(3, review.longestStreak)
        assertEquals(DayOfWeek.MONDAY, review.strongestWeekday)
        assertEquals(6, review.plannedWorkouts)
        assertEquals(3, review.plannedDone)
    }

    @Test
    fun ignoresDaysFromOtherMonthsAndHandlesAnEmptyMonth() {
        val october = DayPlan.of(
            LocalDate.of(2026, 10, 31),
            listOf(1L to pushups),
            listOf(session(pushups, LocalDate.of(2026, 10, 31), 1f, 600, 40)),
        )

        val review = MonthlyReview.of(month, listOf(october), today)

        assertFalse(review.hasActivity)
        assertEquals(0, review.completedWorkouts)
        assertEquals(0, review.longestStreak)
        assertNull(review.favoriteWorkoutId)
        assertNull(review.strongestWeekday)
        assertEquals(0, review.plannedWorkouts)
    }

    @Test
    fun partOfDayFollowsTheLocalClock() {
        assertEquals(PartOfDay.EVENING, PartOfDay.of(LocalTime.of(4, 59)))
        assertEquals(PartOfDay.MORNING, PartOfDay.of(LocalTime.of(5, 0)))
        assertEquals(PartOfDay.MORNING, PartOfDay.of(LocalTime.of(11, 59)))
        assertEquals(PartOfDay.AFTERNOON, PartOfDay.of(LocalTime.of(12, 0)))
        assertEquals(PartOfDay.AFTERNOON, PartOfDay.of(LocalTime.of(17, 59)))
        assertEquals(PartOfDay.EVENING, PartOfDay.of(LocalTime.of(18, 0)))
    }

    @Test
    fun historyKeepsThePreviousMonthWhole() {
        assertEquals(LocalDate.of(2026, 10, 1), historyStart(today))
        assertEquals(LocalDate.of(2025, 12, 1), historyStart(LocalDate.of(2026, 1, 31)))
    }
}
