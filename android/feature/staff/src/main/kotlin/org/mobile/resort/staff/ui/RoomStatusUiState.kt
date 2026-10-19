package org.mobile.resort.staff.ui

import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.StaffRoomItem

data class RoomStatusUiState(
    val isLoading: Boolean = false,
    val rooms: List<StaffRoomItem> = emptyList(),
    val selectedStatusFilter: RoomStatus? = null,
    val userMessage: String? = null,
    val errorMessage: String? = null
)
