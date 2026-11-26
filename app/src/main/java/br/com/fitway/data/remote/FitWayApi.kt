package br.com.fitway.data.remote

import br.com.fitway.domain.model.TrainingEnvironment
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class FitWayApi(private val client: HttpClient) {

    suspend fun gyms(): List<GymDto> = client.get("gyms").body()

    suspend fun professionals(gymId: String? = null): List<ProfessionalDto> =
        client.get("professionals") {
            gymId?.let { parameter("gymId", it) }
        }.body()

    suspend fun sharedWorkouts(environment: TrainingEnvironment? = null): List<SharedWorkoutDto> =
        client.get("workouts/shared") {
            environment?.let { parameter("environment", it.name) }
        }.body()

    suspend fun shareWorkout(workout: SharedWorkoutDto): SharedWorkoutDto =
        client.post("workouts/shared") {
            contentType(ContentType.Application.Json)
            setBody(workout)
        }.body()
}
