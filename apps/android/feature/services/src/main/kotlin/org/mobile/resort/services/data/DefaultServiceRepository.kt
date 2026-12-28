package org.mobile.resort.services.data

import java.time.LocalDate
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import org.mobile.resort.core.network.ApiException

class DefaultServiceRepository(
    private val api: ServiceApi,
    private val newIdempotencyKey: () -> String = { UUID.randomUUID().toString() },
) : ServiceRepository {
    private val mapper = ServiceCacheMapper()
    private val pendingKeys = mutableMapOf<String, String>()

    override suspend fun loadGuestContext() = call {
        val bookings = api.getMyBookings()
        val selected = bookings.firstOrNull { it.status == "CHECKED_IN" } ?: bookings.firstOrNull()
        selected?.let {
            ServiceGuestDemoContext(
                bookingId = it.id,
                isCheckedIn = it.status == "CHECKED_IN",
                bookingGuests = it.guests,
            )
        }
    }

    override suspend fun loadServices() = call { api.getServices().map(mapper::service).filter { it.active } }

    override suspend fun loadSlots(serviceId: String, date: LocalDate) = call {
        api.getSlots(serviceId, date).filter { it.active }.map(mapper::slot)
    }

    override suspend fun loadBookings(bookingId: String) = call { api.getBookings(bookingId).map(mapper::booking) }

    override suspend fun submitBooking(
        bookingId: String,
        serviceId: String,
        slotId: String,
        participants: Int,
        specialInstructions: String?,
    ): Result<ServiceBookingDemoModel> {
        val note = specialInstructions?.trim()?.takeIf { it.isNotEmpty() }
        val request = CreateServiceBookingDto(slotId, participants, note)
        val intent = "$bookingId|$serviceId|$slotId|$participants|${note.orEmpty()}"
        val key = pendingKeys.getOrPut(intent, newIdempotencyKey)
        val result = call { mapper.booking(api.createBooking(bookingId, request, key)) }
        val error = result.exceptionOrNull()
        val definitiveRejection =
            error is ApiException &&
                error.code in
                    setOf(
                        "VALIDATION_ERROR",
                        "UNAUTHENTICATED",
                        "FORBIDDEN",
                        "NOT_FOUND",
                        "SERVICE_FULL",
                        "SERVICE_ALREADY_STARTED",
                        "INVALID_STATE",
                        "PAYMENT_REQUIRED",
                        "IDEMPOTENCY_KEY_REUSED",
                    )
        if (error == null || definitiveRejection) pendingKeys.remove(intent)
        return result
    }

    override suspend fun cancelServiceBooking(bookingId: String, serviceBookingId: String) = call {
        mapper.booking(api.cancelBooking(serviceBookingId))
    }

    private suspend fun <T> call(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            Result.failure(error)
        }
}
