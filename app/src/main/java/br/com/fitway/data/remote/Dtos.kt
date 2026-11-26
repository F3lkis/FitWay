package br.com.fitway.data.remote

import br.com.fitway.domain.model.Audience
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.TrainingEnvironment
import kotlinx.serialization.Serializable

@Serializable
data class GymDto(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

@Serializable
data class ProfessionalDto(
    val id: String,
    val name: String,
    val specialty: String,
    val gymId: String? = null,
)

@Serializable
data class SharedExerciseDto(
    val name: String,
    val sets: Int,
    val reps: Int? = null,
    val durationSeconds: Int? = null,
    val restSeconds: Int = 60,
    val notes: String? = null,
)

@Serializable
data class SharedWorkoutDto(
    val id: String? = null,
    val title: String,
    val description: String = "",
    val environment: TrainingEnvironment,
    val level: FitnessLevel,
    val audience: Audience = Audience.GENERAL,
    val durationMinutes: Int,
    val exercises: List<SharedExerciseDto> = emptyList(),
    val authorName: String? = null,
)
