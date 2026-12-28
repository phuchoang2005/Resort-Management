package org.mobile.resort.requests.data

import io.ktor.client.HttpClient
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.contentType
import io.ktor.http.encodeURLPathPart
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.network.dto.CreateSupportRequestDto
import org.mobile.resort.core.network.dto.SupportRequestDto

@Serializable
internal data class RequestBookingDto(
    val id: String,
    val code: String,
    val status: BookingStatus,
    val room: RequestRoomDto? = null,
)

@Serializable internal data class RequestRoomDto(val number: String)

@Serializable private data class RequestItems<T>(val items: List<T>)

internal class RequestApi(private val client: HttpClient, private val baseUrl: () -> String) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun bookings(token: String): List<RequestBookingDto> =
        execute<RequestItems<RequestBookingDto>>(token, "bookings/mine").items

    suspend fun booking(token: String, id: String): RequestBookingDto =
        execute(token, "bookings/${id.encodeURLPathPart()}")

    suspend fun places(token: String): List<RequestPlace> =
        execute<RequestItems<RequestPlace>>(token, "resort/places").items.filter { it.active }

    suspend fun requests(token: String, bookingId: String): List<SupportRequestDto> =
        execute<RequestItems<SupportRequestDto>>(token, "bookings/${bookingId.encodeURLPathPart()}/requests").items

    suspend fun create(
        token: String,
        bookingId: String,
        key: String,
        body: CreateSupportRequestDto,
    ): SupportRequestDto =
        execute(
            token,
            "bookings/${bookingId.encodeURLPathPart()}/requests",
            HttpMethod.Post,
            json.encodeToString(body),
            key,
        )

    suspend fun cancel(token: String, id: String): SupportRequestDto =
        execute(token, "requests/${id.encodeURLPathPart()}/cancel", HttpMethod.Post)

    private suspend inline fun <reified T> execute(
        token: String,
        path: String,
        verb: HttpMethod = HttpMethod.Get,
        payload: String? = null,
        key: String? = null,
    ): T {
        val response =
            client.request("${baseUrl()}/$path") {
                method = verb
                bearerAuth(token)
                if (key != null) headers.append("Idempotency-Key", key)
                if (payload != null) {
                    contentType(ContentType.Application.Json)
                    setBody(payload)
                }
            }
        if (response.status.value == 401) throw ApiException("UNAUTHENTICATED", "Phiên đăng nhập đã hết hạn.")
        val body = response.bodyAsText()
        if (response.status.value !in 200..299) throw ApiErrorMapper.parse(response.status.value, body)
        return json.decodeFromString(body)
    }
}
