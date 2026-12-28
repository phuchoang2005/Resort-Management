package org.mobile.resort.booking

import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.Invoice
import org.mobile.resort.booking.ui.MAX_GUESTS
import org.mobile.resort.booking.ui.MIN_GUESTS
import org.mobile.resort.booking.ui.SearchRoomsViewModel
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading

@OptIn(ExperimentalCoroutinesApi::class)
class SearchRoomsViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val viewModel = SearchRoomsViewModel(FakeBookingRepository())
    private val day = LocalDate.of(2026, 11, 2)

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    private fun SearchRoomsViewModel.searchTwoNights(guests: Int) {
        onCheckInChange(day)
        onCheckOutChange(day.plusDays(2))
        onGuestsChange(guests)
        search()
    }

    private fun SearchRoomsViewModel.selectRoom(number: String) {
        val rooms = (state.value.results as Content).data
        onRoomSelected(rooms.first { it.number == number })
    }

    @Test
    fun searchShowsLoadingThenRooms() =
        runTest(dispatcher) {
            viewModel.searchTwoNights(guests = 2)
            assertEquals(Loading, viewModel.state.value.results)
            advanceUntilIdle()
            val results = viewModel.state.value.results as Content
            assertEquals(5, results.data.size)
        }

    @Test
    fun noFittingRoomShowsEmpty() =
        runTest(dispatcher) {
            viewModel.searchTwoNights(guests = MAX_GUESTS)
            advanceUntilIdle()
            assertEquals(Empty, viewModel.state.value.results)
        }

    @Test
    fun failedSearchShowsError() =
        runTest(dispatcher) {
            val failing =
                object : BookingRepository {
                    override suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int) =
                        Result.failure<List<AvailableRoom>>(IllegalStateException("Mất kết nối"))

                    override suspend fun createBooking(
                        roomId: String,
                        checkIn: LocalDate,
                        checkOut: LocalDate,
                        guests: Int,
                    ) = Result.failure<BookingSummary>(IllegalStateException("Mất kết nối"))

                    override fun observeMyBookings() = emptyFlow<List<BookingSummary>>()

                    override suspend fun refreshMyBookings() = Result.success(Unit)

                    override suspend fun getBooking(id: String) =
                        Result.failure<BookingSummary>(IllegalStateException("Mất kết nối"))

                    override suspend fun cancelBooking(id: String) =
                        Result.failure<BookingSummary>(IllegalStateException("Mất kết nối"))

                    override suspend fun getInvoice(bookingId: String) =
                        Result.failure<Invoice>(IllegalStateException("Mất kết nối"))
                }
            val viewModel = SearchRoomsViewModel(failing)
            viewModel.searchTwoNights(guests = 2)
            advanceUntilIdle()
            assertEquals("Mất kết nối", (viewModel.state.value.results as Error).message)
        }

    @Test
    fun searchWithoutDatesAsksForBoth() {
        viewModel.search()
        val state = viewModel.state.value
        assertEquals("Chọn ngày đến", state.checkInError)
        assertEquals("Chọn ngày đi", state.checkOutError)
        assertNull(state.results)
    }

    @Test
    fun checkOutMustBeAfterCheckIn() {
        viewModel.onCheckInChange(day)
        viewModel.onCheckOutChange(day)
        viewModel.search()
        val state = viewModel.state.value
        assertNull(state.checkInError)
        assertEquals("Ngày đi phải sau ngày đến", state.checkOutError)
        assertNull(state.results)
    }

    @Test
    fun changingDateClearsError() {
        viewModel.onCheckInChange(day)
        viewModel.search()
        viewModel.onCheckOutChange(day.plusDays(2))
        assertNull(viewModel.state.value.checkOutError)
    }

    @Test
    fun guestsStayWithinLimits() {
        viewModel.onGuestsChange(0)
        assertEquals(MIN_GUESTS, viewModel.state.value.guests)
        viewModel.onGuestsChange(99)
        assertEquals(MAX_GUESTS, viewModel.state.value.guests)
    }

    @Test
    fun bookingSelectedRoomReturnsConfirmedBooking() =
        runTest(dispatcher) {
            viewModel.searchTwoNights(guests = 2)
            advanceUntilIdle()
            viewModel.selectRoom("201")
            viewModel.book()
            assertTrue(viewModel.state.value.isSubmitting)
            advanceUntilIdle()
            val state = viewModel.state.value
            assertFalse(state.isSubmitting)
            assertNull(state.selectedRoom)
            assertEquals("BK-0002", state.createdBooking?.code)
            assertEquals(1_800_000L, state.createdBooking?.totalAmountVnd)
        }

    @Test
    fun takenRoomShowsErrorAndLeavesResults() =
        runTest(dispatcher) {
            viewModel.searchTwoNights(guests = 2)
            advanceUntilIdle()
            viewModel.selectRoom("202")
            viewModel.book()
            advanceUntilIdle()
            val state = viewModel.state.value
            assertEquals("Phòng vừa có người đặt, vui lòng chọn phòng khác", state.bookingError)
            assertNull(state.createdBooking)
            assertFalse((state.results as Content).data.any { it.number == "202" })
        }

    @Test
    fun secondTapWhileBookingIsIgnored() =
        runTest(dispatcher) {
            viewModel.searchTwoNights(guests = 2)
            advanceUntilIdle()
            viewModel.selectRoom("201")
            viewModel.book()
            viewModel.book()
            advanceUntilIdle()
            assertEquals("BK-0002", viewModel.state.value.createdBooking?.code)
        }
}
