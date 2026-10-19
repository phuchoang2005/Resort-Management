package org.mobile.resort.staff.ui

import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.data.StaffBookingItem

data class StaffBookingsUiState(
    val isLoading: Boolean = false,
    val bookings: List<StaffBookingItem> = emptyList(),
    val selectedFilter: BookingStatus? = null,
    val userMessage: String? = null,
    val errorMessage: String? = null
)
