package org.mobile.resort.booking.data

import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import java.time.LocalDate
import kotlinx.serialization.json.Json
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.network.ApiException

interface BookingApi {
    suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int): List<AvailableRoomDto>

    suspend fun createBooking(request: CreateBookingDto, idempotencyKey: String): BookingDto

    suspend fun getMyBookings(): List<BookingDto>

    suspend fun getBooking(id: String): BookingDto

    suspend fun cancelBooking(id: String): BookingDto

    suspend fun getInvoice(bookingId: String): InvoiceDto
}

class KtorBookingApi(
    private val client: HttpClient,
    private val baseUrl: () -> String,
    private val accessToken: () -> String?,
    private val onUnauthorized: () -> Unit = {},
) : BookingApi {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int): List<AvailableRoomDto> {
        val response =
            client.get("${baseUrl()}/rooms/available") {
                parameter("checkIn", checkIn.toString())
                parameter("checkOut", checkOut.toString())
                parameter("guests", guests)
            }
        return json.decodeFromString<ItemsDto<AvailableRoomDto>>(response.bodyOrThrow()).items
    }

    override suspend fun createBooking(request: CreateBookingDto, idempotencyKey: String): BookingDto {
        val response =
            client.post("${baseUrl()}/bookings") {
                authorize()
                header("Idempotency-Key", idempotencyKey)
                contentType(ContentType.Application.Json)
                setBody(json.encodeToString(request))
            }
        return json.decodeFromString(response.bodyOrThrow())
    }

    override suspend fun getMyBookings(): List<BookingDto> {
        val response = client.get("${baseUrl()}/bookings/mine") { authorize() }
        return json.decodeFromString<ItemsDto<BookingDto>>(response.bodyOrThrow()).items
    }

    override suspend fun getBooking(id: String): BookingDto {
        val response = client.get("${baseUrl()}/bookings/$id") { authorize() }
        return json.decodeFromString(response.bodyOrThrow())
    }

    override suspend fun cancelBooking(id: String): BookingDto {
        val response = client.post("${baseUrl()}/bookings/$id/cancel") { authorize() }
        return json.decodeFromString(response.bodyOrThrow())
    }

    override suspend fun getInvoice(bookingId: String): InvoiceDto {
        val response = client.get("${baseUrl()}/bookings/$bookingId/invoice") { authorize() }
        return json.decodeFromString(response.bodyOrThrow())
    }

    private fun HttpRequestBuilder.authorize() {
        val token = accessToken() ?: throw ApiException("UNAUTHENTICATED", "Chưa đăng nhập")
        header("Authorization", "Bearer $token")
    }

    private suspend fun HttpResponse.bodyOrThrow(): String {
        val body = bodyAsText()
        if (status.value == 401) onUnauthorized()
        if (status.value !in 200..299) throw ApiErrorMapper.parse(status.value, body)
        return body
    }
}
