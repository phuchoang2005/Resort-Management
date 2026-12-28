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
import org.junit.Before
import org.junit.Test
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.data.StaffRepository
import org.mobile.resort.staff.ui.RoomActionType
import org.mobile.resort.staff.ui.RoomStatusViewModel
import org.mobile.resort.staff.ui.model.StaffRoomItem

@OptIn(ExperimentalCoroutinesApi::class)
class RoomStatusViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun maintenanceChangesUpdateRoomListAndFilter() =
        runTest(dispatcher) {
            val repository = DefaultStaffRepository()
            val viewModel = RoomStatusViewModel(repository)
            advanceUntilIdle()
            viewModel.selectFilter(RoomStatus.AVAILABLE)
            val room = viewModel.uiState.value.filteredRooms.first { it.id == "r-101" }

            viewModel.requestAction(room, RoomActionType.START_MAINTENANCE)
            viewModel.confirmAction()
            advanceUntilIdle()
            assertEquals(RoomStatus.MAINTENANCE, repository.findRoomByNumber("101")?.status)
            assertEquals(1, viewModel.uiState.value.filteredRooms.size)

            val maintained = repository.findRoomByNumber("101")!!
            viewModel.requestAction(maintained, RoomActionType.FINISH_MAINTENANCE)
            viewModel.confirmAction()
            advanceUntilIdle()
            assertEquals(RoomStatus.AVAILABLE, repository.findRoomByNumber("101")?.status)
            assertEquals(2, viewModel.uiState.value.filteredRooms.size)
            assertNotNull(viewModel.uiState.value.successMessage)
        }

    @Test
    fun occupiedRoomCannotEnterMaintenance() =
        runTest(dispatcher) {
            val viewModel = RoomStatusViewModel(DefaultStaffRepository())
            advanceUntilIdle()
            val occupied = viewModel.uiState.value.rooms.first { it.status == RoomStatus.OCCUPIED }

            viewModel.requestAction(occupied, RoomActionType.START_MAINTENANCE)

            assertNull(viewModel.uiState.value.selectedRoomForAction)
            assertNotNull(viewModel.uiState.value.errorMessage)
        }

    @Test
    fun loadFailureCanRetryWithoutLosingRoomData() =
        runTest(dispatcher) {
            val base = DefaultStaffRepository()
            var fail = true
            val repository =
                object : StaffRepository by base {
                    override suspend fun loadRooms(): Result<List<StaffRoomItem>> =
                        if (fail) {
                            Result.failure(IllegalStateException("Mất kết nối"))
                        } else {
                            base.loadRooms()
                        }
                }
            val viewModel = RoomStatusViewModel(repository)
            advanceUntilIdle()
            assertEquals("Mất kết nối", viewModel.uiState.value.errorMessage)
            assertEquals(6, viewModel.uiState.value.rooms.size)

            fail = false
            viewModel.refresh()
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.isLoading)
            assertNull(viewModel.uiState.value.errorMessage)
        }
}
