package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.ui.components.StaffFeedbackBanner
import org.mobile.resort.staff.ui.components.StaffServiceCard
import org.mobile.resort.staff.ui.components.StaffServiceConfirmDialog
import org.mobile.resort.staff.ui.components.StaffServicesEmptyView
import org.mobile.resort.staff.ui.components.StaffServicesFilterRow
import org.mobile.resort.staff.ui.components.StaffServicesSummaryHeader
import org.mobile.resort.staff.ui.components.StaffTopAppBar
import org.mobile.resort.staff.ui.model.StaffServiceItem
import org.mobile.resort.staff.ui.model.dummyStaffServicesList

@Composable
fun StaffServicesScreen(
    uiState: StaffServicesUiState,
    onFilterSelected: (ServiceBookingStatus?) -> Unit,
    onRequestComplete: (StaffServiceItem) -> Unit,
    onRequestCancel: (StaffServiceItem) -> Unit = {},
    onConfirmComplete: () -> Unit,
    onReasonChange: (String) -> Unit = {},
    onDismissDialog: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            StaffTopAppBar("Lượt dịch vụ", onBack, "${uiState.services.size} lượt đặt")
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.errorMessage != null || uiState.successMessage != null) {
                        item {
                            StaffFeedbackBanner(uiState.errorMessage, uiState.successMessage, onRetry)
                        }
                    }
                    item {
                        StaffServicesSummaryHeader(
                            booked = uiState.bookedCount,
                            done = uiState.doneCount,
                            cancelled = uiState.cancelledCount
                        )
                    }

                    item {
                        StaffServicesFilterRow(
                            selectedFilter = uiState.selectedFilter,
                            onFilterSelected = onFilterSelected,
                            totalCount = uiState.services.size,
                            bookedCount = uiState.bookedCount,
                            doneCount = uiState.doneCount,
                            cancelledCount = uiState.cancelledCount
                        )
                    }

                    if (uiState.filteredServices.isEmpty()) {
                        item {
                            StaffServicesEmptyView()
                        }
                    } else {
                        items(
                            items = uiState.filteredServices,
                            key = { it.id }
                        ) { serviceItem ->
                            StaffServiceCard(
                                service = serviceItem,
                                onCompleteClick = { onRequestComplete(serviceItem) },
                                onCancelClick = { onRequestCancel(serviceItem) }
                            )
                        }
                    }
                }
            }

            uiState.selectedServiceForAction?.let { serviceItem ->
                StaffServiceConfirmDialog(
                    service = serviceItem,
                    isSubmitting = uiState.isSubmitting,
                    actionType = uiState.actionType,
                    reason = uiState.reason,
                    onReasonChange = onReasonChange,
                    onConfirm = onConfirmComplete,
                    onDismiss = onDismissDialog
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StaffServicesScreenPreview() {
    var state by remember {
        mutableStateOf(
            StaffServicesUiState(
                services = dummyStaffServicesList
            )
        )
    }

    MaterialTheme {
        StaffServicesScreen(
            onBack = {},
            uiState = state,
            onFilterSelected = { filter ->
                state = state.copy(selectedFilter = filter)
            },
            onRequestComplete = { service ->
                state = state.copy(selectedServiceForAction = service)
            },
            onConfirmComplete = {
                val target = state.selectedServiceForAction
                if (target != null) {
                    val updated = state.services.map {
                        if (it.id == target.id) it.copy(status = ServiceBookingStatus.DONE) else it
                    }
                    state = state.copy(
                        services = updated,
                        selectedServiceForAction = null,
                        successMessage = "Dịch vụ đã hoàn tất"
                    )
                }
            },
            onDismissDialog = {
                state = state.copy(selectedServiceForAction = null)
            },
            onRetry = {}
        )
    }
}
