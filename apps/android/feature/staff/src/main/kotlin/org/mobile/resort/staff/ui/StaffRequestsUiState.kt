package org.mobile.resort.staff.ui

import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.staff.ui.model.StaffRequestItem

enum class StaffRequestActionType {
    CLAIM,
    COMPLETE,
    DECLINE,
}

data class StaffRequestsUiState(
    val requests: List<StaffRequestItem> = emptyList(),
    val staffName: String = "",
    val staffId: String? = null,
    val selectedFilter: RequestStatus? = null,
    val selectedRequestForAction: StaffRequestItem? = null,
    val actionType: StaffRequestActionType? = null,
    val reason: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
) {
    val filteredRequests: List<StaffRequestItem>
        get() = if (selectedFilter == null) requests else requests.filter { it.status == selectedFilter }

    val newCount: Int
        get() = requests.count { it.status == RequestStatus.NEW }

    val inProgressCount: Int
        get() = requests.count { it.status == RequestStatus.IN_PROGRESS }

    val doneCount: Int
        get() = requests.count { it.status == RequestStatus.DONE }

    val cancelledCount: Int
        get() = requests.count { it.status == RequestStatus.CANCELLED }

    val declinedCount: Int
        get() = requests.count { it.status == RequestStatus.DECLINED }
}
