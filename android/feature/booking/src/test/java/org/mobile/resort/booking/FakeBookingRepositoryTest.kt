package org.mobile.resort.booking

import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.booking.data.fake.FakeBookingRepository

class FakeBookingRepositoryTest {
    private val repository = FakeBookingRepository()
    private val checkIn = LocalDate.of(2026, 11, 2)
    private val checkOut = LocalDate.of(2026, 11, 4)

    @Test
    fun totalIsNightlyPriceTimesNights() = runTest {
        val rooms = repository.searchAvailable(checkIn, checkOut, 2).getOrThrow()
        assertEquals(5, rooms.size)
        rooms.forEach { assertEquals(it.nightlyPriceVnd * 2, it.totalVnd) }
    }

    @Test
    fun roomsTooSmallForGuestsAreExcluded() = runTest {
        val rooms = repository.searchAvailable(checkIn, checkOut, 3).getOrThrow()
        assertEquals(listOf("301"), rooms.map { it.number })
        assertEquals(3_000_000L, rooms.single().totalVnd)
    }

    @Test
    fun noRoomFitsTooManyGuests() = runTest {
        val rooms = repository.searchAvailable(checkIn, checkOut, 10).getOrThrow()
        assertTrue(rooms.isEmpty())
    }
}
