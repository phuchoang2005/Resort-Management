package org.mobile.resort.booking

import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.booking.data.InvalidBookingStateException
import org.mobile.resort.booking.data.InvoiceNotReadyException
import org.mobile.resort.booking.data.RoomUnavailableException
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.booking.model.InvoiceItemType
import org.mobile.resort.core.model.BookingStatus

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

    @Test
    fun bookingKeepsPriceSnapshotAndStartsConfirmed() = runTest {
        val booking = repository.createBooking("r-201", checkIn, checkOut, 2).getOrThrow()
        assertEquals(BookingStatus.CONFIRMED, booking.status)
        assertEquals("BK-0002", booking.code)
        assertEquals(900_000L, booking.nightlyPriceSnapshotVnd)
        assertEquals(1_800_000L, booking.totalAmountVnd)
    }

    @Test
    fun takenRoomFailsAsUnavailable() = runTest {
        val result = repository.createBooking("r-202", checkIn, checkOut, 2)
        assertTrue(result.exceptionOrNull() is RoomUnavailableException)
    }

    @Test
    fun myBookingsStartWithSharedSample() = runTest {
        repository.refreshMyBookings().getOrThrow()
        val bookings = repository.observeMyBookings().first()
        assertEquals(listOf("BK-0001"), bookings.map { it.code })
        assertEquals(BookingStatus.CHECKED_IN, bookings.single().status)
    }

    @Test
    fun newBookingShowsFirstInMyBookings() = runTest {
        repository.createBooking("r-101", checkIn, checkOut, 1).getOrThrow()
        val bookings = repository.observeMyBookings().first()
        assertEquals(listOf("BK-0002", "BK-0001"), bookings.map { it.code })
    }

    @Test
    fun bookingIsFoundById() = runTest {
        val booking = repository.getBooking("88888888-8888-4888-8888-888888888888").getOrThrow()
        assertEquals("BK-0001", booking.code)
    }

    @Test
    fun unknownBookingFails() = runTest {
        assertTrue(repository.getBooking("missing").isFailure)
    }

    @Test
    fun confirmedBookingCanBeCancelled() = runTest {
        val created = repository.createBooking("r-101", checkIn, checkOut, 1).getOrThrow()
        val cancelled = repository.cancelBooking(created.id).getOrThrow()
        assertEquals(BookingStatus.CANCELLED, cancelled.status)
        assertEquals(BookingStatus.CANCELLED, repository.getBooking(created.id).getOrThrow().status)
    }

    @Test
    fun checkedInBookingCannotBeCancelled() = runTest {
        val result = repository.cancelBooking("88888888-8888-4888-8888-888888888888")
        assertTrue(result.exceptionOrNull() is InvalidBookingStateException)
    }

    @Test
    fun invoiceTotalSkipsCancelledServices() = runTest {
        val invoice = repository.getInvoice("88888888-8888-4888-8888-888888888888").getOrThrow()
        assertEquals(InvoiceItemType.ROOM, invoice.items.first().type)
        assertEquals(3, invoice.items.size)
        assertEquals(3_200_000L, invoice.totalVnd)
        assertEquals(0L, invoice.paidVnd)
        assertEquals(3_200_000L, invoice.balanceVnd)
    }

    @Test
    fun confirmedBookingHasNoInvoiceYet() = runTest {
        val created = repository.createBooking("r-101", checkIn, checkOut, 1).getOrThrow()
        val result = repository.getInvoice(created.id)
        assertTrue(result.exceptionOrNull() is InvoiceNotReadyException)
    }
}
