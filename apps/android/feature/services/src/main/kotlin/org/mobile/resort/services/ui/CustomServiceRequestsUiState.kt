package org.mobile.resort.services.ui

import java.time.LocalDate
import java.time.LocalTime
import org.mobile.resort.services.data.CustomServiceRequestModel
import org.mobile.resort.services.data.defaultCustomServiceDate

data class CustomServiceRequestsUiState(
    val requests: List<CustomServiceRequestModel> = emptyList(),
    val description: String = "",
    val preferredDate: LocalDate = defaultCustomServiceDate(),
    val preferredTime: LocalTime = LocalTime.of(10, 0),
    val participants: String = "1",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val actionRequestId: String? = null,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
)
