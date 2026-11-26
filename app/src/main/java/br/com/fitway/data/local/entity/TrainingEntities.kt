package br.com.fitway.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation
import br.com.fitway.domain.model.TrainingEnvironment

@Entity(
    tableName = "schedules",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workout_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("epoch_day"), Index(value = ["workout_id", "epoch_day"], unique = true)],
)
data class ScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

data class ScheduleWithWorkout(
    @Embedded val schedule: ScheduleEntity,
    @Relation(entity = WorkoutEntity::class, parentColumn = "workout_id", entityColumn = "id")
    val workout: WorkoutWithExercises,
)

@Entity(
    tableName = "sessions",
    foreignKeys = [
        ForeignKey(
            entity = WorkoutEntity::class,
            parentColumns = ["id"],
            childColumns = ["workout_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("epoch_day"), Index("workout_id")],
)
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "workout_id") val workoutId: Long,
    @ColumnInfo(name = "epoch_day") val epochDay: Long,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "finished_at") val finishedAt: Long,
    @ColumnInfo(name = "completed_steps") val completedSteps: Int,
    @ColumnInfo(name = "total_steps") val totalSteps: Int,
    @ColumnInfo(name = "duration_seconds") val durationSeconds: Int,
    val calories: Int,
)

@Entity(tableName = "water_intake")
data class WaterEntity(
    @PrimaryKey @ColumnInfo(name = "epoch_day") val epochDay: Long,
    val cups: Int,
)

@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    @ColumnInfo(name = "preferred_environment") val preferredEnvironment: TrainingEnvironment,
    @ColumnInfo(name = "water_goal") val waterGoal: Int,
    @ColumnInfo(name = "onboarding_done") val onboardingDone: Boolean,
    val email: String? = null,
    @ColumnInfo(name = "reminders_enabled", defaultValue = "1") val remindersEnabled: Boolean = true,
    @ColumnInfo(name = "reminder_minutes", defaultValue = "420") val reminderMinutes: Int = 420,
)
