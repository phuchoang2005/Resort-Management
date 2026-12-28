package org.mobile.resort.staff

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.ui.StaffServicesUiState
import org.mobile.resort.staff.ui.model.dummyStaffServicesList

class StaffServicesUiStateTest {

    @Test
    fun countsByStatus_calculatedCorrectly() {
        val state = StaffServicesUiState(services = dummyStaffServicesList)

        assertEquals(5, state.services.size)
        assertEquals(2, state.bookedCount)
        assertEquals(2, state.doneCount)
        assertEquals(1, state.cancelledCount)
    }

    @Test
    fun filteredServices_filtersBySelectedStatus() {
        val stateAll = StaffServicesUiState(services = dummyStaffServicesList, selectedFilter = null)
        assertEquals(5, stateAll.filteredServices.size)

        val stateBooked =
            StaffServicesUiState(
                services = dummyStaffServicesList,
                selectedFilter = ServiceBookingStatus.BOOKED,
            )
        assertEquals(2, stateBooked.filteredServices.size)
        assertTrue(stateBooked.filteredServices.all { it.status == ServiceBookingStatus.BOOKED })

        val stateDone =
            StaffServicesUiState(
                services = dummyStaffServicesList,
                selectedFilter = ServiceBookingStatus.DONE,
            )
        assertEquals(2, stateDone.filteredServices.size)
        assertTrue(stateDone.filteredServices.all { it.status == ServiceBookingStatus.DONE })

        val stateCancelled =
            StaffServicesUiState(
                services = dummyStaffServicesList,
                selectedFilter = ServiceBookingStatus.CANCELLED,
            )
        assertEquals(1, stateCancelled.filteredServices.size)
        assertEquals("srv-005", stateCancelled.filteredServices.first().id)
    }

    @Test
    fun completeService_updatesStatusToDone() {
        val initial = StaffServicesUiState(services = dummyStaffServicesList)
        val target = initial.services.first { it.id == "srv-001" }

        val updatedList =
            initial.services.map {
                if (it.id == target.id) it.copy(status = ServiceBookingStatus.DONE) else it
            }
        val updatedState = initial.copy(services = updatedList)

        assertEquals(1, updatedState.bookedCount)
        assertEquals(3, updatedState.doneCount)
        assertEquals(ServiceBookingStatus.DONE, updatedState.services.first { it.id == "srv-001" }.status)
    }
}
