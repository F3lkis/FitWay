package br.com.fitway.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import br.com.fitway.data.local.entity.ExerciseEntity
import br.com.fitway.data.local.entity.WorkoutEntity
import br.com.fitway.data.local.entity.WorkoutWithExercises
import br.com.fitway.domain.model.Placement
import br.com.fitway.domain.model.WorkoutKind
import kotlinx.coroutines.flow.Flow

@Dao
abstract class WorkoutDao {

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    abstract fun observeById(id: Long): Flow<WorkoutWithExercises?>

    @Transaction
    @Query("SELECT * FROM workouts ORDER BY id")
    abstract fun observeAll(): Flow<List<WorkoutWithExercises>>

    @Transaction
    @Query("SELECT * FROM workouts WHERE kind = :kind ORDER BY id")
    abstract fun observeByKind(kind: WorkoutKind): Flow<List<WorkoutWithExercises>>

    @Transaction
    @Query("SELECT * FROM workouts WHERE placement = :placement ORDER BY id")
    abstract fun observeByPlacement(placement: Placement): Flow<List<WorkoutWithExercises>>

    @Transaction
    @Query("SELECT * FROM workouts WHERE id = :id")
    abstract suspend fun findById(id: Long): WorkoutWithExercises?

    @Query("SELECT COUNT(*) FROM workouts WHERE catalog_key IS NOT NULL")
    abstract suspend fun catalogCount(): Int

    @Query("SELECT id FROM workouts WHERE catalog_key = :catalogKey")
    abstract suspend fun idOfCatalogKey(catalogKey: String): Long?

    @Insert
    abstract suspend fun insertWorkout(workout: WorkoutEntity): Long

    @Update
    abstract suspend fun updateWorkout(workout: WorkoutEntity)

    @Insert
    abstract suspend fun insertExercises(exercises: List<ExerciseEntity>)

    @Query("DELETE FROM exercises WHERE workout_id = :workoutId")
    abstract suspend fun deleteExercisesOf(workoutId: Long)

    @Query("DELETE FROM workouts WHERE id = :id")
    abstract suspend fun deleteWorkout(id: Long)

    @Transaction
    open suspend fun saveWithExercises(workout: WorkoutEntity, exercises: List<ExerciseEntity>): Long {
        val workoutId = if (workout.id == 0L) {
            insertWorkout(workout)
        } else {
            updateWorkout(workout)
            workout.id
        }
        deleteExercisesOf(workoutId)
        insertExercises(
            exercises.mapIndexed { index, exercise ->
                exercise.copy(id = 0, workoutId = workoutId, position = index)
            },
        )
        return workoutId
    }
}
