package org.mobile.resort.services.data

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
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.network.ApiException

interface ServiceApi {
    suspend fun getServices(): List<ServiceDto>

    suspend fun getSlots(serviceId: String, date: LocalDate): List<ServiceSlotDto>

    suspend fun getMyBookings(): List<GuestBookingDto>

    suspend fun createBooking(bookingId: String, request: CreateServiceBookingDto, key: String): ServiceBookingDto

    suspend fun getBookings(bookingId: String): List<ServiceBookingDto>

    suspend fun cancelBooking(serviceBookingId: String): ServiceBookingDto
}

class KtorServiceApi(
    private val client: HttpClient,
    private val baseUrl: () -> String,
    private val accessToken: () -> String?,
    private val onUnauthorized: () -> Unit = {},
) : ServiceApi {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun getServices() =
        json.decodeFromString<ServiceListDto>(client.get("${baseUrl()}/services").bodyOrThrow()).items

    override suspend fun getSlots(serviceId: String, date: LocalDate) =
        json
            .decodeFromString<ServiceSlotListDto>(
                client
                    .get("${baseUrl()}/services/$serviceId/slots") { parameter("date", date.toString()) }
                    .bodyOrThrow()
            )
            .items

    override suspend fun getMyBookings() =
        json
            .decodeFromString<GuestBookingListDto>(
                client.get("${baseUrl()}/bookings/mine") { authorize() }.bodyOrThrow()
            )
            .items

    override suspend fun createBooking(
        bookingId: String,
        request: CreateServiceBookingDto,
        key: String,
    ) =
        json.decodeFromString<ServiceBookingDto>(
            client
                .post("${baseUrl()}/bookings/$bookingId/services") {
                    authorize()
                    header("Idempotency-Key", key)
                    contentType(ContentType.Application.Json)
                    setBody(json.encodeToString(request))
                }
                .bodyOrThrow()
        )

    override suspend fun getBookings(bookingId: String) =
        json
            .decodeFromString<ServiceBookingListDto>(
                client.get("${baseUrl()}/bookings/$bookingId/services") { authorize() }.bodyOrThrow()
            )
            .items

    override suspend fun cancelBooking(serviceBookingId: String) =
        json.decodeFromString<ServiceBookingDto>(
            client.post("${baseUrl()}/service-bookings/$serviceBookingId/cancel") { authorize() }.bodyOrThrow()
        )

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
