package org.mobile.resort.staff.ui

import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.ui.model.StaffRoomItem

enum class RoomActionType {
    START_MAINTENANCE,
    FINISH_MAINTENANCE,
}

data class RoomStatusUiState(
    val rooms: List<StaffRoomItem> = emptyList(),
    val selectedFilter: RoomStatus? = null,
    val selectedRoomForAction: StaffRoomItem? = null,
    val actionType: RoomActionType? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
) {
    val filteredRooms: List<StaffRoomItem>
        get() = if (selectedFilter == null) rooms else rooms.filter { it.status == selectedFilter }

    val availableCount: Int
        get() = rooms.count { it.status == RoomStatus.AVAILABLE }

    val occupiedCount: Int
        get() = rooms.count { it.status == RoomStatus.OCCUPIED }

    val dirtyCount: Int
        get() = rooms.count { it.status == RoomStatus.DIRTY }

    val maintenanceCount: Int
        get() = rooms.count { it.status == RoomStatus.MAINTENANCE }
}
