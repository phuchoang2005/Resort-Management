package org.mobile.resort.staff

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.ui.RoomStatusUiState
import org.mobile.resort.staff.ui.model.dummyStaffRoomsList

class RoomStatusUiStateTest {

    @Test
    fun countsByStatus_calculatedCorrectly() {
        val state = RoomStatusUiState(rooms = dummyStaffRoomsList)

        assertEquals(6, state.rooms.size)
        assertEquals(2, state.availableCount)
        assertEquals(1, state.occupiedCount)
        assertEquals(2, state.dirtyCount)
        assertEquals(1, state.maintenanceCount)
    }

    @Test
    fun filteredRooms_filtersBySelectedStatus() {
        val stateAll = RoomStatusUiState(rooms = dummyStaffRoomsList, selectedFilter = null)
        assertEquals(6, stateAll.filteredRooms.size)

        val stateDirty = RoomStatusUiState(rooms = dummyStaffRoomsList, selectedFilter = RoomStatus.DIRTY)
        assertEquals(2, stateDirty.filteredRooms.size)
        assertTrue(stateDirty.filteredRooms.all { it.status == RoomStatus.DIRTY })

        val stateMaintenance = RoomStatusUiState(rooms = dummyStaffRoomsList, selectedFilter = RoomStatus.MAINTENANCE)
        assertEquals(1, stateMaintenance.filteredRooms.size)
        assertEquals("202", stateMaintenance.filteredRooms.first().number)
    }
}
