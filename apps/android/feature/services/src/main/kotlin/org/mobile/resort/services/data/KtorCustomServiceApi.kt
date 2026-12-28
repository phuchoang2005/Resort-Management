package org.mobile.resort.services.data

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class KtorCustomServiceApi(
    private val client: HttpClient,
    private val baseUrl: () -> String,
    private val token: () -> String?,
    private val onUnauthorized: () -> Unit = {},
) : CustomServiceApi {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun list(bookingId: String) =
        client
            .get("${baseUrl()}/bookings/$bookingId/custom-service-requests") { authorize(token()) }
            .decode<CustomServiceRequestListDto>(onUnauthorized)
            .items

    override suspend fun create(bookingId: String, body: CreateCustomServiceRequestDto, key: String) =
        client
            .post("${baseUrl()}/bookings/$bookingId/custom-service-requests") {
                authorize(token())
                header("Idempotency-Key", key)
                contentType(ContentType.Application.Json)
                setBody(json.encodeToString(body))
            }
            .decode<CustomServiceRequestDto>(onUnauthorized)

    override suspend fun accept(requestId: String, key: String) =
        client
            .post("${baseUrl()}/custom-service-requests/$requestId/accept") {
                authorize(token())
                header("Idempotency-Key", key)
            }
            .decode<CustomServiceRequestDto>(onUnauthorized)

    override suspend fun decline(requestId: String) =
        client
            .post("${baseUrl()}/custom-service-requests/$requestId/decline") { authorize(token()) }
            .decode<CustomServiceRequestDto>(onUnauthorized)
}
