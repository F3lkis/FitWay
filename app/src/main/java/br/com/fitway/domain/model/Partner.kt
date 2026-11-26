package br.com.fitway.domain.model

data class Gym(
    val id: String,
    val name: String,
    val address: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

data class Professional(
    val id: String,
    val name: String,
    val specialty: String,
    val gymId: String? = null,
)
