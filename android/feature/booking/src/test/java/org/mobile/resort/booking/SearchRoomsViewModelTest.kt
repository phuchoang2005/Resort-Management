package org.mobile.resort.booking

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.booking.ui.MAX_GUESTS
import org.mobile.resort.booking.ui.MIN_GUESTS
import org.mobile.resort.booking.ui.SearchRoomsViewModel

class SearchRoomsViewModelTest {
    private val viewModel = SearchRoomsViewModel(FakeBookingRepository())
    private val day = LocalDate.of(2026, 11, 2)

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
