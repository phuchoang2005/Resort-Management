package org.mobile.resort.booking

import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.booking.data.AvailableRoomDto
import org.mobile.resort.booking.data.BookingApi
import org.mobile.resort.booking.data.BookingDto
import org.mobile.resort.booking.data.CreateBookingDto
import org.mobile.resort.booking.data.DefaultBookingRepository
import org.mobile.resort.booking.data.InvalidBookingStateException
import org.mobile.resort.booking.data.RoomUnavailableException
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.network.ApiException

class DefaultBookingRepositoryTest {
    private val booking = BookingDto(
        "b-1", "BK-1", "g-1", "r-1", "2026-12-20", "2026-12-22", 2, "CONFIRMED", 900_000, 1_800_000,
    )

    private class FakeApi(var failure: Exception? = null, private val booking: BookingDto) : BookingApi {
        val keys = mutableListOf<String>()

        private fun <T> answer(value: T): T = failure?.let { throw it } ?: value

        override suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int) =
            answer(emptyList<AvailableRoomDto>())

        override suspend fun createBooking(request: CreateBookingDto, idempotencyKey: String): BookingDto {
            keys += idempotencyKey
            return answer(booking)
        }

        override suspend fun getMyBookings() = answer(listOf(booking))

        override suspend fun getBooking(id: String) = answer(booking)

        override suspend fun cancelBooking(id: String) = answer(booking.copy(status = "CANCELLED"))
    }

    private val checkIn = LocalDate.of(2026, 12, 20)
    private val checkOut = LocalDate.of(2026, 12, 22)

    @Test
    fun createBookingSendsNewKeyAndMapsResult() = runTest {
        val api = FakeApi(booking = booking)
        val result = DefaultBookingRepository(api) { "key-1" }.createBooking("r-1", checkIn, checkOut, 2)

        assertEquals("BK-1", result.getOrThrow().code)
        assertEquals(listOf("key-1"), api.keys)
    }

    @Test
    fun retryAfterNetworkErrorReusesSameKey() = runTest {
        val api = FakeApi(IOException("timeout"), booking)
        var next = 0
        val repository = DefaultBookingRepository(api) { "key-${++next}" }

        repository.createBooking("r-1", checkIn, checkOut, 2)
        api.failure = null
        val result = repository.createBooking("r-1", checkIn, checkOut, 2)

        assertEquals("BK-1", result.getOrThrow().code)
        assertEquals(listOf("key-1", "key-1"), api.keys)
    }

    @Test
    fun newBookingAfterSuccessGetsNewKey() = runTest {
        val api = FakeApi(booking = booking)
        var next = 0
        val repository = DefaultBookingRepository(api) { "key-${++next}" }

        repository.createBooking("r-1", checkIn, checkOut, 2)
        repository.createBooking("r-1", checkIn, checkOut, 2)

        assertEquals(listOf("key-1", "key-2"), api.keys)
    }

    @Test
    fun roomUnavailableConflictBecomesRoomUnavailableException() = runTest {
        val api = FakeApi(ApiException("ROOM_UNAVAILABLE", "Phòng không còn trống"), booking)
        val result = DefaultBookingRepository(api).createBooking("r-1", checkIn, checkOut, 2)

        assertTrue(result.exceptionOrNull() is RoomUnavailableException)
    }

    @Test
    fun cancelInInvalidStateBecomesInvalidBookingStateException() = runTest {
        val api = FakeApi(ApiException("INVALID_STATE", "Không thể hủy"), booking)
        val result = DefaultBookingRepository(api).cancelBooking("b-1")

        assertTrue(result.exceptionOrNull() is InvalidBookingStateException)
    }

    @Test
    fun cancelReturnsUpdatedStatus() = runTest {
        val result = DefaultBookingRepository(FakeApi(booking = booking)).cancelBooking("b-1")

        assertEquals(BookingStatus.CANCELLED, result.getOrThrow().status)
    }

    @Test
    fun otherServerErrorKeepsServerMessage() = runTest {
        val api = FakeApi(ApiException("NOT_FOUND", "Không tìm thấy booking"), booking)
        val result = DefaultBookingRepository(api).getBooking("b-1")

        assertEquals("Không tìm thấy booking", result.exceptionOrNull()?.message)
    }

    @Test
    fun networkErrorShowsConnectionMessage() = runTest {
        val result = DefaultBookingRepository(FakeApi(IOException("timeout"), booking)).getMyBookings()

        assertEquals("Không kết nối được máy chủ", result.exceptionOrNull()?.message)
    }
}
