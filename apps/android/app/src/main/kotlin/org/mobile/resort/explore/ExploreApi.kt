package org.mobile.resort.explore

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.network.dto.AdminListDto
import org.mobile.resort.core.network.dto.RoomTypeDto

@Serializable
data class PlaceDto(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val address: String,
    val openingHours: String,
    val latitude: Double? = null,
    val longitude: Double? = null,
)

class ExploreApi(
    private val client: HttpClient = ApiClientFactory.client,
    private val baseUrl: () -> String = { ApiClientFactory.baseUrl },
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun roomTypes(): List<RoomTypeDto> = items("room-types")

    suspend fun places(): List<PlaceDto> = items("resort/places")

    private suspend inline fun <reified T> items(path: String): List<T> {
        val response = client.get("${baseUrl()}/$path")
        val body = response.bodyAsText()
        if (response.status.value !in 200..299) throw ApiErrorMapper.parse(response.status.value, body)
        return json.decodeFromString<AdminListDto<T>>(body).items
    }
}
