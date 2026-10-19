package org.mobile.resort.staff.ui

import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.data.StaffServiceBookingItem

data class StaffServicesUiState(
    val isLoading: Boolean = false,
    val services: List<StaffServiceBookingItem> = emptyList(),
    val selectedFilter: ServiceBookingStatus? = null,
    val userMessage: String? = null,
    val errorMessage: String? = null
)
