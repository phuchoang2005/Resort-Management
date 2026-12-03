package org.mobile.resort.requests.ui

import org.mobile.resort.core.network.dto.SupportRequestDto
import org.mobile.resort.requests.data.StayingBooking

data class MyRequestsUiState(
    val isLoading: Boolean = true,
    val booking: StayingBooking? = null,
    val requests: List<SupportRequestDto> = emptyList(),
    val errorMessage: String? = null,
)
