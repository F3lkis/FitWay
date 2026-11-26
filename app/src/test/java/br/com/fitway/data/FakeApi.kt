package br.com.fitway.data

import br.com.fitway.data.remote.FitWayApi
import br.com.fitway.data.remote.createHttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpStatusCode

object FakeApi {
    val instance: FitWayApi by lazy {
        FitWayApi(createHttpClient("http://localhost/", MockEngine { respondError(HttpStatusCode.ServiceUnavailable) }))
    }
}
