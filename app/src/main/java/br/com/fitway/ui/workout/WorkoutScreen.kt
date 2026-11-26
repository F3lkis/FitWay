package br.com.fitway.ui.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fitway.R
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.components.DetailTopBar
import br.com.fitway.ui.components.ExerciseRow
import br.com.fitway.ui.components.FitWayButton
import br.com.fitway.ui.components.MediaStat
import br.com.fitway.ui.components.MediaStatsPill
import br.com.fitway.ui.components.SystemBarsAppearance
import br.com.fitway.ui.components.navigationBarsAtLeast
import br.com.fitway.ui.components.statusBarsAtLeast
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.sample.RoutinePreviewProvider
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayGradients
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import br.com.fitway.ui.theme.figmaGradient

internal val FloatingButtonSpace = 96.dp

@Composable
fun WorkoutScreen(
    state: WorkoutDetailUi,
    onBack: () -> Unit,
    onStartWorkout: () -> Unit,
    onPlayExercise: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    scheduleAction: (@Composable () -> Unit)? = null,
) {
    SystemBarsAppearance(lightBackground = false)
    val title = if (state.kind == WorkoutKind.WARMUP) R.string.warmup_title else R.string.workout_title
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
            DetailTopBar(title = stringResource(title), onBack = onBack, action = scheduleAction)
            Spacer(Modifier.height(28.dp))
            Box(
                Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(250.dp),
            ) {
                WorkoutImage(state.imageKey, ArtSlot.Video, Modifier.matchParentSize(), RoundedCornerShape(23.dp))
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
                        MediaStat(R.drawable.ic_timer, stringResource(R.string.stat_time), stringResource(R.string.minutes_value_lower, state.minutes)),
                        MediaStat(R.drawable.ic_flame, stringResource(R.string.stat_calories), stringResource(R.string.kcal_value_lower, state.calories)),
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 32.dp),
                )
            }
            Spacer(Modifier.height(56.dp))
            Column(Modifier.padding(horizontal = 20.dp)) {
                Text(state.title, style = FitWayType.ScreenTitle, color = FitWayColors.White)
                Spacer(Modifier.height(17.dp))
                Text(state.description, style = FitWayType.Body, color = FitWayColors.White.copy(alpha = 0.5f))
                Spacer(Modifier.height(18.dp))
                RoundsHeader(state.currentRound, state.totalRounds)
                Spacer(Modifier.height(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    state.exercises.forEach { exercise ->
                        ExerciseRow(exercise, onPlay = { onPlayExercise(exercise.index) })
                    }
                }
            }
            Spacer(Modifier.height(FloatingButtonSpace))
            Spacer(Modifier.windowInsetsBottomHeight(navigationBarsAtLeast(24.dp)))
        }
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(navigationBarsAtLeast(24.dp))
                .padding(horizontal = 20.dp),
        ) {
            SnackbarHost(snackbarHostState)
            FitWayButton(text = stringResource(R.string.start_workout), onClick = onStartWorkout)
        }
    }
}

@Composable
private fun RoundsHeader(current: Int, total: Int) {
    val description = stringResource(R.string.workout_round_counter, current, total)
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(stringResource(R.string.workout_rounds), style = FitWayType.SectionLarge, color = FitWayColors.White)
        Text(
            text = buildAnnotatedString {
                append(current.toString())
                withStyle(SpanStyle(fontSize = 12.sp)) { append("/$total") }
            },
            modifier = Modifier.semantics { contentDescription = description },
            style = FitWayType.RoundCounter,
            color = FitWayColors.White,
        )
    }
}

@Preview(widthDp = 390, heightDp = 844)
@Composable
private fun WorkoutScreenPreview() {
    FitWayTheme {
        WorkoutScreen(PreviewData.workout, onBack = {}, onStartWorkout = {}, onPlayExercise = {})
    }
}

@Preview(name = "Aquecimento", group = "Telas", widthDp = 390, heightDp = 844)
@Composable
private fun WarmupScreenPreview() {
    FitWayTheme {
        WorkoutScreen(PreviewData.warmup, onBack = {}, onStartWorkout = {}, onPlayExercise = {})
    }
}

@Preview(name = "Rotina", group = "Rotinas do catálogo", widthDp = 390, heightDp = 1000)
@Composable
private fun RoutinePreview(@PreviewParameter(RoutinePreviewProvider::class) routine: WorkoutDetailUi) {
    FitWayTheme {
        WorkoutScreen(routine, onBack = {}, onStartWorkout = {}, onPlayExercise = {})
    }
}
