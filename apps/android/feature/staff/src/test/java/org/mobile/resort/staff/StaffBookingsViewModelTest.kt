package org.mobile.resort.staff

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
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.ui.StaffBookingsViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class StaffBookingsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun init_collectsBookingsAndSupportsStatusFiltering() =
        runTest(dispatcher) {
            val repo = DefaultStaffRepository()
            val viewModel = StaffBookingsViewModel(repo)

            advanceUntilIdle()
            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertEquals(4, state.bookings.size)
            assertEquals(4, state.filteredBookings.size)

            viewModel.selectFilter(BookingStatus.CONFIRMED)
            assertEquals(1, viewModel.uiState.value.filteredBookings.size)
            assertEquals("b-001", viewModel.uiState.value.filteredBookings.first().id)

            viewModel.selectFilter(BookingStatus.CHECKED_IN)
            assertEquals(2, viewModel.uiState.value.filteredBookings.size)
        }

    @Test
    fun checkInInRepository_updatesBookingsFlowAutomatically() =
        runTest(dispatcher) {
            val repo = DefaultStaffRepository()
            val viewModel = StaffBookingsViewModel(repo)
            advanceUntilIdle()

            assertTrue(repo.checkIn("b-001").isSuccess)
            advanceUntilIdle()

            assertEquals(
                BookingStatus.CHECKED_IN,
                viewModel.uiState.value.bookings.first { it.id == "b-001" }.status,
            )
        }
}
