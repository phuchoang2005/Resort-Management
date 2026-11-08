package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.ui.model.StaffRoomItem
import org.mobile.resort.staff.ui.model.dummyStaffRoomsList

@Composable
fun RoomStatusRoute() {
    var state by remember { mutableStateOf(RoomStatusUiState(rooms = dummyStaffRoomsList)) }
    RoomStatusScreen(
        uiState = state,
        onFilterSelected = { state = state.copy(selectedFilter = it) },
        onRequestAction = { room, action ->
            state = state.copy(selectedRoomForAction = room, actionType = action)
        },
        onConfirmAction = { state = state.completeRoomAction() },
        onDismissDialog = { state = state.copy(selectedRoomForAction = null, actionType = null) },
    )
}

private fun RoomStatusUiState.completeRoomAction(): RoomStatusUiState {
    val room = selectedRoomForAction ?: return this
    val action = actionType ?: return this
    val status = when (action) {
        RoomActionType.MARK_CLEAN, RoomActionType.FINISH_MAINTENANCE -> RoomStatus.AVAILABLE
        RoomActionType.START_MAINTENANCE -> RoomStatus.MAINTENANCE
    }
    return copy(
        rooms = rooms.map { if (it.id == room.id) it.copy(status = status) else it },
        selectedRoomForAction = null,
        actionType = null,
        successMessage = "Cập nhật trạng thái phòng thành công",
    )
}
