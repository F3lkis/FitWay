package br.com.fitway.ui.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.fitway.R
import br.com.fitway.data.WorkoutRepository
import br.com.fitway.domain.model.Placement
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.ui.common.appContainer
import br.com.fitway.ui.theme.FitWayColors
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class ExploreViewModel(workouts: WorkoutRepository) : ViewModel() {

    val uiState: StateFlow<ExploreUiState?> = combine(
        workouts.observeByPlacement(Placement.BANNER),
        workouts.observeByKind(WorkoutKind.WORKOUT),
        workouts.observeByKind(WorkoutKind.CHALLENGE),
        workouts.observeByKind(WorkoutKind.WARMUP),
        ::exploreUiState,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    companion object {
        val Factory = viewModelFactory {
            initializer { ExploreViewModel(appContainer().workoutRepository) }
        }
    }
}

private fun Workout.toTile() = WorkoutTileUi(id, title, durationMinutes, level, imageKey)

private val ChallengeStyles = listOf(
    ChallengeTileUi(0, "", R.drawable.ic_flame, ChallengeTone.Lime, iconTint = FitWayColors.White),
    ChallengeTileUi(0, "", R.drawable.ic_running, ChallengeTone.Dark),
    ChallengeTileUi(0, "", R.drawable.ic_bottle, ChallengeTone.Light),
)

fun exploreUiState(
    banner: List<Workout>,
    workouts: List<Workout>,
    challenges: List<Workout>,
    warmups: List<Workout>,
) = ExploreUiState(
    banner = banner.firstOrNull()?.let { ExploreBannerUi(it.id, it.title, it.imageKey) },
    bestForYou = workouts.filter { it.placement == Placement.NONE }.map { it.toTile() },
    challenges = challenges.mapIndexed { index, challenge ->
        ChallengeStyles[index % ChallengeStyles.size].copy(id = challenge.id, title = challenge.title)
    },
    warmups = warmups.map { it.toTile() },
)
