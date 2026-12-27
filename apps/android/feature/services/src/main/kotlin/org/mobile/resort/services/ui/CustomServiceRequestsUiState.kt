package org.mobile.resort.services.ui

import org.mobile.resort.services.data.CustomServiceRequestModel
import org.mobile.resort.services.data.defaultCustomServiceTime

data class CustomServiceRequestsUiState(
    val requests: List<CustomServiceRequestModel> = emptyList(),
    val description: String = "",
    val preferredAt: String = defaultCustomServiceTime(),
    val participants: String = "1",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionRequestId: String? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
)
