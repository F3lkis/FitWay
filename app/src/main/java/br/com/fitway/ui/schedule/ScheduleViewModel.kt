package br.com.fitway.ui.schedule

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import br.com.fitway.data.TrainingRepository
import br.com.fitway.data.WorkoutRepository
import br.com.fitway.domain.model.DayPlan
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.domain.model.WeeklyPlan
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.ui.common.appContainer
import br.com.fitway.ui.components.CalendarDayUi
import br.com.fitway.ui.components.canGoBeforeWeekOf
import br.com.fitway.ui.components.weekStart
import br.com.fitway.ui.navigation.ScheduleRoute
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class ScheduleViewModel(
    private val workouts: WorkoutRepository,
    private val training: TrainingRepository,
    private val savedState: SavedStateHandle,
    initialDate: LocalDate,
) : ViewModel() {

    private val dateFlow = savedState.getStateFlow(KEY_DATE, initialDate.toEpochDay())
    private val kindFlow = savedState.getStateFlow(KEY_KIND, WorkoutKind.WORKOUT.name)
    private val repeatFlow = savedState.getStateFlow(KEY_REPEAT, false)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<ScheduleUiState?> = combine(dateFlow, kindFlow, repeatFlow) { day, kind, repeat ->
        Triple(LocalDate.ofEpochDay(day), WorkoutKind.valueOf(kind), repeat)
    }.flatMapLatest { (date, kind, repeat) ->
        val start = weekStart(date)
        combine(
            training.observeDays(start, start.plusDays(6)),
            workouts.observeByKind(kind),
            training.observeProfile(),
            training.observeWeeklyPlans(),
        ) { week, catalog, profile, plans ->
            scheduleUiState(date, training.today(), kind, week, catalog, profile, repeat, plans)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val currentDate: LocalDate get() = LocalDate.ofEpochDay(dateFlow.value)

    fun selectDate(date: LocalDate) {
        savedState[KEY_DATE] = date.toEpochDay()
    }

    fun previousWeek() {
        if (canGoBeforeWeekOf(currentDate, training.today())) selectDate(currentDate.minusWeeks(1))
    }

    fun nextWeek() = selectDate(currentDate.plusWeeks(1))

    fun selectKind(kind: WorkoutKind) {
        savedState[KEY_KIND] = kind.name
    }

    fun setRepeatWeekly(repeat: Boolean) {
        savedState[KEY_REPEAT] = repeat
    }

    fun add(workoutId: Long) {
        val date = currentDate
        if (date.isBefore(training.today())) return
        val weekly = repeatFlow.value
        viewModelScope.launch {
            if (weekly) training.scheduleWeekly(workoutId, date) else training.schedule(workoutId, date)
        }
    }

    fun remove(scheduleId: Long) {
        viewModelScope.launch { training.unschedule(scheduleId) }
    }

    fun stopWeekly(planId: Long) {
        val date = currentDate
        viewModelScope.launch { training.stopWeekly(planId, date) }
    }

    companion object {
        private const val KEY_DATE = "schedule_epoch_day"
        private const val KEY_KIND = "schedule_kind"
        private const val KEY_REPEAT = "schedule_repeat_weekly"

        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                val savedState = createSavedStateHandle()
                ScheduleViewModel(
                    container.workoutRepository,
                    container.trainingRepository,
                    savedState,
                    LocalDate.ofEpochDay(savedState.toRoute<ScheduleRoute>().epochDay),
                )
            }
        }
    }
}

fun scheduleUiState(
    date: LocalDate,
    today: LocalDate,
    kind: WorkoutKind,
    week: List<DayPlan>,
    catalog: List<Workout>,
    profile: UserProfile,
    repeatWeekly: Boolean = false,
    weeklyPlans: List<WeeklyPlan> = emptyList(),
): ScheduleUiState {
    val day = week.first { it.date == date }
    val weeklyMode = repeatWeekly && !date.isBefore(today)
    val scheduledIds = day.scheduled.map { it.workout.id }.toSet()
    val weeklyIds = weeklyPlans
        .filter { it.dayOfWeek == date.dayOfWeek && !it.startDate.isAfter(date) && it.workoutId in scheduledIds }
        .map { it.workoutId }
        .toSet()
    val takenIds = if (weeklyMode) weeklyIds else scheduledIds
    return ScheduleUiState(
        selectedDate = date,
        days = week.map { CalendarDayUi(it.date, it.status(today)) },
        scheduled = day.scheduled.map { item ->
            val workout = item.workout
            ScheduledItemUi(
                item.scheduleId,
                workout.id,
                workout.title,
                workout.goal,
                workout.level,
                item.progress,
                workout.imageKey,
                weeklyPlanId = item.weeklyPlanId,
            )
        },
        selectedKind = kind,
        suggestions = catalog
            .sortedByDescending { it.environment == profile.preferredEnvironment }
            .map { SuggestionUi(it.id, it.title, it.durationMinutes, it.level, it.imageKey, it.id in takenIds) },
        canAdd = !date.isBefore(today),
        repeatWeekly = weeklyMode,
        canGoToPreviousWeek = canGoBeforeWeekOf(date, today),
    )
}
