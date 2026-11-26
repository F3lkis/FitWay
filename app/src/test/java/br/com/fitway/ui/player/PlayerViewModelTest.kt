package br.com.fitway.ui.player

import androidx.lifecycle.viewModelScope
import br.com.fitway.AppContainer
import br.com.fitway.TestApp
import br.com.fitway.TestApp.workoutId
import br.com.fitway.data.local.entity.WorkoutEntity
import br.com.fitway.domain.model.Audience
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.TrainingEnvironment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class PlayerViewModelTest {

    private val scheduler = TestCoroutineScheduler()
    private val dispatcher = StandardTestDispatcher(scheduler)
    private lateinit var container: AppContainer
    private val viewModels = mutableListOf<PlayerViewModel>()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        container = TestApp.install()
    }

    @After
    fun tearDown() {
        viewModels.forEach { it.viewModelScope.cancel() }
        Dispatchers.resetMain()
        container.database.close()
    }

    private fun player(catalogKey: String, exerciseIndex: Int = -1): PlayerViewModel {
        val viewModel = PlayerViewModel(
            container.workoutRepository,
            container.trainingRepository,
            CoroutineScope(dispatcher),
            container.clock,
            container.workoutId(catalogKey),
            exerciseIndex,
        )
        viewModels += viewModel
        pumpUntil { viewModel.uiState.value.phase != PlayerPhase.Loading }
        return viewModel
    }

    private fun pumpUntil(condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + 5_000
        while (!condition()) {
            scheduler.runCurrent()
            check(System.currentTimeMillis() < deadline) { "condição não atingida" }
            Thread.sleep(5)
        }
    }

    private fun advanceSeconds(seconds: Int) {
        scheduler.advanceTimeBy(seconds * 1_000L)
        scheduler.runCurrent()
    }

    private fun todayProgress(catalogKey: String): Float = runBlocking {
        val day = container.trainingRepository.observeDay(TestApp.TODAY).first()
        day.sessions.filter { it.workoutId == container.workoutId(catalogKey) }.maxOfOrNull { it.fraction } ?: 0f
    }

    @Test
    fun timedWorkoutCountsDownRestsAndRecordsTheSession() {
        val viewModel = player("prancha-iniciante")
        assertEquals(PlayerPhase.Exercise, viewModel.uiState.value.phase)
        assertEquals(30, viewModel.uiState.value.remainingSeconds)

        advanceSeconds(30)
        assertEquals(PlayerPhase.Rest, viewModel.uiState.value.phase)
        assertEquals(1f / 3, viewModel.uiState.value.progress, 0.001f)

        advanceSeconds(30)
        assertEquals(PlayerPhase.Exercise, viewModel.uiState.value.phase)
        assertEquals(2, viewModel.uiState.value.round)

        advanceSeconds(30 + 30 + 30)
        assertEquals(PlayerPhase.Finished, viewModel.uiState.value.phase)
        assertEquals(150, viewModel.uiState.value.elapsedSeconds)
        pumpUntil { todayProgress("prancha-iniciante") == 1f }
    }

    @Test
    fun pauseStopsTheCountdown() {
        val viewModel = player("prancha-iniciante")
        viewModel.togglePause()
        advanceSeconds(10)
        assertEquals(30, viewModel.uiState.value.remainingSeconds)
        viewModel.togglePause()
        advanceSeconds(10)
        assertEquals(20, viewModel.uiState.value.remainingSeconds)
    }

    @Test
    fun repetitionExercisesWaitForTheUserAndRestCanBeSkipped() {
        val viewModel = player("flexoes")
        assertEquals(null, viewModel.uiState.value.remainingSeconds)
        advanceSeconds(120)
        assertEquals(PlayerPhase.Exercise, viewModel.uiState.value.phase)

        repeat(4) {
            viewModel.completeStep()
            assertEquals(PlayerPhase.Rest, viewModel.uiState.value.phase)
            viewModel.skip()
        }
        viewModel.completeStep()
        assertEquals(PlayerPhase.Finished, viewModel.uiState.value.phase)
        pumpUntil { todayProgress("flexoes") == 1f }
    }

    @Test
    fun leavingMidwaySavesProgressAndTheNextRunResumes() {
        val first = player("flexoes")
        repeat(2) {
            first.completeStep()
            first.skip()
        }
        first.save()
        pumpUntil { todayProgress("flexoes") == 2f / 5 }

        val second = player("flexoes")
        assertEquals(3, second.uiState.value.round)
        assertEquals(2f / 5, second.uiState.value.progress, 0.001f)
    }

    @Test
    fun workoutWithoutExercisesIsUnavailableInsteadOfLoadingForever() {
        val emptyId = runBlocking {
            container.database.workoutDao().saveWithExercises(
                WorkoutEntity(
                    title = "Sem exercícios",
                    description = "",
                    environment = TrainingEnvironment.HOME,
                    level = FitnessLevel.BEGINNER,
                    audience = Audience.GENERAL,
                    durationMinutes = 5,
                    updatedAt = 0,
                ),
                emptyList(),
            )
        }
        val viewModel = PlayerViewModel(
            container.workoutRepository,
            container.trainingRepository,
            CoroutineScope(dispatcher),
            container.clock,
            emptyId,
            -1,
        )
        viewModels += viewModel
        pumpUntil { viewModel.uiState.value.phase == PlayerPhase.Unavailable }
    }

    @Test
    fun playingAnExerciseStartsOnIt() {
        val viewModel = player("treino-de-pernas", exerciseIndex = 1)
        assertEquals("Agachamentos", viewModel.uiState.value.exercise?.title)
        assertEquals(1, viewModel.uiState.value.round)
        assertEquals(2, viewModel.uiState.value.exerciseNumber)
    }
}
