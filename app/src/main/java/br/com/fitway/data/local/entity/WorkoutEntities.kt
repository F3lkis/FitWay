package br.com.fitway.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import br.com.fitway.domain.model.Audience
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.Placement
import br.com.fitway.domain.model.TrainingEnvironment
import br.com.fitway.domain.model.WorkoutKind

@Entity(
    tableName = "workouts",
    indices = [
        Index("environment"),
        Index("kind"),
        Index(value = ["catalog_key"], unique = true),
    ],
)
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val environment: TrainingEnvironment,
    val level: FitnessLevel,
    val audience: Audience,
    @ColumnInfo(name = "duration_minutes") val durationMinutes: Int,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(defaultValue = "WORKOUT") val kind: WorkoutKind = WorkoutKind.WORKOUT,
    @ColumnInfo(defaultValue = "") val goal: String = "",
    @ColumnInfo(defaultValue = "0") val calories: Int = 0,
    @ColumnInfo(defaultValue = "1") val rounds: Int = 1,
    @ColumnInfo(name = "image_key") val imageKey: String? = null,
    @ColumnInfo(name = "catalog_key") val catalogKey: String? = null,
    @ColumnInfo(defaultValue = "NONE") val placement: Placement = Placement.NONE,
)

@Entity(
    tableName = "exercises",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workout_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("workout_id")],
)
data class ExerciseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    val position: Int,
    val name: String,
    val sets: Int,
    val reps: Int?,
    @ColumnInfo(name = "duration_seconds") val durationSeconds: Int?,
    @ColumnInfo(name = "rest_seconds") val restSeconds: Int,
    val notes: String?,
    @ColumnInfo(name = "image_key") val imageKey: String? = null,
)

data class WorkoutWithExercises(
    @Embedded val workout: WorkoutEntity,
    @Relation(parentColumn = "id", entityColumn = "workout_id")
    val exercises: List<ExerciseEntity>,
)
