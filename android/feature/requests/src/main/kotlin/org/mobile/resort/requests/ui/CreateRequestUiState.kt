package org.mobile.resort.requests.ui

import org.mobile.resort.core.model.RequestType
import org.mobile.resort.requests.data.StayingBooking

data class CreateRequestUiState(
    val isLoading: Boolean = true,
    val bookings: List<StayingBooking> = emptyList(),
    val selectedBookingId: String? = null,
    val type: RequestType = RequestType.HOUSEKEEPING,
    val description: String = "",
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val createdRequestId: String? = null,
)
