package org.mobile.resort.services.data

import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import org.mobile.resort.core.network.ApiException

class DefaultCustomServiceRepository(
    private val api: CustomServiceApi,
    private val newKey: () -> String = { UUID.randomUUID().toString() },
) : CustomServiceRepository {
    private val pendingKeys = mutableMapOf<String, String>()

    override suspend fun loadRequests(bookingId: String) = call { api.list(bookingId).map { it.toModel() } }

    override suspend fun createRequest(
        bookingId: String,
        serviceId: String?,
        description: String,
        preferredAt: String,
        participants: Int,
    ) =
        idempotent("create|$bookingId|$serviceId|$description|$preferredAt|$participants") {
            api.create(bookingId, CreateCustomServiceRequestDto(description, preferredAt, participants, serviceId), it)
                .toModel()
        }

    override suspend fun acceptOffer(requestId: String) =
        idempotent("accept|$requestId") {
            api.accept(requestId, it).toModel()
        }

    override suspend fun declineOffer(requestId: String) = call { api.decline(requestId).toModel() }

    private suspend fun idempotent(
        intent: String,
        action: suspend (String) -> CustomServiceRequestModel,
    ): Result<CustomServiceRequestModel> {
        val key = pendingKeys.getOrPut(intent, newKey)
        val result = call { action(key) }
        if (result.isSuccess || result.exceptionOrNull()?.isDefinitive() == true) pendingKeys.remove(intent)
        return result
    }

    private fun Throwable.isDefinitive() =
        this is ApiException &&
            (code in
                setOf(
                    "VALIDATION_ERROR",
                    "FORBIDDEN",
                    "NOT_FOUND",
                    "INVALID_STATE",
                    "IDEMPOTENCY_KEY_REUSED",
                    "OFFER_EXPIRED",
                    "PAYMENT_REQUIRED",
                ) || code.startsWith("HTTP_4") && code != "HTTP_429")

    private suspend fun <T> call(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
}
