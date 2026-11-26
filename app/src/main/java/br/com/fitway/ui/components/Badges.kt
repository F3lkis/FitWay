package br.com.fitway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayType
import kotlin.math.roundToInt

@Composable
fun DifficultyBadge(
    text: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = FitWayType.Badge,
) {
    Box(
        modifier
            .background(FitWayColors.Ink, RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(text = text, style = textStyle, color = FitWayColors.White, maxLines = 1, softWrap = false)
    }
}

@Composable
fun InfoTag(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .background(FitWayColors.TagGrey, RoundedCornerShape(3.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        style = FitWayType.Tag,
        color = FitWayColors.Ink.copy(alpha = 0.7f),
        maxLines = 1,
        softWrap = false,
    )
}

data class ProgressColors(val track: Color, val indicator: Color, val label: Color) {
    companion object {
        val Lime = ProgressColors(FitWayColors.TrackGrey, FitWayColors.Lime, FitWayColors.Ink)
        val Green = ProgressColors(FitWayColors.Mint, FitWayColors.Leaf, FitWayColors.White)
    }
}

@Composable
fun LabeledProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
    colors: ProgressColors = ProgressColors.Lime,
) {
    val value = progress.coerceIn(0f, 1f)
    val shape = RoundedCornerShape(3.dp)
    Layout(
        content = {
            Box(Modifier.background(colors.indicator, shape))
            Text(
                text = stringResource(R.string.percent, (value * 100).roundToInt()),
                style = FitWayType.ProgressLabel,
                color = colors.label,
                maxLines = 1,
                softWrap = false,
            )
        },
        modifier = modifier
            .height(height)
            .clip(shape)
            .background(colors.track)
            .progressSemantics(value),
    ) { measurables, constraints ->
        val label = measurables[1].measure(Constraints())
        val width = if (constraints.hasBoundedWidth) constraints.maxWidth else label.width * 4
        val barHeight = constraints.maxHeight.takeIf { constraints.hasBoundedHeight } ?: label.height
        val fillWidth = (width * value).roundToInt()
        val fill = measurables[0].measure(Constraints.fixed(fillWidth, barHeight))
        val half = label.width / 2
        val center = (fillWidth / 2).coerceAtLeast(half + 4.dp.roundToPx()).coerceAtMost(width - half)
        layout(width, barHeight) {
            fill.place(0, 0)
            label.place(center - half, (barHeight - label.height) / 2)
        }
    }
}
