package br.com.fitway.ui.theme

import androidx.compose.foundation.background
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape

@Immutable
data class FigmaLinearGradient(
    val a: Float,
    val b: Float,
    val c: Float,
    val stops: List<Pair<Float, Color>>,
) {
    val brush: ShaderBrush get() = FigmaGradientBrush(this)

    fun mirroredHorizontally(): FigmaLinearGradient = copy(a = -a, c = c + a)
}

private data class FigmaGradientBrush(private val gradient: FigmaLinearGradient) : ShaderBrush() {
    override fun createShader(size: Size): Shader {
        val colors = gradient.stops.map { it.second }
        val positions = gradient.stops.map { it.first }
        val gx = if (size.width > 0f) gradient.a / size.width else 0f
        val gy = if (size.height > 0f) gradient.b / size.height else 0f
        val lengthSquared = gx * gx + gy * gy
        if (lengthSquared == 0f) {
            val t = gradient.c.coerceIn(0f, 1f)
            return LinearGradientShader(Offset(-t, 0f), Offset(1f - t, 0f), colors, positions)
        }
        val step = Offset(gx / lengthSquared, gy / lengthSquared)
        val start = step * -gradient.c
        return LinearGradientShader(from = start, to = start + step, colors = colors, colorStops = positions)
    }
}

fun Modifier.figmaGradient(gradient: FigmaLinearGradient, shape: Shape = RectangleShape): Modifier =
    background(gradient.brush, shape)

object FitWayGradients {
    val CardShade = FigmaLinearGradient(
        a = 1.5516765f, b = 0.0482128f, c = -0.5692713f,
        stops = listOf(0f to Color.Black.copy(alpha = 0.51f), 1f to Color.Black.copy(alpha = 0f)),
    )

    val CardTextShade = FigmaLinearGradient(
        a = 0.6363517f, b = 0.0032608f, c = 0.4140493f,
        stops = listOf(0f to Color(0xFF353535), 1f to Color(0x004B4B4B)),
    )

    val BannerShade = FigmaLinearGradient(
        a = 1.3274655f, b = 0.0168407f, c = -0.336494f,
        stops = listOf(0f to Color.Black.copy(alpha = 0.5f), 1f to Color.Black.copy(alpha = 0f)),
    )

    val BannerTextShade = FigmaLinearGradient(
        a = 0.9019608f, b = 0f, c = 0.1196078f,
        stops = listOf(0f to Color(0xFF3C3C3C), 1f to Color(0x00000000)),
    )

    val MediaBottomShade = FigmaLinearGradient(
        a = -0.0544601f, b = -0.8582222f, c = 0.9377512f,
        stops = listOf(0f to Color(0xFF1D1D1D), 1f to Color(0x00686868)),
    )

    val StatsPillBorder = FigmaLinearGradient(
        a = -0.3209484f, b = 0.0440438f, c = 0.6123351f,
        stops = listOf(
            0f to FitWayColors.Lime,
            0.414f to FitWayColors.Lime.copy(alpha = 0.01f),
            0.4711f to FitWayColors.Lime.copy(alpha = 0f),
            0.5357f to FitWayColors.Lime.copy(alpha = 0.01f),
            1f to FitWayColors.Lime,
        ),
    )

    val OnboardingFade = FigmaLinearGradient(
        a = 0f, b = 1f, c = 0f,
        stops = listOf(0f to Color(0x00FFFFFF), 1f to Color.White),
    )
}
