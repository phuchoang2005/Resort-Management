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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.booking.ui.InvoiceViewModel
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading

@OptIn(ExperimentalCoroutinesApi::class)
class InvoiceViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeBookingRepository()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun opensWithLoadingThenInvoice() =
        runTest(dispatcher) {
            val viewModel = InvoiceViewModel("88888888-8888-4888-8888-888888888888", repository)
            assertEquals(Loading, viewModel.state.value.invoice)
            advanceUntilIdle()
            assertEquals(3_200_000L, (viewModel.state.value.invoice as Content).data.balanceVnd)
        }

    @Test
    fun bookingNotCheckedInShowsEmpty() =
        runTest(dispatcher) {
            val checkIn = LocalDate.of(2026, 11, 10)
            val id = repository.createBooking("r-101", checkIn, checkIn.plusDays(2), 1).getOrThrow().id
            val viewModel = InvoiceViewModel(id, repository)
            advanceUntilIdle()
            assertEquals(Empty, viewModel.state.value.invoice)
        }

    @Test
    fun unknownBookingShowsError() =
        runTest(dispatcher) {
            val viewModel = InvoiceViewModel("missing", repository)
            advanceUntilIdle()
            assertTrue(viewModel.state.value.invoice is Error)
        }
}
