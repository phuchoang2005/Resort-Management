package org.mobile.resort.booking

import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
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

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun SearchRoomsViewModel.searchTwoNights(guests: Int) {
        onCheckInChange(day)
        onCheckOutChange(day.plusDays(2))
        onGuestsChange(guests)
        search()
    }

    @Test
    fun searchShowsLoadingThenRooms() = runTest(dispatcher) {
        viewModel.searchTwoNights(guests = 2)
        assertEquals(Loading, viewModel.state.value.results)
        advanceUntilIdle()
        val results = viewModel.state.value.results as Content
        assertEquals(5, results.data.size)
    }

    @Test
    fun noFittingRoomShowsEmpty() = runTest(dispatcher) {
        viewModel.searchTwoNights(guests = MAX_GUESTS)
        advanceUntilIdle()
        assertEquals(Empty, viewModel.state.value.results)
    }

    @Test
    fun failedSearchShowsError() = runTest(dispatcher) {
        val failing = object : BookingRepository {
            override suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int) =
                Result.failure<List<AvailableRoom>>(IllegalStateException("Mất kết nối"))

            override suspend fun createBooking(roomId: String, checkIn: LocalDate, checkOut: LocalDate, guests: Int) =
                Result.failure<BookingSummary>(IllegalStateException("Mất kết nối"))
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
}
