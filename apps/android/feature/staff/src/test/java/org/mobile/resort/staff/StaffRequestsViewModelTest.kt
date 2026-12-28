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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.ui.StaffRequestActionType
import org.mobile.resort.staff.ui.StaffRequestsViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class StaffRequestsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun claimThenCompleteCleaningRequest_releasesDirtyRoom() =
        runTest(dispatcher) {
            val repository = DefaultStaffRepository()
            val viewModel = StaffRequestsViewModel(repository, "Trung")
            advanceUntilIdle()
            viewModel.selectFilter(RequestStatus.NEW)
            val request = viewModel.uiState.value.filteredRequests.first { it.id == "req-001" }

            viewModel.requestAction(request, StaffRequestActionType.CLAIM)
            viewModel.confirmAction()
            advanceUntilIdle()
            val claimed = viewModel.uiState.value.requests.first { it.id == request.id }
            assertEquals(RequestStatus.IN_PROGRESS, claimed.status)
            assertEquals("Trung", claimed.assignedStaff)
            assertEquals(RoomStatus.DIRTY, repository.findRoomByNumber("301")?.status)

            viewModel.requestAction(claimed, StaffRequestActionType.COMPLETE)
            viewModel.confirmAction()
            advanceUntilIdle()
            assertEquals(RequestStatus.DONE, viewModel.uiState.value.requests.first { it.id == request.id }.status)
            assertEquals(RoomStatus.AVAILABLE, repository.findRoomByNumber("301")?.status)
            assertNotNull(viewModel.uiState.value.successMessage)
        }

    @Test
    fun otherStaffCannotCompleteAssignedRequest() =
        runTest(dispatcher) {
            val viewModel = StaffRequestsViewModel(DefaultStaffRepository(), "Trung")
            advanceUntilIdle()
            val assignedToOther = viewModel.uiState.value.requests.first { it.id == "req-003" }

            viewModel.requestAction(assignedToOther, StaffRequestActionType.COMPLETE)

            assertNull(viewModel.uiState.value.selectedRequestForAction)
            assertNotNull(viewModel.uiState.value.errorMessage)
        }
}
