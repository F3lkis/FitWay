package br.com.fitway.data

import br.com.fitway.data.remote.FitWayApi
import br.com.fitway.domain.model.Gym
import br.com.fitway.domain.model.Professional

class PartnerRepository(private val api: FitWayApi) {

    suspend fun gyms(): Result<List<Gym>> = safeCall {
        api.gyms().map { it.toDomain() }
    }

    suspend fun professionals(gymId: String? = null): Result<List<Professional>> = safeCall {
        api.professionals(gymId).map { it.toDomain() }
    }
}
