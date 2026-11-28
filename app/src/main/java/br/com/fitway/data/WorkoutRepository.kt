package br.com.fitway.data

import br.com.fitway.data.local.WorkoutDao
import br.com.fitway.data.remote.FitWayApi
import br.com.fitway.domain.model.Placement
import br.com.fitway.domain.model.TrainingEnvironment
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class WorkoutRepository(
    private val dao: WorkoutDao,
    private val api: FitWayApi,
    private val now: () -> Long = System::currentTimeMillis,
) {

    fun observeWorkout(id: Long): Flow<Workout?> = dao.observeById(id).map { it?.toDomain() }

    fun observeAll(): Flow<List<Workout>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeByKind(kind: WorkoutKind): Flow<List<Workout>> =
        dao.observeByKind(kind).map { list -> list.map { it.toDomain() } }

    fun observeByPlacement(placement: Placement): Flow<List<Workout>> =
        dao.observeByPlacement(placement).map { list -> list.map { it.toDomain() } }

    suspend fun findWorkout(id: Long): Workout? = dao.findById(id)?.toDomain()

    suspend fun save(workout: Workout): Long =
        dao.saveWithExercises(workout.toEntity(now()), workout.exercises.map { it.toEntity() })

    suspend fun delete(id: Long) = dao.deleteWorkout(id)

    suspend fun share(workout: Workout): Result<Unit> =
        safeCall { api.shareWorkout(workout.toSharedDto()) }.map { }

    suspend fun sharedWorkouts(environment: TrainingEnvironment? = null): Result<List<Workout>> = safeCall {
        api.sharedWorkouts(environment).map { it.toDomain() }
    }
}
