package org.mobile.resort.booking.data.fake

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.UUID
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.data.InvalidBookingStateException
import org.mobile.resort.booking.data.InvoiceNotReadyException
import org.mobile.resort.booking.data.RoomUnavailableException
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.Invoice
import org.mobile.resort.booking.model.InvoiceItem
import org.mobile.resort.booking.model.InvoiceItemType
import org.mobile.resort.booking.model.RoomType
import org.mobile.resort.core.model.BookingStatus

class FakeBookingRepository(private val latencyMs: Long = 500) : BookingRepository {
    private val standard = RoomType("rt-standard", "Standard", 2)
    private val deluxe = RoomType("rt-deluxe", "Deluxe hướng biển", 2)
    private val family = RoomType("rt-family", "Family Suite", 4)

    private val rooms =
        listOf(
            FakeRoom("r-101", "101", standard, 600_000),
            FakeRoom("r-102", "102", standard, 600_000),
            FakeRoom("r-201", "201", deluxe, 900_000),
            FakeRoom("r-202", "202", deluxe, 900_000),
            FakeRoom("r-301", "301", family, 1_500_000),
        )
    private val takenRoomIds = setOf("r-202")
    private var nextCode = 2
    private val bookings =
        mutableListOf(
            BookingSummary(
                id = "88888888-8888-4888-8888-888888888888",
                code = "BK-0001",
                guestId = GUEST_ID,
                roomId = "55555555-5555-4555-8555-555555555555",
                checkIn = LocalDate.of(2026, 10, 27),
                checkOut = LocalDate.of(2026, 10, 30),
                guests = 2,
                status = BookingStatus.CHECKED_IN,
                nightlyPriceSnapshotVnd = 900_000,
                totalAmountVnd = 2_700_000,
            )
        )
    private val mine = MutableStateFlow<List<BookingSummary>>(emptyList())
    private val serviceItems =
        mapOf(
            "88888888-8888-4888-8888-888888888888" to
                listOf(
                    InvoiceItem("ii-spa", InvoiceItemType.SERVICE, "sb-spa", 500_000, active = true),
                    InvoiceItem("ii-kayak", InvoiceItemType.SERVICE, "sb-kayak", 300_000, active = false),
                )
        )

    override suspend fun searchAvailable(
        checkIn: LocalDate,
        checkOut: LocalDate,
        guests: Int,
    ): Result<List<AvailableRoom>> {
        delay(latencyMs)
        val nights = ChronoUnit.DAYS.between(checkIn, checkOut)
        val available =
            rooms
                .filter { it.type.capacity >= guests }
                .map { AvailableRoom(it.id, it.number, it.type, it.price, it.price * nights, checkIn, checkOut) }
        return Result.success(available)
    }

    override suspend fun createBooking(
        roomId: String,
        checkIn: LocalDate,
        checkOut: LocalDate,
        guests: Int,
    ): Result<BookingSummary> {
        delay(latencyMs)
        val room = rooms.firstOrNull { it.id == roomId }
        if (room == null || roomId in takenRoomIds) return Result.failure(RoomUnavailableException())
        val nights = ChronoUnit.DAYS.between(checkIn, checkOut)
        val booking =
            BookingSummary(
                id = UUID.randomUUID().toString(),
                code = "BK-%04d".format(nextCode++),
                guestId = GUEST_ID,
                roomId = room.id,
                checkIn = checkIn,
                checkOut = checkOut,
                guests = guests,
                status = BookingStatus.CONFIRMED,
                nightlyPriceSnapshotVnd = room.price,
                totalAmountVnd = room.price * nights,
            )
        bookings.add(0, booking)
        mine.value = bookings.toList()
        return Result.success(booking)
    }

    override fun observeMyBookings(): Flow<List<BookingSummary>> = mine

    override suspend fun refreshMyBookings(): Result<Unit> {
        delay(latencyMs)
        mine.value = bookings.toList()
        return Result.success(Unit)
    }

    override suspend fun getBooking(id: String): Result<BookingSummary> {
        delay(latencyMs)
        val booking =
            bookings.firstOrNull { it.id == id }
                ?: return Result.failure(NoSuchElementException("Không tìm thấy đơn đặt phòng"))
        return Result.success(booking)
    }

    override suspend fun cancelBooking(id: String): Result<BookingSummary> {
        delay(latencyMs)
        val index = bookings.indexOfFirst { it.id == id }
        if (index < 0) return Result.failure(NoSuchElementException("Không tìm thấy đơn đặt phòng"))
        if (bookings[index].status != BookingStatus.CONFIRMED) return Result.failure(InvalidBookingStateException())
        val cancelled = bookings[index].copy(status = BookingStatus.CANCELLED)
        bookings[index] = cancelled
        mine.value = bookings.toList()
        return Result.success(cancelled)
    }

    override suspend fun getInvoice(bookingId: String): Result<Invoice> {
        delay(latencyMs)
        val booking =
            bookings.firstOrNull { it.id == bookingId }
                ?: return Result.failure(NoSuchElementException("Không tìm thấy đơn đặt phòng"))
        if (booking.status == BookingStatus.CONFIRMED || booking.status == BookingStatus.CANCELLED) {
            return Result.failure(InvoiceNotReadyException())
        }
        val roomItem =
            InvoiceItem(
                "ii-room-${booking.code}",
                InvoiceItemType.ROOM,
                booking.id,
                booking.totalAmountVnd,
                active = true,
            )
        val items = listOf(roomItem) + serviceItems[booking.id].orEmpty()
        val total = items.filter { it.active }.sumOf { it.amountVnd }
        val paid = if (booking.status == BookingStatus.CHECKED_OUT) total else 0L
        return Result.success(Invoice(booking.id, items, total, paid, total - paid))
    }

    private companion object {
        const val GUEST_ID = "11111111-1111-4111-8111-111111111111"
    }

    private class FakeRoom(val id: String, val number: String, val type: RoomType, val price: Long)
}
