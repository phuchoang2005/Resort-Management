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
import org.junit.Before
import org.junit.Test
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.Invoice
import org.mobile.resort.booking.ui.MyBookingsViewModel
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading

@OptIn(ExperimentalCoroutinesApi::class)
class MyBookingsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun opensWithLoadingThenBookings() = runTest(dispatcher) {
        val viewModel = MyBookingsViewModel(FakeBookingRepository())
        assertEquals(Loading, viewModel.state.value.bookings)
        advanceUntilIdle()
        val bookings = viewModel.state.value.bookings as Content
        assertEquals(listOf("BK-0001"), bookings.data.map { it.code })
    }

    @Test
    fun noBookingsShowsEmpty() = runTest(dispatcher) {
        val viewModel = MyBookingsViewModel(StubRepository(Result.success(emptyList())))
        advanceUntilIdle()
        assertEquals(Empty, viewModel.state.value.bookings)
    }

    @Test
    fun failureShowsErrorAndRetryReloads() = runTest(dispatcher) {
        val repository = StubRepository(Result.failure(IllegalStateException("Mất kết nối")))
        val viewModel = MyBookingsViewModel(repository)
        advanceUntilIdle()
        assertEquals("Mất kết nối", (viewModel.state.value.bookings as Error).message)

        repository.result = Result.success(emptyList())
        viewModel.load()
        advanceUntilIdle()
        assertEquals(Empty, viewModel.state.value.bookings)
    }

    private class StubRepository(var result: Result<List<BookingSummary>>) : BookingRepository {
        override suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int) =
            Result.success(emptyList<AvailableRoom>())

        override suspend fun createBooking(roomId: String, checkIn: LocalDate, checkOut: LocalDate, guests: Int) =
            Result.failure<BookingSummary>(UnsupportedOperationException())

        override suspend fun getMyBookings() = result

        override fun observeMyBookings() = emptyFlow<List<BookingSummary>>()

        override suspend fun refreshMyBookings() = Result.success(Unit)

        override suspend fun getBooking(id: String) = Result.failure<BookingSummary>(UnsupportedOperationException())

        override suspend fun cancelBooking(id: String) = Result.failure<BookingSummary>(UnsupportedOperationException())

        override suspend fun getInvoice(bookingId: String) = Result.failure<Invoice>(UnsupportedOperationException())
    }
}
