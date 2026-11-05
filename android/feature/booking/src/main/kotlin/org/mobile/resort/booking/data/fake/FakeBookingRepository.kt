package org.mobile.resort.booking.data.fake

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.RoomType

class FakeBookingRepository(private val latencyMs: Long = 500) : BookingRepository {
    private val standard = RoomType("rt-standard", "Standard", 2)
    private val deluxe = RoomType("rt-deluxe", "Deluxe hướng biển", 2)
    private val family = RoomType("rt-family", "Family Suite", 4)

    private val rooms = listOf(
        FakeRoom("r-101", "101", standard, 600_000),
        FakeRoom("r-102", "102", standard, 600_000),
        FakeRoom("r-201", "201", deluxe, 900_000),
        FakeRoom("r-202", "202", deluxe, 900_000),
        FakeRoom("r-301", "301", family, 1_500_000),
    )

    override suspend fun searchAvailable(
        checkIn: LocalDate,
        checkOut: LocalDate,
        guests: Int,
    ): Result<List<AvailableRoom>> {
        delay(latencyMs)
        val nights = ChronoUnit.DAYS.between(checkIn, checkOut)
        val available = rooms
            .filter { it.type.capacity >= guests }
            .map { AvailableRoom(it.id, it.number, it.type, it.price, it.price * nights, checkIn, checkOut) }
        return Result.success(available)
    }

    private class FakeRoom(val id: String, val number: String, val type: RoomType, val price: Long)
}
