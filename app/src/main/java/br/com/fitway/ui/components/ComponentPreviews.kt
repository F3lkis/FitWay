package br.com.fitway.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.fitway.R
import br.com.fitway.data.catalog.WorkoutCatalog
import br.com.fitway.ui.art.ArtSlot
import br.com.fitway.ui.art.WorkoutArt
import br.com.fitway.ui.art.WorkoutImage
import br.com.fitway.ui.sample.PreviewData
import br.com.fitway.ui.theme.FitWayColors
import br.com.fitway.ui.theme.FitWayGradients
import br.com.fitway.ui.theme.FitWayTheme
import br.com.fitway.ui.theme.FitWayType
import java.time.LocalDate

private const val LIGHT = 0xFFF7F6FA
private const val DARK = 0xFF192126

@Preview(name = "Botões", group = "Componentes", showBackground = true, backgroundColor = LIGHT, widthDp = 390)
@Composable
private fun ButtonsPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FitWayButton("Começar treino", onClick = {})
            FitWayButton(
                "Comece já",
                onClick = {},
                containerColor = FitWayColors.Ink,
                contentColor = FitWayColors.White,
                textStyle = FitWayType.ButtonAlt,
            )
            FitWayButton(
                "Entrando…",
                onClick = {},
                containerColor = FitWayColors.Ink,
                contentColor = FitWayColors.White,
                textStyle = FitWayType.ButtonAlt,
                enabled = false,
            )
        }
    }
}

@Preview(name = "Barra inferior em cada aba", group = "Componentes", showBackground = true, backgroundColor = LIGHT, widthDp = 390)
@Composable
private fun BottomBarPreview() {
    FitWayTheme {
        Column(Modifier.padding(horizontal = 25.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FitWayTab.entries.forEach { tab -> FitWayBottomBar(selectedTab = tab, onTabSelected = {}) }
        }
    }
}

@Preview(name = "Etiquetas e progresso", group = "Componentes", showBackground = true, backgroundColor = LIGHT, widthDp = 390)
@Composable
private fun BadgesPreview() {
    FitWayTheme {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DifficultyBadge("Iniciante")
                DifficultyBadge("Intermediário")
                DifficultyBadge("Experiente")
                DifficultyBadge("Intermediário", textStyle = FitWayType.BadgeTiny)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoTag("10 min")
                InfoTag("Iniciante")
                InfoTag("20 reps")
            }
            LabeledProgressBar(progress = 0f, modifier = Modifier.size(209.dp, 16.dp))
            LabeledProgressBar(progress = 0.45f, modifier = Modifier.size(209.dp, 16.dp))
            LabeledProgressBar(progress = 0.75f, modifier = Modifier.size(209.dp, 16.dp))
            LabeledProgressBar(progress = 1f, modifier = Modifier.size(209.dp, 16.dp), colors = ProgressColors.Green)
            LabeledProgressBar(progress = 0.45f, modifier = Modifier.size(131.dp, 13.dp), height = 13.dp)
        }
    }
}

@Preview(name = "Pill de tempo e calorias", group = "Componentes", showBackground = true, backgroundColor = DARK, widthDp = 390)
@Composable
private fun MediaStatsPillPreview() {
    FitWayTheme {
        Column(
            Modifier
                .background(FitWayColors.Ink)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            MediaStatsPill(
                listOf(
                    MediaStat(R.drawable.ic_timer, "Tempo", "20 min"),
                    MediaStat(R.drawable.ic_flame, "Calorias", "95 kcal"),
                ),
            )
            MediaStatsPill(
                listOf(MediaStat(R.drawable.ic_timer, "Tempo", "20 min")),
                borderGradient = FitWayGradients.StatsPillBorder.mirroredHorizontally(),
            )
        }
    }
}

@Preview(name = "Linhas de exercício", group = "Componentes", showBackground = true, backgroundColor = DARK, widthDp = 390)
@Composable
private fun ExerciseRowsPreview() {
    val legs = WorkoutCatalog.byKey("treino-de-pernas")
    val pushups = WorkoutCatalog.byKey("flexoes")
    FitWayTheme {
        Column(
            Modifier
                .background(FitWayColors.Ink)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            legs.exercises.forEachIndexed { index, exercise -> ExerciseRow(exercise.toUi(index), onPlay = {}) }
            ExerciseRow(pushups.exercises[0].toUi(0), onPlay = {})
        }
    }
}

@Preview(name = "Barras superiores", group = "Componentes", showBackground = true, backgroundColor = DARK, widthDp = 390)
@Composable
private fun TopBarsPreview() {
    FitWayTheme {
        Column(Modifier.background(FitWayColors.Ink), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            DetailTopBar(title = "Seu Treino", onBack = {})
            DetailTopBar(
                title = "Desafio",
                onBack = {},
                action = { Text("Agendar", style = FitWayType.Link, color = FitWayColors.Lime) },
            )
            Box(Modifier.background(FitWayColors.Background)) {
                DetailTopBar(title = "Agenda", onBack = {}, contentColor = FitWayColors.Ink)
            }
        }
    }
}

@Preview(name = "Semana do calendário", group = "Componentes", showBackground = true, backgroundColor = LIGHT, widthDp = 390)
@Composable
private fun WeekStripPreview() {
    FitWayTheme {
        Column(Modifier.padding(vertical = 12.dp)) {
            WeekStrip(
                days = PreviewData.calendarDays,
                selectedDate = LocalDate.of(2026, 11, 24),
                onDateSelected = {},
                onPreviousWeek = {},
                onNextWeek = {},
            )
        }
    }
}

@Preview(name = "Fotos do catálogo", group = "Componentes", showBackground = true, backgroundColor = LIGHT, widthDp = 390)
@Composable
private fun WorkoutArtPreview() {
    FitWayTheme {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            WorkoutArt.keys.chunked(4).forEach { keys ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    keys.forEach { key ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            WorkoutImage(key, ArtSlot.Tile, Modifier.size(80.dp), RoundedCornerShape(12.dp))
                            Text(key, style = FitWayType.Tag, color = FitWayColors.Ink)
                        }
                    }
                }
            }
            WorkoutImage(null, ArtSlot.Tile, Modifier.size(80.dp), RoundedCornerShape(12.dp))
        }
    }
}
