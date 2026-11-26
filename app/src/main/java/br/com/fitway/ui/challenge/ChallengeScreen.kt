package br.com.fitway.ui.challenge

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.common.formatClock
import br.com.fitway.ui.components.DetailTopBar
import br.com.fitway.ui.components.ExerciseRow
import br.com.fitway.ui.components.FitWayButton
import br.com.fitway.ui.components.MediaStat
import br.com.fitway.ui.components.MediaStatsPill
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.navigationBarsAtLeast
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.sample.ChallengePreviewProvider
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayGradients
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import br.com.fitway.ui.theme.figmaGradient
import br.com.fitway.ui.workout.WorkoutDetailUi
import kotlinx.coroutines.delay

enum class ChallengeTimerState { Idle, Running, Paused }

@Composable
fun ChallengeRoute(
    state: WorkoutDetailUi,
    onBack: () -> Unit,
    onRecordRun: (completedSeconds: Int, runSeconds: Int) -> Unit,
    onPlayExercise: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    scheduleAction: (@Composable () -> Unit)? = null,
) {
    val total = state.challengeTotalSeconds
    var remaining by rememberSaveable(state.id) {
        val left = total - state.challengeCompletedSeconds
        mutableIntStateOf(if (left in 1..total) left else total)
    }
    var running by rememberSaveable { mutableStateOf(false) }
    var runSeconds by remember { mutableIntStateOf(0) }
    val record by rememberUpdatedState(onRecordRun)

    fun flush() {
        if (runSeconds > 0) {
            record(total - remaining, runSeconds)
            runSeconds = 0
        }
    }

    LaunchedEffect(running) {
        while (running && remaining > 0) {
            delay(1_000)
            remaining -= 1
            runSeconds += 1
        }
        running = false
        flush()
    }
    DisposableEffect(Unit) { onDispose { flush() } }

    val timerState = when {
        running -> ChallengeTimerState.Running
        remaining in 1 until total -> ChallengeTimerState.Paused
        else -> ChallengeTimerState.Idle
    }
    ChallengeScreen(
        state = state,
        remainingSeconds = remaining,
        timerState = timerState,
        onBack = onBack,
        onToggleTimer = {
            if (!running && remaining == 0) remaining = total
            running = !running
        },
        onPlayExercise = onPlayExercise,
        modifier = modifier,
        snackbarHostState = snackbarHostState,
        scheduleAction = scheduleAction,
    )
}

@Composable
fun ChallengeScreen(
    state: WorkoutDetailUi,
    remainingSeconds: Int,
    timerState: ChallengeTimerState,
    onBack: () -> Unit,
    onToggleTimer: () -> Unit,
    onPlayExercise: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    scheduleAction: (@Composable () -> Unit)? = null,
) {
    SystemBarsAppearance(lightBackground = false)
    Box(
        modifier
            .fillMaxSize()
            .background(FitWayColors.Ink),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(statusBarsAtLeast(28.dp)),
        ) {
            DetailTopBar(title = stringResource(R.string.challenge_title), onBack = onBack, action = scheduleAction)
            Spacer(Modifier.height(27.dp))
            Box(
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(341.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.shape_challenge_timer),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(232.dp),
                    contentScale = ContentScale.FillBounds,
                )
                Text(
                    text = formatClock(remainingSeconds),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 69.dp),
                    style = FitWayType.Timer,
                    color = FitWayColors.Lime,
                )
                Box(
                    Modifier
                        .padding(top = 178.dp)
                        .fillMaxWidth()
                        .height(163.dp),
                ) {
                    val bottomCorners = RoundedCornerShape(bottomStart = 23.dp, bottomEnd = 23.dp)
                    WorkoutImage(
                        imageKey = state.imageKey,
                        slot = ArtSlot.ChallengeVideo,
                        modifier = Modifier.matchParentSize(),
                        shape = RoundedCornerShape(topStart = 1.dp, topEnd = 1.dp, bottomEnd = 23.dp, bottomStart = 23.dp),
                    )
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(134.dp)
                            .figmaGradient(FitWayGradients.MediaBottomShade, bottomCorners),
                    )
                    MediaStatsPill(
                        stats = listOf(
                            MediaStat(
                                R.drawable.ic_timer,
                                stringResource(R.string.stat_time),
                                stringResource(R.string.minutes_value_lower, state.minutes),
                            ),
                        ),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset(y = 32.dp),
                        borderGradient = FitWayGradients.StatsPillBorder.mirroredHorizontally(),
                    )
                }
            }
            Spacer(Modifier.height(39.dp))
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(state.title, style = FitWayType.ScreenTitle, color = FitWayColors.White)
                Spacer(Modifier.height(17.dp))
                Text(state.description, style = FitWayType.Body, color = FitWayColors.White.copy(alpha = 0.5f))
                Spacer(Modifier.height(25.dp))
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    state.exercises.forEach { exercise ->
                        ExerciseRow(exercise, onPlay = { onPlayExercise(exercise.index) })
                    }
                }
            }
            Spacer(Modifier.height(24.dp + 56.dp + 16.dp))
            Spacer(Modifier.windowInsetsBottomHeight(navigationBarsAtLeast(24.dp)))
        }
        val buttonLabel = when (timerState) {
            ChallengeTimerState.Idle -> R.string.challenge_start
            ChallengeTimerState.Running -> R.string.challenge_pause
            ChallengeTimerState.Paused -> R.string.challenge_resume
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(navigationBarsAtLeast(24.dp))
                .padding(horizontal = 20.dp),
        ) {
            SnackbarHost(snackbarHostState)
            FitWayButton(text = stringResource(buttonLabel), onClick = onToggleTimer)
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun ChallengeScreenPreview() {
    FitWayTheme {
        ChallengeScreen(
            state = PreviewData.challenge,
            remainingSeconds = 19 * 60 + 59,
            timerState = ChallengeTimerState.Running,
            onBack = {},
            onToggleTimer = {},
            onPlayExercise = {},
        )
    }
}

@Preview(name = "Desafio parado", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun ChallengeIdlePreview() {
    FitWayTheme {
        ChallengeScreen(
            state = PreviewData.challenge,
            remainingSeconds = PreviewData.challenge.challengeTotalSeconds,
            timerState = ChallengeTimerState.Idle,
            onBack = {},
            onToggleTimer = {},
            onPlayExercise = {},
        )
    }
}

@Preview(name = "Desafio", group = "Desafios do catálogo", widthDp = 390, heightDp = 844)
@Composable
private fun ChallengeRoutinePreview(@PreviewParameter(ChallengePreviewProvider::class) challenge: WorkoutDetailUi) {
    FitWayTheme {
        ChallengeScreen(
            state = challenge,
            remainingSeconds = challenge.challengeTotalSeconds,
            timerState = ChallengeTimerState.Idle,
            onBack = {},
            onToggleTimer = {},
            onPlayExercise = {},
        )
    }
}
