package br.com.fitway.data.catalog

import androidx.room.withTransaction
import br.com.fitway.data.TrainingRepository
import br.com.fitway.data.local.FitWayDatabase
import br.com.fitway.data.toDomain
import br.com.fitway.data.toEntity
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.UserProfile

class CatalogSeeder(
    private val database: FitWayDatabase,
    private val training: TrainingRepository,
) {

    suspend fun seedIfNeeded() {
        val workoutDao = database.workoutDao()
        database.withTransaction {
            WorkoutCatalog.workouts.forEach { workout ->
                val existingId = workoutDao.idOfCatalogKey(requireNotNull(workout.catalogKey))
                val exercises = workout.exercises.map { it.toEntity() }
                when {
                    existingId == null -> workoutDao.saveWithExercises(workout.toEntity(updatedAt = 0), exercises)
                    workoutDao.findById(existingId)?.toDomain()?.withoutIds() != workout ->
                        workoutDao.saveWithExercises(workout.toEntity(updatedAt = 0).copy(id = existingId), exercises)
                }
            }
        }
        if (database.trainingDao().profile() == null) {
            training.updateProfile { UserProfile() }
            val today = training.today()
            val entries = WorkoutCatalog.starterPlan.flatMap { (offset, keys) ->
                keys.mapNotNull { key -> workoutDao.idOfCatalogKey(key)?.let { it to today.plusDays(offset) } }
            }
            training.schedule(entries)
        }
    }
}

private fun Workout.withoutIds() = copy(id = 0, updatedAt = 0, exercises = exercises.map { it.copy(id = 0) })
