package org.mobile.resort.requests.ui

import org.mobile.resort.core.network.dto.SupportRequestDto

data class RequestDetailUiState(
    val isLoading: Boolean = true,
    val request: SupportRequestDto? = null,
    val isCancelling: Boolean = false,
    val errorMessage: String? = null,
)
