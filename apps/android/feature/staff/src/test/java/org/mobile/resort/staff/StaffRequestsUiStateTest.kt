package org.mobile.resort.staff

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.staff.ui.StaffRequestsUiState
import org.mobile.resort.staff.ui.model.dummyStaffRequestsList

class StaffRequestsUiStateTest {

    @Test
    fun countsByStatus_calculatedCorrectly() {
        val state = StaffRequestsUiState(requests = dummyStaffRequestsList)

        assertEquals(5, state.requests.size)
        assertEquals(2, state.newCount)
        assertEquals(1, state.inProgressCount)
        assertEquals(1, state.doneCount)
        assertEquals(1, state.cancelledCount)
    }

    @Test
    fun filteredRequests_filtersBySelectedStatus() {
        val stateAll = StaffRequestsUiState(requests = dummyStaffRequestsList, selectedFilter = null)
        assertEquals(5, stateAll.filteredRequests.size)

        val stateNew =
            StaffRequestsUiState(
                requests = dummyStaffRequestsList,
                selectedFilter = RequestStatus.NEW,
            )
        assertEquals(2, stateNew.filteredRequests.size)
        assertTrue(stateNew.filteredRequests.all { it.status == RequestStatus.NEW })

        val stateInProgress =
            StaffRequestsUiState(
                requests = dummyStaffRequestsList,
                selectedFilter = RequestStatus.IN_PROGRESS,
            )
        assertEquals(1, stateInProgress.filteredRequests.size)
        assertEquals("req-003", stateInProgress.filteredRequests.first().id)

        val stateDone =
            StaffRequestsUiState(
                requests = dummyStaffRequestsList,
                selectedFilter = RequestStatus.DONE,
            )
        assertEquals(1, stateDone.filteredRequests.size)
        assertEquals("req-004", stateDone.filteredRequests.first().id)

        val stateCancelled =
            StaffRequestsUiState(
                requests = dummyStaffRequestsList,
                selectedFilter = RequestStatus.CANCELLED,
            )
        assertEquals(1, stateCancelled.filteredRequests.size)
        assertEquals("req-005", stateCancelled.filteredRequests.first().id)
    }

    @Test
    fun claimRequest_transitionsFromNewToInProgress() {
        val initial = StaffRequestsUiState(requests = dummyStaffRequestsList)
        val target = initial.requests.first { it.id == "req-001" }

        val updatedList =
            initial.requests.map {
                if (it.id == target.id) it.copy(status = RequestStatus.IN_PROGRESS, assignedStaff = "Staff Demo")
                else it
            }
        val updatedState = initial.copy(requests = updatedList)

        assertEquals(1, updatedState.newCount)
        assertEquals(2, updatedState.inProgressCount)
        assertEquals(RequestStatus.IN_PROGRESS, updatedState.requests.first { it.id == "req-001" }.status)
    }

    @Test
    fun completeRequest_transitionsFromInProgressToDone() {
        val initial = StaffRequestsUiState(requests = dummyStaffRequestsList)
        val target = initial.requests.first { it.id == "req-003" }

        val updatedList =
            initial.requests.map {
                if (it.id == target.id) it.copy(status = RequestStatus.DONE) else it
            }
        val updatedState = initial.copy(requests = updatedList)

        assertEquals(0, updatedState.inProgressCount)
        assertEquals(2, updatedState.doneCount)
        assertEquals(RequestStatus.DONE, updatedState.requests.first { it.id == "req-003" }.status)
    }
}
