package br.com.fitway.domain.model

enum class TrainingEnvironment { HOME, GYM, OUTDOOR, WORK }

enum class FitnessLevel { BEGINNER, INTERMEDIATE, ADVANCED }

enum class Audience { GENERAL, WORKER, SENIOR, ATHLETE }

enum class WorkoutKind { WORKOUT, WARMUP, CHALLENGE }

enum class Placement { NONE, TRENDING, BANNER }

data class Exercise(
    val id: Long = 0,
    val name: String,
    val sets: Int,
    val reps: Int? = null,
    val durationSeconds: Int? = null,
    val restSeconds: Int = 60,
    val notes: String? = null,
    val imageKey: String? = null,
)

data class Workout(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val environment: TrainingEnvironment,
    val level: FitnessLevel,
    val audience: Audience = Audience.GENERAL,
    val durationMinutes: Int,
    val exercises: List<Exercise> = emptyList(),
    val updatedAt: Long = 0,
    val kind: WorkoutKind = WorkoutKind.WORKOUT,
    val goal: String = "",
    val calories: Int = 0,
    val rounds: Int = 1,
    val imageKey: String? = null,
    val catalogKey: String? = null,
    val placement: Placement = Placement.NONE,
) {
    val totalSteps: Int get() = (rounds.coerceAtLeast(1) * exercises.size).coerceAtLeast(1)
}
