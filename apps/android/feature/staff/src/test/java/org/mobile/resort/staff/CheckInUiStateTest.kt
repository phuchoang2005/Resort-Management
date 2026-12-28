package org.mobile.resort.staff

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.ui.CheckInUiState
import org.mobile.resort.staff.ui.model.dummyStaffBookings
import org.mobile.resort.staff.ui.model.dummyStaffRoom

class CheckInUiStateTest {
    @Test
    fun defaultStateHasNoErrorsAndNotLoading() {
        val state = CheckInUiState()
        assertFalse(state.isLoading)
        assertFalse(state.isSuccess)
        assertEquals(null, state.errorMessage)
    }

    @Test
    fun checkInStateWithDummyRoomIsAvailable() {
        val state =
            CheckInUiState(
                booking = dummyStaffBookings.first(),
                room = dummyStaffRoom,
            )
        assertNotNull(state.booking)
        assertNotNull(state.room)
        assertEquals(RoomStatus.AVAILABLE, state.room?.status)
    }

    @Test
    fun roomStatusIsNotAvailableWhenDirty() {
        val dirtyRoom = dummyStaffRoom.copy(status = RoomStatus.DIRTY)
        val state = CheckInUiState(room = dirtyRoom)
        assertTrue(state.room?.status != RoomStatus.AVAILABLE)
    }
}
