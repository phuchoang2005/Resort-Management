package org.mobile.resort.services.ui

import org.mobile.resort.services.data.ServiceBookingDemoModel

data class ServiceBookingDetailUiState(
    val bookings: List<ServiceBookingDemoModel> = emptyList(),
    val isGuestCheckedIn: Boolean = false,
    val isLoading: Boolean = false,
    val cancellingBookingId: String? = null,
    val message: String? = null,
    val error: String? = null,
)
