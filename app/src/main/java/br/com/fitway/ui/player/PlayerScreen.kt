package br.com.fitway.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.common.formatClock
import br.com.fitway.ui.components.DetailTopBar
import br.com.fitway.ui.components.FitWayButton
import br.com.fitway.ui.components.LabeledProgressBar
import br.com.fitway.ui.components.MediaStat
import br.com.fitway.ui.components.MediaStatsPill
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.navigationBarsAtLeast
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayGradients
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import br.com.fitway.ui.theme.figmaGradient
import kotlin.math.roundToInt

@Composable
fun PlayerScreen(
    state: PlayerUiState,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
    onCompleteStep: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SystemBarsAppearance(lightBackground = false)
    val finished = state.phase == PlayerPhase.Finished
    val resting = state.phase == PlayerPhase.Rest
    Box(
        modifier
            .fillMaxSize()
            .background(FitWayColors.Ink),
    ) {
        if (state.phase == PlayerPhase.Loading) return@Box
        if (state.phase == PlayerPhase.Unavailable) {
            Column(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(statusBarsAtLeast(28.dp)),
            ) {
                DetailTopBar(title = state.workoutTitle, onBack = onBack)
                Spacer(Modifier.height(40.dp))
                Text(
                    text = stringResource(R.string.player_unavailable),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    style = FitWayType.Body,
                    color = FitWayColors.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
            }
            return@Box
        }
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(statusBarsAtLeast(28.dp)),
        ) {
            DetailTopBar(title = state.workoutTitle, onBack = onBack)
            Spacer(Modifier.height(28.dp))
            Box(
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(250.dp),
            ) {
                val imageKey = if (finished) state.workoutImageKey else state.exercise?.imageKey
                WorkoutImage(imageKey, ArtSlot.Video, Modifier.matchParentSize(), RoundedCornerShape(23.dp))
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(134.dp)
                        .figmaGradient(
                            FitWayGradients.MediaBottomShade,
                            RoundedCornerShape(bottomStart = 23.dp, bottomEnd = 23.dp),
                        ),
                )
                MediaStatsPill(
                    stats = listOf(
                        MediaStat(R.drawable.ic_timer, stringResource(R.string.stat_time), formatClock(state.elapsedSeconds)),
                        MediaStat(R.drawable.ic_flame, stringResource(R.string.stat_calories), stringResource(R.string.kcal_value_lower, state.caloriesBurned)),
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 32.dp),
                )
            }
            Spacer(Modifier.height(56.dp))
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val title = when {
                    finished -> stringResource(R.string.player_finished)
                    resting -> stringResource(R.string.player_rest)
                    else -> state.exercise?.title.orEmpty()
                }
                Text(title, style = FitWayType.ScreenTitle, color = FitWayColors.White, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (finished) {
                        stringResource(R.string.player_finished_summary, (state.progress * 100).roundToInt())
                    } else {
                        stringResource(R.string.player_position, state.round, state.totalRounds, state.exerciseNumber, state.exercisesPerRound)
                    },
                    style = FitWayType.Body,
                    color = FitWayColors.White.copy(alpha = 0.5f),
                    textAlign = TextAlign.Center,
                )
                if (!finished) {
                    Spacer(Modifier.height(20.dp))
                    val remaining = state.remainingSeconds
                    if (remaining != null) {
                        Text(formatClock(remaining), style = FitWayType.Timer, color = FitWayColors.Lime)
                    } else {
                        Text(
                            text = stringResource(R.string.reps_long, state.exercise?.reps ?: 0),
                            style = FitWayType.ScreenTitle,
                            color = FitWayColors.Lime,
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                LabeledProgressBar(progress = state.progress, modifier = Modifier.fillMaxWidth())
                val next = state.nextExercise
                if (!finished && next != null) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.player_next, next.title),
                        style = FitWayType.Body,
                        color = FitWayColors.White.copy(alpha = 0.5f),
                    )
                }
            }
            Spacer(Modifier.height(24.dp + 56.dp + 16.dp + 40.dp))
            Spacer(Modifier.windowInsetsBottomHeight(navigationBarsAtLeast(24.dp)))
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(navigationBarsAtLeast(24.dp))
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val pauseLabel = stringResource(if (state.isPaused) R.string.player_resume else R.string.player_pause)
            val secondary: Pair<String, () -> Unit>? = when {
                finished -> null
                resting -> pauseLabel to onTogglePause
                else -> stringResource(R.string.player_skip_exercise) to onSkip
            }
            secondary?.let { (label, action) ->
                Text(
                    text = label,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button, onClick = action)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    style = FitWayType.Link,
                    color = FitWayColors.White.copy(alpha = 0.7f),
                )
                Spacer(Modifier.height(4.dp))
            }
            val (primaryLabel, primaryAction) = when {
                finished -> stringResource(R.string.player_finish) to onBack
                resting -> stringResource(R.string.player_skip_rest) to onSkip
                state.remainingSeconds == null -> stringResource(R.string.player_done_step) to onCompleteStep
                else -> pauseLabel to onTogglePause
            }
            FitWayButton(text = primaryLabel, onClick = primaryAction)
        }
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun PlayerScreenPreview() {
    FitWayTheme {
        PlayerScreen(PreviewData.player, onBack = {}, onTogglePause = {}, onCompleteStep = {}, onSkip = {})
    }
}

@Preview(name = "Exercício por repetição", group = "Telas do player", widthDp = 390, heightDp = 844)
@Composable
private fun PlayerRepsPreview() {
    FitWayTheme { PlayerScreen(PreviewData.playerReps, onBack = {}, onTogglePause = {}, onCompleteStep = {}, onSkip = {}) }
}

@Preview(name = "Descanso", group = "Telas do player", widthDp = 390, heightDp = 844)
@Composable
private fun PlayerRestPreview() {
    FitWayTheme { PlayerScreen(PreviewData.playerRest, onBack = {}, onTogglePause = {}, onCompleteStep = {}, onSkip = {}) }
}

@Preview(name = "Pausado", group = "Telas do player", widthDp = 390, heightDp = 844)
@Composable
private fun PlayerPausedPreview() {
    FitWayTheme { PlayerScreen(PreviewData.playerPaused, onBack = {}, onTogglePause = {}, onCompleteStep = {}, onSkip = {}) }
}

@Preview(name = "Concluído", group = "Telas do player", widthDp = 390, heightDp = 844)
@Composable
private fun PlayerFinishedPreview() {
    FitWayTheme { PlayerScreen(PreviewData.playerFinished, onBack = {}, onTogglePause = {}, onCompleteStep = {}, onSkip = {}) }
}

@Preview(name = "Sem exercícios", group = "Telas do player", widthDp = 390, heightDp = 844)
@Composable
private fun PlayerUnavailablePreview() {
    FitWayTheme { PlayerScreen(PreviewData.playerUnavailable, onBack = {}, onTogglePause = {}, onCompleteStep = {}, onSkip = {}) }
}
