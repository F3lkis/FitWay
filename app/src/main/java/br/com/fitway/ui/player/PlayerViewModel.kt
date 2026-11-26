package br.com.fitway.ui.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import br.com.fitway.data.TrainingRepository
import br.com.fitway.data.WorkoutRepository
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.ui.common.appContainer
import br.com.fitway.ui.components.ExerciseUi
import br.com.fitway.ui.components.toUi
import br.com.fitway.ui.navigation.PlayerRoute
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import kotlin.math.roundToInt

enum class PlayerPhase { Loading, Unavailable, Exercise, Rest, Finished }

data class PlayerUiState(
    val phase: PlayerPhase = PlayerPhase.Loading,
    val workoutTitle: String = "",
    val workoutImageKey: String? = null,
    val kind: WorkoutKind = WorkoutKind.WORKOUT,
    val exercise: ExerciseUi? = null,
    val nextExercise: ExerciseUi? = null,
    val round: Int = 1,
    val totalRounds: Int = 1,
    val exerciseNumber: Int = 1,
    val exercisesPerRound: Int = 1,
    val remainingSeconds: Int? = null,
    val isPaused: Boolean = false,
    val progress: Float = 0f,
    val elapsedSeconds: Int = 0,
    val caloriesBurned: Int = 0,
)

class PlayerViewModel(
    private val workouts: WorkoutRepository,
    private val training: TrainingRepository,
    private val appScope: CoroutineScope,
    private val clock: Clock,
    private val workoutId: Long,
    private val startExercise: Int,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private var workout: Workout? = null
    private var step = 0
    private var baseCompleted = 0
    private var stepsThisRun = 0
    private var elapsed = 0
    private var startedAt = 0L
    private var saved = false

    private val perRound: Int get() = workout?.exercises?.size?.coerceAtLeast(1) ?: 1
    private val totalSteps: Int get() = workout?.totalSteps ?: 1

    init {
        viewModelScope.launch {
            if (load()) {
                while (true) {
                    delay(1_000)
                    tick()
                }
            } else {
                _uiState.update { it.copy(phase = PlayerPhase.Unavailable) }
            }
        }
    }

    private suspend fun load(): Boolean {
        val loaded = workouts.findWorkout(workoutId)?.takeIf { it.exercises.isNotEmpty() } ?: return false
        workout = loaded
        val previous = training.completedStepsToday(loaded.id, loaded.totalSteps)
        baseCompleted = if (previous >= loaded.totalSteps) 0 else previous
        step = if (startExercise >= 0) {
            val round = (baseCompleted / perRound).coerceAtMost(loaded.rounds.coerceAtLeast(1) - 1)
            round * perRound + startExercise.coerceIn(0, perRound - 1)
        } else {
            baseCompleted
        }
        startedAt = clock.millis()
        _uiState.update {
            it.copy(
                workoutTitle = loaded.title,
                workoutImageKey = loaded.imageKey,
                kind = loaded.kind,
                totalRounds = loaded.rounds.coerceAtLeast(1),
                exercisesPerRound = perRound,
            )
        }
        enterExercise()
        return true
    }

    private fun exerciseAt(index: Int): ExerciseUi? {
        val loaded = workout ?: return null
        if (index !in 0 until totalSteps) return null
        val position = index % perRound
        return loaded.exercises[position].toUi(position)
    }

    private fun enterExercise() {
        val exercise = exerciseAt(step) ?: return finish()
        _uiState.update {
            it.copy(
                phase = PlayerPhase.Exercise,
                exercise = exercise,
                nextExercise = exerciseAt(step + 1),
                round = step / perRound + 1,
                exerciseNumber = step % perRound + 1,
                remainingSeconds = exercise.durationSeconds,
                isPaused = false,
            ).withProgress()
        }
    }

    private fun PlayerUiState.withProgress(): PlayerUiState {
        val calories = workout?.calories ?: 0
        return copy(
            progress = ((baseCompleted + stepsThisRun).toFloat() / totalSteps).coerceIn(0f, 1f),
            elapsedSeconds = elapsed,
            caloriesBurned = (calories * stepsThisRun.toFloat() / totalSteps).roundToInt(),
        )
    }

    private fun tick() {
        val state = _uiState.value
        if (state.isPaused || state.phase !in setOf(PlayerPhase.Exercise, PlayerPhase.Rest)) return
        elapsed += 1
        val remaining = state.remainingSeconds
        when {
            remaining == null || remaining > 1 ->
                _uiState.update { it.copy(remainingSeconds = remaining?.minus(1)).withProgress() }
            state.phase == PlayerPhase.Exercise -> completeStep()
            else -> nextExercise()
        }
    }

    fun completeStep() {
        if (_uiState.value.phase != PlayerPhase.Exercise) return
        stepsThisRun += 1
        if (step >= totalSteps - 1) return finish()
        val rest = workout?.exercises?.get(step % perRound)?.restSeconds ?: 0
        if (rest > 0) {
            _uiState.update {
                it.copy(phase = PlayerPhase.Rest, remainingSeconds = rest, isPaused = false).withProgress()
            }
        } else {
            nextExercise()
        }
    }

    fun skip() {
        when (_uiState.value.phase) {
            PlayerPhase.Exercise -> if (step >= totalSteps - 1) finish() else nextExercise()
            PlayerPhase.Rest -> nextExercise()
            else -> Unit
        }
    }

    fun togglePause() {
        val phase = _uiState.value.phase
        if (phase == PlayerPhase.Exercise || phase == PlayerPhase.Rest) {
            _uiState.update { it.copy(isPaused = !it.isPaused) }
        }
    }

    private fun nextExercise() {
        step += 1
        enterExercise()
    }

    private fun finish() {
        _uiState.update { it.copy(phase = PlayerPhase.Finished, remainingSeconds = null, isPaused = false).withProgress() }
        save()
    }

    fun save() {
        val loaded = workout ?: return
        if (saved || (stepsThisRun == 0 && elapsed == 0)) return
        saved = true
        val completed = (baseCompleted + stepsThisRun).coerceAtMost(loaded.totalSteps)
        val run = stepsThisRun
        val seconds = elapsed
        appScope.launch {
            training.recordSession(loaded, completed, loaded.totalSteps, run, seconds, startedAt)
        }
    }

    override fun onCleared() = save()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                val route = createSavedStateHandle().toRoute<PlayerRoute>()
                PlayerViewModel(
                    container.workoutRepository,
                    container.trainingRepository,
                    container.appScope,
                    container.clock,
                    route.workoutId,
                    route.exerciseIndex,
                )
            }
        }
    }
}
