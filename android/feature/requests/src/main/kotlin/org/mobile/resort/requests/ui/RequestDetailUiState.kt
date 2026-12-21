package org.mobile.resort.requests.ui

import org.mobile.resort.core.network.dto.SupportRequestDto

data class RequestDetailUiState(
    val isLoading: Boolean = true,
    val request: SupportRequestDto? = null,
    val isCancelling: Boolean = false,
    val canCancel: Boolean = false,
    val fromCache: Boolean = false,
    val notFound: Boolean = false,
    val placeNames: Map<String, String> = emptyMap(),
    val errorMessage: String? = null,
)
