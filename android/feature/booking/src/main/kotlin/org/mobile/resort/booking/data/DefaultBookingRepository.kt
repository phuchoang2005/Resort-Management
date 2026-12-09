package org.mobile.resort.booking.data

import java.io.IOException
import java.time.LocalDate
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.Invoice
import org.mobile.resort.core.network.ApiException

class DefaultBookingRepository(
    private val api: BookingApi,
    private val newIdempotencyKey: () -> String = { UUID.randomUUID().toString() },
) : BookingRepository {
    private val pendingKeys = mutableMapOf<CreateBookingDto, String>()

    override suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int): Result<List<AvailableRoom>> =
        call { api.searchAvailable(checkIn, checkOut, guests).map { it.toModel() } }

    override suspend fun createBooking(
        roomId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
        guests: Int,
    ): Result<BookingSummary> {
        val request = CreateBookingDto(roomId, checkIn.toString(), checkOut.toString(), guests)
        val key = pendingKeys.getOrPut(request, newIdempotencyKey)
        return call { api.createBooking(request, key).toModel() }
            .also { if (it.exceptionOrNull() !is IOException) pendingKeys.remove(request) }
    }

    override suspend fun getMyBookings(): Result<List<BookingSummary>> =
        call { api.getMyBookings().map { it.toModel() } }

    override suspend fun getBooking(id: String): Result<BookingSummary> =
        call { api.getBooking(id).toModel() }

    override suspend fun cancelBooking(id: String): Result<BookingSummary> =
        call { api.cancelBooking(id).toModel() }

    override suspend fun getInvoice(bookingId: String): Result<Invoice> =
        Result.failure(InvoiceNotReadyException())

    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: ApiException) {
        Result.failure(
            when (e.code) {
                "ROOM_UNAVAILABLE" -> RoomUnavailableException()
                "INVALID_STATE" -> InvalidBookingStateException()
                else -> e
            },
        )
    } catch (e: IOException) {
        Result.failure(IOException("Không kết nối được máy chủ", e))
    }
}
