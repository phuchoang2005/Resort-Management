package org.mobile.resort.staff.ui

import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.ui.model.StaffServiceItem

enum class StaffServiceActionType {
    COMPLETE,
    CANCEL,
}

data class StaffServicesUiState(
    val services: List<StaffServiceItem> = emptyList(),
    val selectedFilter: ServiceBookingStatus? = null,
    val selectedServiceForAction: StaffServiceItem? = null,
    val actionType: StaffServiceActionType = StaffServiceActionType.COMPLETE,
    val reason: String = "",
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
) {
    val filteredServices: List<StaffServiceItem>
        get() = if (selectedFilter == null) services else services.filter { it.status == selectedFilter }

    val bookedCount: Int
        get() = services.count { it.status == ServiceBookingStatus.BOOKED }

    val doneCount: Int
        get() = services.count { it.status == ServiceBookingStatus.DONE }

    val cancelledCount: Int
        get() = services.count { it.status == ServiceBookingStatus.CANCELLED }
}
