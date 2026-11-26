package br.com.fitway.data.remote

import br.com.fitway.data.PartnerRepository
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.TrainingEnvironment
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FitWayApiTest {

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    @Test
    fun `gyms are read from the gyms endpoint ignoring unknown fields`() = runTest {
        val engine = MockEngine { request ->
            assertEquals("http://localhost/gyms", request.url.toString())
            respond(
                """[{"id":"1","name":"Academia Centro","address":"Rua A, 10","rating":4.8}]""",
                HttpStatusCode.OK,
                jsonHeaders,
            )
        }
        val api = FitWayApi(createHttpClient("http://localhost/", engine))

        assertEquals(listOf(GymDto(id = "1", name = "Academia Centro", address = "Rua A, 10")), api.gyms())
    }

    @Test
    fun `shared workouts are filtered by environment`() = runTest {
        val engine = MockEngine { request ->
            assertEquals("OUTDOOR", request.url.parameters["environment"])
            respond("[]", HttpStatusCode.OK, jsonHeaders)
        }
        val api = FitWayApi(createHttpClient("http://localhost/", engine))

        assertEquals(emptyList<SharedWorkoutDto>(), api.sharedWorkouts(TrainingEnvironment.OUTDOOR))
    }

    @Test
    fun `sharing a workout posts it as json`() = runTest {
        val workout = SharedWorkoutDto(
            title = "Treino em casa",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 20,
        )
        val engine = MockEngine { request ->
            assertEquals(HttpMethod.Post, request.method)
            val body = request.body.toByteArray().decodeToString()
            assertTrue(body, body.contains("\"environment\":\"HOME\""))
            respond(FitWayJson.encodeToString(SharedWorkoutDto.serializer(), workout.copy(id = "abc")), HttpStatusCode.Created, jsonHeaders)
        }
        val api = FitWayApi(createHttpClient("http://localhost/", engine))

        assertEquals("abc", api.shareWorkout(workout).id)
    }

    @Test
    fun `server errors become a failed result in the repository`() = runTest {
        val engine = MockEngine { respond("", HttpStatusCode.InternalServerError) }
        val repository = PartnerRepository(FitWayApi(createHttpClient("http://localhost/", engine)))

        assertTrue(repository.gyms().isFailure)
    }
}
