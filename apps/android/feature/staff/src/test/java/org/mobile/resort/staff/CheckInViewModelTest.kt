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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.ui.CheckInViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class CheckInViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun load_populatesBookingAndRoomForConfirmedBooking() =
        runTest(dispatcher) {
            val repo = DefaultStaffRepository()
            val viewModel = CheckInViewModel("b-001", repo)
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertNull(state.errorMessage)
            assertEquals("BK-0001", state.booking?.code)
            assertEquals(RoomStatus.AVAILABLE, state.room?.status)
        }

    @Test
    fun confirmCheckIn_updatesBookingRoomAndSetsSuccess() =
        runTest(dispatcher) {
            val repo = DefaultStaffRepository()
            val viewModel = CheckInViewModel("b-001", repo)
            advanceUntilIdle()

            viewModel.confirmCheckIn()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.isSuccess)
            assertEquals(BookingStatus.CHECKED_IN, state.booking?.status)
            assertEquals(RoomStatus.OCCUPIED, state.room?.status)

            viewModel.dismissSuccess()
            assertFalse(viewModel.uiState.value.isSuccess)
        }

    @Test
    fun load_unknownBookingSetsErrorMessage() =
        runTest(dispatcher) {
            val viewModel = CheckInViewModel("unknown-id", DefaultStaffRepository())
            advanceUntilIdle()

            assertNull(viewModel.uiState.value.booking)
            assertNotNull(viewModel.uiState.value.errorMessage)
        }
}
