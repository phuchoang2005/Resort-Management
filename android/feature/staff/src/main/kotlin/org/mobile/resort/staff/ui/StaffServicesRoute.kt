package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.ui.model.dummyStaffServicesList

@Composable
fun StaffServicesRoute() {
    var state by remember { mutableStateOf(StaffServicesUiState(services = dummyStaffServicesList)) }
    StaffServicesScreen(
        uiState = state,
        onFilterSelected = { state = state.copy(selectedFilter = it) },
        onRequestComplete = { state = state.copy(selectedServiceForAction = it) },
        onConfirmComplete = { state = state.completeSelectedService() },
        onDismissDialog = { state = state.copy(selectedServiceForAction = null) },
    )
}

private fun StaffServicesUiState.completeSelectedService(): StaffServicesUiState {
    val service = selectedServiceForAction ?: return this
    return copy(
        services = services.map {
            if (it.id == service.id) it.copy(status = ServiceBookingStatus.DONE) else it
        },
        selectedServiceForAction = null,
        successMessage = "Dịch vụ đã hoàn tất",
    )
}
