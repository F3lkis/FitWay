package br.com.fitway.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.fitway.data.TrainingRepository
import br.com.fitway.data.WorkoutRepository
import br.com.fitway.domain.model.DayPlan
import br.com.fitway.domain.model.PartOfDay
import br.com.fitway.domain.model.Placement
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.domain.model.Workout
import br.com.fitway.ui.common.appContainer
import br.com.fitway.ui.components.ProgressColors
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(workouts: WorkoutRepository, training: TrainingRepository) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState?> = combine(
        training.observeProfile(),
        workouts.observeByPlacement(Placement.TRENDING),
        training.observeToday().flatMapLatest { training.observeDay(it) },
        training.observePartOfDay(),
        ::homeUiState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                HomeViewModel(container.workoutRepository, container.trainingRepository)
            }
        }
    }
}

fun homeUiState(
    profile: UserProfile,
    trending: List<Workout>,
    today: DayPlan,
    partOfDay: PartOfDay = PartOfDay.MORNING,
) = HomeUiState(
    userName = profile.displayName,
    partOfDay = partOfDay,
    featured = trending.map { FeaturedWorkoutUi(it.id, it.title, it.calories, it.durationMinutes, it.imageKey) },
    todayPlans = today.scheduled.map { scheduled ->
        val workout = scheduled.workout
        TodayPlanUi(
            workoutId = workout.id,
            title = workout.title,
            subtitle = workout.goal,
            level = workout.level,
            progress = scheduled.progress,
            imageKey = workout.imageKey,
            progressColors = if (scheduled.isDone) ProgressColors.Green else ProgressColors.Lime,
        )
    },
)
