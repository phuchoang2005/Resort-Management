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
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.staff.ui.components.StaffFeedbackBanner
import org.mobile.resort.staff.ui.components.StaffRequestCard
import org.mobile.resort.staff.ui.components.StaffRequestConfirmDialog
import org.mobile.resort.staff.ui.components.StaffRequestsEmptyView
import org.mobile.resort.staff.ui.components.StaffRequestsFilterRow
import org.mobile.resort.staff.ui.components.StaffRequestsSummaryHeader
import org.mobile.resort.staff.ui.components.StaffTopAppBar
import org.mobile.resort.staff.ui.model.StaffRequestItem
import org.mobile.resort.staff.ui.model.dummyStaffRequestsList

@Composable
fun StaffRequestsScreen(
    uiState: StaffRequestsUiState,
    onFilterSelected: (RequestStatus?) -> Unit,
    onRequestAction: (StaffRequestItem, StaffRequestActionType) -> Unit,
    onConfirmAction: () -> Unit,
    onReasonChange: (String) -> Unit = {},
    onDismissDialog: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            StaffTopAppBar("Yêu cầu của khách", onBack, "${uiState.requests.size} yêu cầu")
        },
        modifier = modifier,
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (uiState.isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (uiState.errorMessage != null || uiState.successMessage != null) {
                        item {
                            StaffFeedbackBanner(uiState.errorMessage, uiState.successMessage, onRetry)
                        }
                    }
                    item {
                        StaffRequestsSummaryHeader(
                            newCount = uiState.newCount,
                            inProgressCount = uiState.inProgressCount,
                            doneCount = uiState.doneCount,
                            cancelledCount = uiState.cancelledCount + uiState.declinedCount,
                        )
                    }

                    item {
                        StaffRequestsFilterRow(
                            selectedFilter = uiState.selectedFilter,
                            onFilterSelected = onFilterSelected,
                            totalCount = uiState.requests.size,
                            newCount = uiState.newCount,
                            inProgressCount = uiState.inProgressCount,
                            doneCount = uiState.doneCount,
                            cancelledCount = uiState.cancelledCount,
                            declinedCount = uiState.declinedCount,
                        )
                    }

                    if (uiState.filteredRequests.isEmpty()) {
                        item {
                            StaffRequestsEmptyView()
                        }
                    } else {
                        items(
                            items = uiState.filteredRequests,
                            key = { it.id },
                        ) { requestItem ->
                            StaffRequestCard(
                                request = requestItem,
                                canComplete =
                                    if (uiState.staffId != null && requestItem.assignedStaffId != null)
                                        requestItem.assignedStaffId == uiState.staffId
                                    else requestItem.assignedStaff == uiState.staffName,
                                onClaimClick = {
                                    onRequestAction(requestItem, StaffRequestActionType.CLAIM)
                                },
                                onCompleteClick = {
                                    onRequestAction(requestItem, StaffRequestActionType.COMPLETE)
                                },
                                onDeclineClick = { onRequestAction(requestItem, StaffRequestActionType.DECLINE) },
                            )
                        }
                    }
                }
            }

            if (uiState.selectedRequestForAction != null && uiState.actionType != null) {
                StaffRequestConfirmDialog(
                    request = uiState.selectedRequestForAction,
                    actionType = uiState.actionType,
                    isSubmitting = uiState.isSubmitting,
                    reason = uiState.reason,
                    onReasonChange = onReasonChange,
                    onConfirm = onConfirmAction,
                    onDismiss = onDismissDialog,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StaffRequestsScreenPreview() {
    var state by remember {
        mutableStateOf(
            StaffRequestsUiState(
                requests = dummyStaffRequestsList,
                staffName = "Nguyễn Văn B (Kỹ thuật)",
            )
        )
    }

    MaterialTheme {
        StaffRequestsScreen(
            onBack = {},
            uiState = state,
            onFilterSelected = { filter ->
                state = state.copy(selectedFilter = filter)
            },
            onRequestAction = { item, actionType ->
                state =
                    state.copy(
                        selectedRequestForAction = item,
                        actionType = actionType,
                    )
            },
            onConfirmAction = {
                val target = state.selectedRequestForAction
                val action = state.actionType
                if (target != null && action != null) {
                    val updated =
                        state.requests.map { item ->
                            if (item.id == target.id) {
                                when (action) {
                                    StaffRequestActionType.CLAIM ->
                                        item.copy(
                                            status = RequestStatus.IN_PROGRESS,
                                            assignedStaff = "Bạn (Nhân viên)",
                                        )
                                    StaffRequestActionType.COMPLETE -> item.copy(status = RequestStatus.DONE)
                                    StaffRequestActionType.DECLINE -> item.copy(status = RequestStatus.DECLINED)
                                }
                            } else item
                        }
                    state =
                        state.copy(
                            requests = updated,
                            selectedRequestForAction = null,
                            actionType = null,
                            successMessage = "Cập nhật yêu cầu thành công",
                        )
                }
            },
            onDismissDialog = {
                state =
                    state.copy(
                        selectedRequestForAction = null,
                        actionType = null,
                    )
            },
            onRetry = {},
        )
    }
}
