package br.com.fitway.ui.activity

import br.com.fitway.data.catalog.WorkoutCatalog
import br.com.fitway.domain.model.DayPlan
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.ui.components.weekStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class ActivityUiStateTest {

    private val today = LocalDate.of(2026, 11, 24)
    private val pushups = WorkoutCatalog.byKey("flexoes")
    private val week = (0L..6L).map { offset ->
        val date = weekStart(today).plusDays(offset)
        DayPlan.of(date, listOf(offset to pushups), emptyList())
    }

    @Test
    fun startButtonOpensTodaysNextPendingWorkout() {
        val state = activityUiState(today, today, week, waterCups = 0, profile = UserProfile())
        assertEquals(pushups.id, state.nextWorkoutId)
    }

    @Test
    fun calendarStopsAtTheFirstWeekOfTheKeptHistory() {
        assertEquals(true, activityUiState(today, today, week, waterCups = 0, profile = UserProfile()).canGoToPreviousWeek)
        val firstKeptWeek = (0L..6L).map { offset ->
            DayPlan.of(weekStart(LocalDate.of(2026, 10, 1)).plusDays(offset), emptyList(), emptyList())
        }
        val october = activityUiState(LocalDate.of(2026, 10, 1), today, firstKeptWeek, waterCups = 0, profile = UserProfile())
        assertEquals(false, october.canGoToPreviousWeek)
    }

    @Test
    fun otherDaysDoNotStartAWorkoutThatWouldBeRecordedAsToday() {
        val tomorrow = activityUiState(today.plusDays(1), today, week, waterCups = 0, profile = UserProfile())
        assertNull(tomorrow.nextWorkoutId)
    }
}
