package br.com.fitway.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val FitWayColorScheme = lightColorScheme(
    primary = FitWayColors.Lime,
    onPrimary = FitWayColors.Ink,
    secondary = FitWayColors.Ink,
    onSecondary = FitWayColors.White,
    tertiary = FitWayColors.Purple,
    onTertiary = FitWayColors.Ink,
    background = FitWayColors.Background,
    onBackground = FitWayColors.Ink,
    surface = FitWayColors.White,
    onSurface = FitWayColors.Ink,
    surfaceVariant = FitWayColors.TagGrey,
    onSurfaceVariant = FitWayColors.Ink.copy(alpha = 0.7f),
)

@Composable
fun FitWayTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FitWayColorScheme,
        typography = FitWayMaterialTypography,
        content = content,
    )
}
