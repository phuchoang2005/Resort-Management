package org.mobile.resort.staff.ui

import org.mobile.resort.staff.data.StaffBookingItem
import org.mobile.resort.staff.data.StaffRoomItem

data class CheckInUiState(
    val isLoading: Boolean = false,
    val booking: StaffBookingItem? = null,
    val room: StaffRoomItem? = null,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)
