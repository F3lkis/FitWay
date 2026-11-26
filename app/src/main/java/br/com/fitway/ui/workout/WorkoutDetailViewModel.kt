package br.com.fitway.ui.workout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import br.com.fitway.data.TrainingRepository
import br.com.fitway.data.WorkoutRepository
import br.com.fitway.domain.model.DayPlan
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.ui.common.appContainer
import br.com.fitway.ui.components.ExerciseUi
import br.com.fitway.ui.components.toUi
import br.com.fitway.ui.navigation.WorkoutDetailRoute
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate

data class WorkoutDetailUi(
    val id: Long,
    val kind: WorkoutKind,
    val title: String,
    val description: String,
    val minutes: Int,
    val calories: Int,
    val imageKey: String?,
    val exercises: List<ExerciseUi>,
    val currentRound: Int,
    val totalRounds: Int,
    val today: LocalDate,
    val challengeTotalSeconds: Int,
    val challengeCompletedSeconds: Int,
)

data class ScheduleResult(val date: LocalDate, val added: Boolean)

class WorkoutDetailViewModel(
    private val workouts: WorkoutRepository,
    private val training: TrainingRepository,
    private val appScope: CoroutineScope,
    private val clock: Clock,
    val workoutId: Long,
) : ViewModel() {

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<WorkoutDetailUi?> = combine(
        workouts.observeWorkout(workoutId),
        training.observeToday().flatMapLatest { training.observeDay(it) },
    ) { workout, today -> workout?.let { detailUi(it, today) } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val scheduleResults = Channel<ScheduleResult>(Channel.BUFFERED)

    val scheduleEvents: Flow<ScheduleResult> = scheduleResults.receiveAsFlow()

    fun schedule(date: LocalDate) {
        viewModelScope.launch {
            scheduleResults.send(ScheduleResult(date, training.schedule(workoutId, date)))
        }
    }

    fun recordChallengeRun(completedSeconds: Int, runSeconds: Int) {
        appScope.launch {
            val workout = workouts.findWorkout(workoutId) ?: return@launch
            val total = workout.durationMinutes * 60
            training.recordSession(
                workout = workout,
                completedSteps = completedSeconds,
                totalSteps = total,
                stepsThisRun = runSeconds,
                durationSeconds = runSeconds,
                startedAt = clock.millis() - runSeconds * 1_000L,
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                WorkoutDetailViewModel(
                    container.workoutRepository,
                    container.trainingRepository,
                    container.appScope,
                    container.clock,
                    createSavedStateHandle().toRoute<WorkoutDetailRoute>().workoutId,
                )
            }
        }
    }
}

fun detailUi(workout: Workout, today: DayPlan): WorkoutDetailUi {
    val sessions = today.sessions.filter { it.workoutId == workout.id }
    val perRound = workout.exercises.size.coerceAtLeast(1)
    val rounds = workout.rounds.coerceAtLeast(1)
    val playerSteps = sessions.filter { it.totalSteps == workout.totalSteps }.maxOfOrNull { it.completedSteps } ?: 0
    val challengeTotal = workout.durationMinutes * 60
    return WorkoutDetailUi(
        id = workout.id,
        kind = workout.kind,
        title = workout.title,
        description = workout.description,
        minutes = workout.durationMinutes,
        calories = workout.calories,
        imageKey = workout.imageKey,
        exercises = workout.exercises.mapIndexed { index, exercise -> exercise.toUi(index) },
        currentRound = (playerSteps / perRound + 1).coerceAtMost(rounds),
        totalRounds = rounds,
        today = today.date,
        challengeTotalSeconds = challengeTotal,
        challengeCompletedSeconds = sessions.filter { it.totalSteps == challengeTotal }.maxOfOrNull { it.completedSteps } ?: 0,
    )
}
