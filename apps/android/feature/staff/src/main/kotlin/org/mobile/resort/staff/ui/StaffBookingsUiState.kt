package org.mobile.resort.staff.ui

import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.ui.model.StaffBookingItem

data class StaffBookingsUiState(
    val bookings: List<StaffBookingItem> = emptyList(),
    val selectedFilter: BookingStatus? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
) {
    val filteredBookings: List<StaffBookingItem>
        get() = if (selectedFilter == null) bookings else bookings.filter { it.status == selectedFilter }
}
