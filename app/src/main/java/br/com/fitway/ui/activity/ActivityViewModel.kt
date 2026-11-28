package br.com.fitway.ui.activity

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.fitway.data.TrainingRepository
import br.com.fitway.domain.model.DayPlan
import br.com.fitway.domain.model.TrainingEnvironment
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.ui.common.appContainer
import br.com.fitway.ui.components.CalendarDayUi
import br.com.fitway.ui.components.canGoBeforeWeekOf
import br.com.fitway.ui.components.weekStart
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class ActivityViewModel(
    private val training: TrainingRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {

    private val selectedDate = savedState.getStateFlow(KEY_DATE, training.today().toEpochDay()).map(LocalDate::ofEpochDay)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ActivityUiState?> = selectedDate.flatMapLatest { date ->
        val start = weekStart(date)
        combine(
            training.observeDays(start, start.plusDays(6)),
            training.observeWaterCups(date),
            training.observeProfile(),
        ) { week, water, profile -> activityUiState(date, training.today(), week, water, profile) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val currentDate: LocalDate get() = LocalDate.ofEpochDay(savedState[KEY_DATE] ?: training.today().toEpochDay())

    fun selectDate(date: LocalDate) {
        savedState[KEY_DATE] = date.toEpochDay()
    }

    fun previousWeek() {
        if (canGoBeforeWeekOf(currentDate, training.today())) selectDate(currentDate.minusWeeks(1))
    }

    fun nextWeek() = selectDate(currentDate.plusWeeks(1))

    fun cycleEnvironment() {
        viewModelScope.launch {
            val all = TrainingEnvironment.entries
            val current = training.profile().preferredEnvironment
            training.setPreferredEnvironment(all[(current.ordinal + 1) % all.size])
        }
    }

    fun changeWater(delta: Int) {
        val date = currentDate
        viewModelScope.launch { training.changeWater(date, delta, training.profile().waterGoal) }
    }

    companion object {
        private const val KEY_DATE = "selected_epoch_day"

        val Factory = viewModelFactory {
            initializer { ActivityViewModel(appContainer().trainingRepository, createSavedStateHandle()) }
        }
    }
}

fun activityUiState(
    selectedDate: LocalDate,
    today: LocalDate,
    week: List<DayPlan>,
    waterCups: Int,
    profile: UserProfile,
): ActivityUiState {
    val day = week.first { it.date == selectedDate }
    return ActivityUiState(
        selectedDate = selectedDate,
        days = week.map { CalendarDayUi(it.date, it.status(today)) },
        calories = day.caloriesBurned,
        trainingTimeProgress = day.trainingProgress,
        waterCups = waterCups,
        waterGoal = profile.waterGoal,
        environment = profile.preferredEnvironment,
        plans = day.scheduled.map { scheduled ->
            val workout = scheduled.workout
            AdjustPlanUi(workout.id, workout.title, workout.goal, workout.level, scheduled.progress, workout.imageKey)
        },
        dayProgress = day.scheduleProgress,
        nextWorkoutId = day.nextPending?.workout?.id?.takeIf { selectedDate == today },
        canGoToPreviousWeek = canGoBeforeWeekOf(selectedDate, today),
    )
}
