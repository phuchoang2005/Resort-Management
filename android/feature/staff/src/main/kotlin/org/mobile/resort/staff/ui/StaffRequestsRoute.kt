package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.staff.ui.model.dummyStaffRequestsList

@Composable
fun StaffRequestsRoute() {
    var state by remember { mutableStateOf(StaffRequestsUiState(requests = dummyStaffRequestsList)) }
    StaffRequestsScreen(
        uiState = state,
        onFilterSelected = { state = state.copy(selectedFilter = it) },
        onRequestAction = { request, action ->
            state = state.copy(selectedRequestForAction = request, actionType = action)
        },
        onConfirmAction = { state = state.completeRequestAction() },
        onDismissDialog = { state = state.copy(selectedRequestForAction = null, actionType = null) },
    )
}

private fun StaffRequestsUiState.completeRequestAction(): StaffRequestsUiState {
    val request = selectedRequestForAction ?: return this
    val action = actionType ?: return this
    val updated = requests.map {
        if (it.id != request.id) it else when (action) {
            StaffRequestActionType.CLAIM -> it.copy(status = RequestStatus.IN_PROGRESS, assignedStaff = "Bạn (Nhân viên)")
            StaffRequestActionType.COMPLETE -> it.copy(status = RequestStatus.DONE)
        }
    }
    return copy(
        requests = updated,
        selectedRequestForAction = null,
        actionType = null,
        successMessage = "Cập nhật yêu cầu thành công",
    )
}
