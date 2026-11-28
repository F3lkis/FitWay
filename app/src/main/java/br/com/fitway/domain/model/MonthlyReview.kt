package br.com.fitway.domain.model

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

data class MonthlyReview(
    val month: YearMonth,
    val completedWorkouts: Int,
    val activeDays: Int,
    val trainingSeconds: Int,
    val calories: Int,
    val favoriteWorkoutId: Long?,
    val favoriteWorkoutDays: Int,
    val longestStreak: Int,
    val strongestWeekday: DayOfWeek?,
    val plannedWorkouts: Int,
    val plannedDone: Int,
) {
    val hasActivity: Boolean get() = activeDays > 0

    companion object {
        fun of(month: YearMonth, days: List<DayPlan>, today: LocalDate): MonthlyReview {
            val monthDays = days.filter { YearMonth.from(it.date) == month }.sortedBy { it.date }
            val sessions = monthDays.flatMap { it.sessions }
            val activeDates = monthDays.filter { it.sessions.isNotEmpty() }.map { it.date }
            val daysByWorkout = sessions.groupBy { it.workoutId }.mapValues { (_, list) -> list.map { it.date }.toSet() }
            val favorite = daysByWorkout.entries.maxWithOrNull(
                compareBy<Map.Entry<Long, Set<LocalDate>>> { it.value.size }
                    .thenBy { entry -> sessions.filter { it.workoutId == entry.key }.sumOf { it.durationSeconds } },
            )
            val planned = monthDays.filter { !it.date.isAfter(today) }.flatMap { it.scheduled }
            return MonthlyReview(
                month = month,
                completedWorkouts = monthDays.sumOf { day ->
                    day.sessions.groupBy { it.workoutId }.count { (_, list) -> list.maxOf { it.fraction } >= 1f }
                },
                activeDays = activeDates.size,
                trainingSeconds = sessions.sumOf { it.durationSeconds },
                calories = sessions.sumOf { it.calories },
                favoriteWorkoutId = favorite?.key,
                favoriteWorkoutDays = favorite?.value?.size ?: 0,
                longestStreak = longestStreak(activeDates),
                strongestWeekday = activeDates.groupingBy { it.dayOfWeek }.eachCount().maxByOrNull { it.value }?.key,
                plannedWorkouts = planned.size,
                plannedDone = planned.count { it.isDone },
            )
        }

        private fun longestStreak(sortedDates: List<LocalDate>): Int {
            var best = 0
            var current = 0
            var previous: LocalDate? = null
            for (date in sortedDates) {
                current = if (previous != null && previous.plusDays(1) == date) current + 1 else 1
                best = maxOf(best, current)
                previous = date
            }
            return best
        }
    }
}
