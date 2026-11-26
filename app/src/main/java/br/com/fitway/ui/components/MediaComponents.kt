package br.com.fitway.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.domain.model.Exercise
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.common.formatClock
import br.com.fitway.ui.theme.FigmaLinearGradient
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayGradients
import br.com.fitway.ui.theme.FitWayType

@Composable
fun DetailTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    contentColor: Color = FitWayColors.White,
    action: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(48.dp),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 8.dp),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = stringResource(R.string.action_back),
                tint = contentColor,
            )
        }
        Text(
            text = title,
            modifier = Modifier.align(Alignment.Center),
            style = FitWayType.TopBarTitle,
            color = contentColor,
        )
        if (action != null) {
            Box(
                Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 20.dp),
            ) { action() }
        }
    }
}

data class MediaStat(@DrawableRes val icon: Int, val label: String, val value: String)

@Composable
fun MediaStatsPill(
    stats: List<MediaStat>,
    modifier: Modifier = Modifier,
    borderGradient: FigmaLinearGradient = FitWayGradients.StatsPillBorder,
) {
    val shape = RoundedCornerShape(15.dp)
    Row(
        modifier = modifier
            .clip(shape)
            .background(FitWayColors.Ink.copy(alpha = 0.3f))
            .border(0.5.dp, borderGradient.brush, shape)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(30.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        stats.forEachIndexed { index, stat ->
            if (index > 0) {
                Box(
                    Modifier
                        .height(32.dp)
                        .requiredSize(width = 1.dp, height = 38.dp)
                        .background(FitWayColors.White.copy(alpha = 0.25f), CircleShape),
                )
            }
            MediaStatItem(stat)
        }
    }
}

@Composable
private fun MediaStatItem(stat: MediaStat) {
    Row(Modifier.semantics(mergeDescendants = true) {}) {
        Box(
            Modifier
                .size(32.dp)
                .background(FitWayColors.Lime, RoundedCornerShape(5.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(stat.icon), contentDescription = null, tint = FitWayColors.InkDeep)
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.padding(top = 2.dp)) {
            FixedLineText(text = stat.label, style = FitWayType.StatCaption, color = FitWayColors.White)
            Spacer(Modifier.height(7.dp))
            FixedLineText(text = stat.value, style = FitWayType.StatValue, color = FitWayColors.Lime)
        }
    }
}

@Composable
private fun FixedLineText(text: String, style: TextStyle, color: Color) {
    Box(
        Modifier
            .height(with(LocalDensity.current) { style.lineHeight.toDp() })
            .wrapContentHeight(unbounded = true),
    ) {
        Text(text = text, style = style, color = color, maxLines = 1, softWrap = false)
    }
}

data class ExerciseUi(
    val id: Long,
    val index: Int,
    val title: String,
    val durationSeconds: Int?,
    val reps: Int?,
    val imageKey: String?,
)

fun Exercise.toUi(index: Int) = ExerciseUi(id, index, name, durationSeconds, reps, imageKey)

@Composable
fun ExerciseUi.amountLabel(): String =
    durationSeconds?.let(::formatClock) ?: stringResource(R.string.reps_value, reps ?: 0)

@Composable
fun ExerciseRow(exercise: ExerciseUi, onPlay: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .background(FitWayColors.Slate, RoundedCornerShape(15.dp))
            .padding(start = 8.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WorkoutImage(
            imageKey = exercise.imageKey,
            slot = ArtSlot.Round,
            modifier = Modifier.size(58.dp),
            shape = RoundedCornerShape(13.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = exercise.title,
                style = FitWayType.ItemTitle,
                color = FitWayColors.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = exercise.amountLabel(),
                style = FitWayType.Caption,
                color = FitWayColors.White.copy(alpha = 0.5f),
            )
        }
        val playLabel = stringResource(R.string.action_play, exercise.title)
        Image(
            painter = painterResource(R.drawable.ic_play_small),
            contentDescription = playLabel,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(role = Role.Button, onClickLabel = playLabel, onClick = onPlay)
                .size(28.dp),
        )
    }
}
