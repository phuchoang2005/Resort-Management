package org.mobile.resort.booking

import java.io.IOException
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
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
import org.mobile.resort.booking.data.InvoiceDto
import org.mobile.resort.booking.data.InvoiceItemDto
import org.mobile.resort.booking.data.InvoiceNotReadyException
import org.mobile.resort.booking.data.RoomUnavailableException
import org.mobile.resort.booking.data.toEntity
import org.mobile.resort.core.database.booking.BookingDao
import org.mobile.resort.core.database.booking.CachedBookingEntity
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.network.ApiException

class DefaultBookingRepositoryTest {
    private val booking =
        BookingDto(
            "b-1",
            "BK-1",
            "g-1",
            "r-1",
            "2026-12-20",
            "2026-12-22",
            2,
            "CONFIRMED",
            900_000,
            1_800_000,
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

        override suspend fun getInvoice(bookingId: String) =
            answer(
                InvoiceDto(
                    bookingId,
                    listOf(InvoiceItemDto("i-1", "ROOM", bookingId, 1_800_000, true)),
                    1_800_000,
                    0,
                    1_800_000,
                )
            )
    }

    private class FakeBookingDao : BookingDao {
        private val table = MutableStateFlow(mapOf<String, CachedBookingEntity>())
        val rows
            get() = table.value

        override fun observeMine(guestId: String) = table.map { all -> all.values.filter { it.guestId == guestId } }

        override suspend fun getMineById(guestId: String, id: String) = rows[id]?.takeIf { it.guestId == guestId }

        override suspend fun upsert(bookings: List<CachedBookingEntity>) = table.update {
            it + bookings.associateBy { row -> row.id }
        }

        override suspend fun deleteMine(guestId: String) = table.update { all ->
            all.filterValues { it.guestId != guestId }
        }

        override suspend fun clear() = table.update { emptyMap() }
    }

    private val dao = FakeBookingDao()

    private fun repository(api: BookingApi, guestId: String? = "g-1", key: () -> String = { "key-1" }) =
        DefaultBookingRepository(api, dao, { guestId }, key)

    private val checkIn = LocalDate.of(2026, 12, 20)
    private val checkOut = LocalDate.of(2026, 12, 22)

    @Test
    fun createBookingSendsNewKeyAndMapsResult() = runTest {
        val api = FakeApi(booking = booking)
        val result = repository(api).createBooking("r-1", checkIn, checkOut, 2)

        assertEquals("BK-1", result.getOrThrow().code)
        assertEquals(listOf("key-1"), api.keys)
    }

    @Test
    fun retryAfterNetworkErrorReusesSameKey() = runTest {
        val api = FakeApi(IOException("timeout"), booking)
        var next = 0
        val repository = repository(api) { "key-${++next}" }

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
        val repository = repository(api) { "key-${++next}" }

        repository.createBooking("r-1", checkIn, checkOut, 2)
        repository.createBooking("r-1", checkIn, checkOut, 2)

        assertEquals(listOf("key-1", "key-2"), api.keys)
    }

    @Test
    fun roomUnavailableConflictBecomesRoomUnavailableException() = runTest {
        val api = FakeApi(ApiException("ROOM_UNAVAILABLE", "Phòng không còn trống"), booking)
        val result = repository(api).createBooking("r-1", checkIn, checkOut, 2)

        assertTrue(result.exceptionOrNull() is RoomUnavailableException)
    }

    @Test
    fun cancelInInvalidStateBecomesInvalidBookingStateException() = runTest {
        val api = FakeApi(ApiException("INVALID_STATE", "Không thể hủy"), booking)
        val result = repository(api).cancelBooking("b-1")

        assertTrue(result.exceptionOrNull() is InvalidBookingStateException)
    }

    @Test
    fun cancelReturnsUpdatedStatus() = runTest {
        val result = repository(FakeApi(booking = booking)).cancelBooking("b-1")

        assertEquals(BookingStatus.CANCELLED, result.getOrThrow().status)
    }

    @Test
    fun otherServerErrorKeepsServerMessage() = runTest {
        val api = FakeApi(ApiException("NOT_FOUND", "Không tìm thấy booking"), booking)
        val result = repository(api).getBooking("b-1")

        assertEquals("Không tìm thấy booking", result.exceptionOrNull()?.message)
    }

    @Test
    fun networkErrorShowsConnectionMessage() = runTest {
        val result = repository(FakeApi(IOException("timeout"), booking)).refreshMyBookings()

        assertEquals("Không kết nối được máy chủ", result.exceptionOrNull()?.message)
    }

    @Test
    fun myBookingsAreSavedForCurrentGuest() = runTest {
        repository(FakeApi(booking = booking)).refreshMyBookings()

        assertEquals(listOf("b-1"), dao.rows.keys.toList())
    }

    @Test
    fun offlineDoesNotShowAnotherGuestsBookings() = runTest {
        dao.upsert(listOf(booking.toEntity()))

        val bookings = repository(FakeApi(IOException("timeout"), booking), guestId = "g-2").observeMyBookings().first()

        assertTrue(bookings.isEmpty())
    }

    @Test
    fun offlineBookingDetailComesFromCache() = runTest {
        dao.upsert(listOf(booking.toEntity()))

        val result = repository(FakeApi(IOException("timeout"), booking)).getBooking("b-1")

        assertEquals("BK-1", result.getOrThrow().code)
    }

    @Test
    fun serverErrorIsNotHiddenByCache() = runTest {
        dao.upsert(listOf(booking.toEntity()))

        val result = repository(FakeApi(ApiException("NOT_FOUND", "Không tìm thấy booking"), booking)).getBooking("b-1")

        assertEquals("Không tìm thấy booking", result.exceptionOrNull()?.message)
    }

    @Test
    fun refreshDropsBookingsNoLongerOnServer() = runTest {
        dao.upsert(listOf(booking.copy(id = "b-old").toEntity()))

        repository(FakeApi(booking = booking)).refreshMyBookings()

        assertEquals(listOf("b-1"), dao.rows.keys.toList())
    }

    @Test
    fun cancelUpdatesCachedStatus() = runTest {
        repository(FakeApi(booking = booking)).cancelBooking("b-1")

        assertEquals("CANCELLED", dao.rows.getValue("b-1").status)
    }

    @Test
    fun refreshFillsObservedBookings() = runTest {
        val repository = repository(FakeApi(booking = booking))

        repository.refreshMyBookings()

        assertEquals(listOf("BK-1"), repository.observeMyBookings().first().map { it.code })
    }

    @Test
    fun observedBookingsComeFromCacheWhenOffline() = runTest {
        dao.upsert(listOf(booking.toEntity()))
        val repository = repository(FakeApi(IOException("timeout"), booking))

        val refresh = repository.refreshMyBookings()

        assertEquals("Không kết nối được máy chủ", refresh.exceptionOrNull()?.message)
        assertEquals(listOf("BK-1"), repository.observeMyBookings().first().map { it.code })
    }

    @Test
    fun noSignedInGuestObservesNothing() = runTest {
        dao.upsert(listOf(booking.toEntity()))

        assertTrue(repository(FakeApi(booking = booking), guestId = null).observeMyBookings().first().isEmpty())
    }

    @Test
    fun invoiceComesFromServer() = runTest {
        val invoice = repository(FakeApi(booking = booking)).getInvoice("b-1").getOrThrow()

        assertEquals("b-1", invoice.bookingId)
        assertEquals(1_800_000L, invoice.balanceVnd)
    }

    @Test
    fun missingInvoiceMeansNotCheckedInYet() = runTest {
        val api = FakeApi(ApiException("NOT_FOUND", "Chưa có hóa đơn cho booking"), booking)

        assertTrue(repository(api).getInvoice("b-1").exceptionOrNull() is InvoiceNotReadyException)
    }

    @Test
    fun invoiceForbiddenIsNotHidden() = runTest {
        val api = FakeApi(ApiException("FORBIDDEN", "Không có quyền"), booking)

        assertEquals("FORBIDDEN", (repository(api).getInvoice("b-1").exceptionOrNull() as ApiException).code)
    }
}
