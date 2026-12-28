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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.ui.CheckOutViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class CheckOutViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun confirmCheckOut_requiresChecklistAndUpdatesBookingAndRoom() =
        runTest(dispatcher) {
            val repo = DefaultStaffRepository()
            val viewModel = CheckOutViewModel("b-003", repo)
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.canConfirmCheckOut)

            viewModel.toggleKeyCard(true)
            viewModel.toggleRoomInspected(true)
            viewModel.toggleMinibar(true)
            assertTrue(viewModel.uiState.value.canConfirmCheckOut)

            viewModel.confirmCheckOut()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isSuccess)
            assertNull(viewModel.uiState.value.errorMessage)
            assertEquals(BookingStatus.CHECKED_OUT, repo.findBooking("b-003")?.status)
            assertEquals(RoomStatus.DIRTY, repo.findRoomByNumber("201")?.status)

            viewModel.dismissSuccess()
            assertFalse(viewModel.uiState.value.isSuccess)
        }

    @Test
    fun unpaidBooking_cannotConfirmCheckOut() =
        runTest(dispatcher) {
            val viewModel = CheckOutViewModel("b-002", DefaultStaffRepository())
            advanceUntilIdle()

            viewModel.toggleKeyCard(true)
            viewModel.toggleRoomInspected(true)
            viewModel.toggleMinibar(true)

            assertFalse(viewModel.uiState.value.canConfirmCheckOut)
        }
}
