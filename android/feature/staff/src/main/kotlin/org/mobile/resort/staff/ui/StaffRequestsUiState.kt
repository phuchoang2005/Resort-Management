package org.mobile.resort.staff.ui

import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.staff.data.StaffRequestItem

data class StaffRequestsUiState(
    val isLoading: Boolean = false,
    val requests: List<StaffRequestItem> = emptyList(),
    val selectedFilter: RequestStatus? = null,
    val userMessage: String? = null,
    val errorMessage: String? = null
)
