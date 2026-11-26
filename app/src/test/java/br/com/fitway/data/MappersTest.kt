package br.com.fitway.data

import br.com.fitway.data.local.entity.ExerciseEntity
import br.com.fitway.data.local.entity.WorkoutEntity
import br.com.fitway.data.local.entity.WorkoutWithExercises
import br.com.fitway.domain.model.Audience
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.TrainingEnvironment
import org.junit.Assert.assertEquals
import org.junit.Test

class MappersTest {

    @Test
    fun `exercises are returned in saved order`() {
        val stored = WorkoutWithExercises(
            workout = WorkoutEntity(
                id = 7,
                title = "Mobilidade",
                description = "",
                environment = TrainingEnvironment.HOME,
                level = FitnessLevel.BEGINNER,
                audience = Audience.SENIOR,
                durationMinutes = 15,
                updatedAt = 100,
            ),
            exercises = listOf(
                exercise(id = 2, position = 1, name = "Marcha parada"),
                exercise(id = 1, position = 0, name = "Sentar e levantar"),
            ),
        )

        val workout = stored.toDomain()

        assertEquals(listOf("Sentar e levantar", "Marcha parada"), workout.exercises.map { it.name })
        assertEquals(Audience.SENIOR, workout.audience)
    }

    @Test
    fun `workout keeps its id and receives the save timestamp`() {
        val workout = WorkoutWithExercises(
            workout = WorkoutEntity(3, "Corrida", "", TrainingEnvironment.OUTDOOR, FitnessLevel.ADVANCED, Audience.ATHLETE, 40, 1),
            exercises = emptyList(),
        ).toDomain()

        val entity = workout.toEntity(updatedAt = 999)

        assertEquals(3L, entity.id)
        assertEquals(999L, entity.updatedAt)
    }

    private fun exercise(id: Long, position: Int, name: String) = ExerciseEntity(
        id = id,
        workoutId = 7,
        position = position,
        name = name,
        sets = 2,
        reps = 10,
        durationSeconds = null,
        restSeconds = 30,
        notes = null,
    )
}
