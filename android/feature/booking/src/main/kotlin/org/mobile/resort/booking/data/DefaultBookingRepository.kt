package org.mobile.resort.booking.data

import java.io.IOException
import java.time.LocalDate
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.Invoice
import org.mobile.resort.core.database.booking.BookingDao
import org.mobile.resort.core.network.ApiException

class DefaultBookingRepository(
    private val api: BookingApi,
    private val cache: BookingDao,
    private val currentGuestId: () -> String?,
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
        return call { api.createBooking(request, key) }
            .also { if (it.exceptionOrNull() !is IOException) pendingKeys.remove(request) }
            .saved()
    }

    override suspend fun getMyBookings(): Result<List<BookingSummary>> {
        val guestId = currentGuestId()
        return call { api.getMyBookings() }
            .onSuccess { items -> guestId?.let { cache.replaceMine(it, items.map { dto -> dto.toEntity() }) } }
            .map { items -> items.map { it.toModel() } }
            .orCached { guestId?.let { cache.getMine(it) }?.takeIf { it.isNotEmpty() }?.map { it.toModel() } }
    }

    override fun observeMyBookings(): Flow<List<BookingSummary>> {
        val guestId = currentGuestId() ?: return flowOf(emptyList())
        return cache.observeMine(guestId).map { rows -> rows.map { it.toModel() } }
    }

    override suspend fun refreshMyBookings(): Result<Unit> {
        val guestId = currentGuestId()
        return call { api.getMyBookings() }
            .onSuccess { items -> guestId?.let { cache.replaceMine(it, items.map { dto -> dto.toEntity() }) } }
            .map { }
    }

    override suspend fun getBooking(id: String): Result<BookingSummary> {
        val guestId = currentGuestId()
        return call { api.getBooking(id) }
            .saved()
            .orCached { guestId?.let { cache.getMineById(it, id) }?.toModel() }
    }

    override suspend fun cancelBooking(id: String): Result<BookingSummary> =
        call { api.cancelBooking(id) }.saved()

    override suspend fun getInvoice(bookingId: String): Result<Invoice> =
        Result.failure(InvoiceNotReadyException())

    private suspend fun Result<BookingDto>.saved(): Result<BookingSummary> =
        onSuccess { cache.upsert(listOf(it.toEntity())) }.map { it.toModel() }

    private inline fun <T> Result<T>.orCached(cached: () -> T?): Result<T> {
        if (exceptionOrNull() !is IOException) return this
        return cached()?.let { Result.success(it) } ?: this
    }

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
