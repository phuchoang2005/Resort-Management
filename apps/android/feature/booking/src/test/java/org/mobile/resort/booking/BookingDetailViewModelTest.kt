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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.booking.ui.BookingDetailViewModel
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading

@OptIn(ExperimentalCoroutinesApi::class)
class BookingDetailViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeBookingRepository()
    private val checkedInId = "88888888-8888-4888-8888-888888888888"

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun opensWithLoadingThenBooking() =
        runTest(dispatcher) {
            val viewModel = BookingDetailViewModel(checkedInId, repository)
            assertEquals(Loading, viewModel.state.value.booking)
            advanceUntilIdle()
            assertEquals("BK-0001", (viewModel.state.value.booking as Content).data.code)
        }

    @Test
    fun unknownBookingShowsError() =
        runTest(dispatcher) {
            val viewModel = BookingDetailViewModel("missing", repository)
            advanceUntilIdle()
            assertTrue(viewModel.state.value.booking is Error)
        }

    @Test
    fun confirmedBookingIsCancelledAfterConfirm() =
        runTest(dispatcher) {
            val id = createConfirmedBooking()
            val viewModel = BookingDetailViewModel(id, repository)
            advanceUntilIdle()

            viewModel.onCancelClick()
            assertTrue(viewModel.state.value.showCancelConfirm)
            viewModel.cancel()
            assertTrue(viewModel.state.value.isCancelling)
            advanceUntilIdle()

            val state = viewModel.state.value
            assertEquals(BookingStatus.CANCELLED, (state.booking as Content).data.status)
            assertFalse(state.showCancelConfirm)
            assertFalse(state.isCancelling)
        }

    @Test
    fun checkedInBookingDoesNotOpenCancelConfirm() =
        runTest(dispatcher) {
            val viewModel = BookingDetailViewModel(checkedInId, repository)
            advanceUntilIdle()
            viewModel.onCancelClick()
            assertFalse(viewModel.state.value.showCancelConfirm)
        }

    @Test
    fun cancelRejectedByServerShowsError() =
        runTest(dispatcher) {
            val viewModel = BookingDetailViewModel(checkedInId, repository)
            advanceUntilIdle()
            viewModel.cancel()
            advanceUntilIdle()
            assertEquals("Đơn này không còn hủy được", viewModel.state.value.cancelError)
            assertEquals(BookingStatus.CHECKED_IN, (viewModel.state.value.booking as Content).data.status)
        }

    private suspend fun createConfirmedBooking(): String {
        val checkIn = LocalDate.of(2026, 11, 10)
        return repository.createBooking("r-101", checkIn, checkIn.plusDays(2), 1).getOrThrow().id
    }
}
