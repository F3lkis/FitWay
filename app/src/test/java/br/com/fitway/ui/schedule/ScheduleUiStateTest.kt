package br.com.fitway.ui.schedule

import br.com.fitway.data.catalog.WorkoutCatalog
import br.com.fitway.domain.model.DayPlan
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.domain.model.WeeklyPlan
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.ui.components.weekStart
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ScheduleUiStateTest {

    private val today = LocalDate.of(2026, 11, 24)
    private val catalog = WorkoutCatalog.withIds.filter { it.kind == WorkoutKind.WORKOUT }
    private val pushups = WorkoutCatalog.byKey("flexoes")
    private val week = (0L..6L).map { offset ->
        val date = weekStart(today).plusDays(offset)
        DayPlan.of(date, listOf(offset to pushups), emptyList(), weeklyPlanIds = mapOf(offset to 1L))
    }

    private fun state(date: LocalDate, repeat: Boolean, plans: List<WeeklyPlan>) =
        scheduleUiState(date, today, WorkoutKind.WORKOUT, week, catalog, UserProfile(), repeat, plans)

    private fun takenIds(state: ScheduleUiState) = state.suggestions.filter { it.isScheduled }.map { it.workoutId }

    @Test
    fun weeklyModeMarksOnlyWorkoutsAlreadyRepeatingOnThatDay() {
        val plan = WeeklyPlan(1L, pushups.id, today.dayOfWeek, today)
        val state = state(today, repeat = true, plans = listOf(plan))

        assertTrue(state.repeatWeekly)
        assertEquals(listOf(pushups.id), takenIds(state))
        assertEquals(1L, state.scheduled.single().weeklyPlanId)
    }

    @Test
    fun aPlanStartingLaterDoesNotBlockRepeatingEarlier() {
        val plan = WeeklyPlan(1L, pushups.id, today.dayOfWeek, today.plusWeeks(1))
        assertTrue(takenIds(state(today, repeat = true, plans = listOf(plan))).isEmpty())
    }

    @Test
    fun weeklyModeIsOffOnPastDays() {
        val yesterday = today.minusDays(1)
        val state = state(yesterday, repeat = true, plans = emptyList())

        assertFalse(state.repeatWeekly)
        assertFalse(state.canAdd)
        assertEquals(listOf(pushups.id), takenIds(state))
    }

    @Test
    fun agendaStopsAtTheFirstWeekOfTheKeptHistory() {
        assertTrue(state(today, repeat = false, plans = emptyList()).canGoToPreviousWeek)
        val firstKeptWeek = (0L..6L).map { DayPlan(weekStart(LocalDate.of(2026, 10, 1)).plusDays(it), emptyList(), emptyList()) }
        val october = scheduleUiState(LocalDate.of(2026, 10, 1), today, WorkoutKind.WORKOUT, firstKeptWeek, catalog, UserProfile())
        assertFalse(october.canGoToPreviousWeek)
    }
}
