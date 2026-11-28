package br.com.fitway.data.catalog

import br.com.fitway.domain.model.Exercise
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.Placement
import br.com.fitway.domain.model.TrainingEnvironment
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind
import br.com.fitway.ui.art.WorkoutArt
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.math.roundToInt

class WorkoutCatalogTest {

    private val workouts = WorkoutCatalog.workouts

    @Test
    fun catalogKeysAreUniqueAndEveryRoutineIsComplete() {
        assertEquals(workouts.size, workouts.map { it.catalogKey }.toSet().size)
        workouts.forEach { workout ->
            assertTrue("${workout.title} sem exercícios", workout.exercises.isNotEmpty())
            assertTrue("${workout.title} sem duração", workout.durationMinutes > 0)
            assertTrue("${workout.title} sem calorias", workout.calories > 0)
            workout.exercises.forEach { exercise ->
                assertTrue("${exercise.name} sem tempo nem repetições", (exercise.durationSeconds ?: 0) > 0 || (exercise.reps ?: 0) > 0)
            }
        }
    }

    @Test
    fun estimatedTimeMatchesTheAnnouncedDuration() {
        workouts.filter { it.kind != WorkoutKind.CHALLENGE }.forEach { workout ->
            val gap = kotlin.math.abs(estimatedMinutes(workout) - workout.durationMinutes)
            assertTrue("${workout.title}: ${estimatedMinutes(workout)} min estimados", gap <= 2)
        }
    }

    @Test
    fun everyPhotoExists() {
        workouts.forEach { workout ->
            assertNotNull("foto ${workout.imageKey}", WorkoutArt.of(workout.imageKey))
            workout.exercises.forEach { assertNotNull("foto ${it.imageKey}", WorkoutArt.of(it.imageKey)) }
        }
    }

    @Test
    fun starterPlanUsesCatalogWorkouts() {
        val keys = workouts.map { it.catalogKey }.toSet()
        WorkoutCatalog.starterPlan.values.flatten().forEach { assertTrue(it, it in keys) }
    }

    @Test
    fun writesTheRoutinesReport() {
        val report = buildString {
            appendLine("# Rotinas de treino prontas do FitWay")
            appendLine()
            appendLine("Gerado a partir de `WorkoutCatalog` (${workouts.size} rotinas). Tempo estimado = rodadas × (exercício + descanso), contando 3 s por repetição; nos desafios a duração é a do cronômetro.")
            appendLine()
            appendLine("| Rotina | Tipo | Nível | Local | Duração anunciada | Tempo estimado | Calorias | Rodadas | Meta |")
            appendLine("|---|---|---|---|---|---|---|---|---|")
            workouts.forEach { w ->
                val estimated = if (w.kind == WorkoutKind.CHALLENGE) "cronômetro" else "${estimatedMinutes(w)} min"
                appendLine("| ${w.title} | ${w.kind.label()} | ${w.level.label()} | ${w.environment.label()} | ${w.durationMinutes} min | $estimated | ${w.calories} kcal | ${w.rounds} | ${w.goal} |")
            }
            WorkoutKind.entries.forEach { kind ->
                appendLine()
                appendLine("## ${kind.label()}")
                workouts.filter { it.kind == kind }.forEach { w ->
                    appendLine()
                    val highlight = when (w.placement) {
                        Placement.TRENDING -> " (Em Alta na Home)"
                        Placement.BANNER -> " (banner do Explorar)"
                        Placement.NONE -> ""
                    }
                    appendLine("### ${w.title}$highlight")
                    appendLine()
                    appendLine("${w.description}")
                    appendLine()
                    appendLine("${w.level.label()} · ${w.environment.label()} · ${w.durationMinutes} min · ${w.calories} kcal · ${w.rounds} rodada(s) · meta: ${w.goal} · chave `${w.catalogKey}`")
                    appendLine()
                    w.exercises.forEachIndexed { index, e -> appendLine("${index + 1}. ${e.name}: ${e.amount()}, descanso de ${e.restSeconds} s") }
                }
            }
            appendLine()
            appendLine("## Plano inicial (criado na primeira abertura)")
            appendLine()
            WorkoutCatalog.starterPlan.toSortedMap().forEach { (offset, keys) ->
                val titles = keys.map { key -> WorkoutCatalog.workouts.first { it.catalogKey == key }.title }
                val day = if (offset == 0L) "Hoje" else "Hoje + $offset dia(s)"
                appendLine("- $day: ${titles.joinToString()}")
            }
        }
        val dir = File("build/outputs/catalog").apply { mkdirs() }
        File(dir, "rotinas-de-treino.md").writeText(report)
    }

    private fun estimatedMinutes(workout: Workout): Int {
        val perRound = workout.exercises.sumOf { (it.durationSeconds ?: ((it.reps ?: 0) * 3)) + it.restSeconds }
        return (workout.rounds.coerceAtLeast(1) * perRound / 60.0).roundToInt()
    }

    private fun Exercise.amount() = durationSeconds?.let { "$it s" } ?: "$reps repetições"

    private fun WorkoutKind.label() = when (this) {
        WorkoutKind.WORKOUT -> "Treino"
        WorkoutKind.WARMUP -> "Aquecimento"
        WorkoutKind.CHALLENGE -> "Desafio"
    }

    private fun FitnessLevel.label() = when (this) {
        FitnessLevel.BEGINNER -> "Iniciante"
        FitnessLevel.INTERMEDIATE -> "Intermediário"
        FitnessLevel.ADVANCED -> "Experiente"
    }

    private fun TrainingEnvironment.label() = when (this) {
        TrainingEnvironment.HOME -> "Casa"
        TrainingEnvironment.GYM -> "Academia"
        TrainingEnvironment.OUTDOOR -> "Ao ar livre"
        TrainingEnvironment.WORK -> "Trabalho"
    }
}
