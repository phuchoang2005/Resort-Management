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
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.ui.components.RoomActionDialog
import org.mobile.resort.staff.ui.components.RoomStatusCard
import org.mobile.resort.staff.ui.components.RoomStatusEmptyView
import org.mobile.resort.staff.ui.components.RoomStatusFilterRow
import org.mobile.resort.staff.ui.components.RoomStatusSummaryHeader
import org.mobile.resort.staff.ui.components.StaffFeedbackBanner
import org.mobile.resort.staff.ui.components.StaffTopAppBar
import org.mobile.resort.staff.ui.model.StaffRoomItem
import org.mobile.resort.staff.ui.model.dummyStaffRoomsList

@Composable
fun RoomStatusScreen(
    uiState: RoomStatusUiState,
    onFilterSelected: (RoomStatus?) -> Unit,
    onRequestAction: (StaffRoomItem, RoomActionType) -> Unit,
    onOpenCleaningRequests: (String) -> Unit,
    onConfirmAction: () -> Unit,
    onDismissDialog: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        topBar = {
            StaffTopAppBar("Trạng thái phòng", onBack, "${uiState.rooms.size} phòng")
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
                        RoomStatusSummaryHeader(
                            available = uiState.availableCount,
                            occupied = uiState.occupiedCount,
                            dirty = uiState.dirtyCount,
                            maintenance = uiState.maintenanceCount,
                        )
                    }

                    item {
                        RoomStatusFilterRow(
                            selectedFilter = uiState.selectedFilter,
                            onFilterSelected = onFilterSelected,
                            totalCount = uiState.rooms.size,
                            availableCount = uiState.availableCount,
                            occupiedCount = uiState.occupiedCount,
                            dirtyCount = uiState.dirtyCount,
                            maintenanceCount = uiState.maintenanceCount,
                        )
                    }

                    if (uiState.filteredRooms.isEmpty()) {
                        item { RoomStatusEmptyView() }
                    } else {
                        items(
                            items = uiState.filteredRooms,
                            key = { it.id },
                        ) { room ->
                            RoomStatusCard(
                                room = room,
                                onRequestAction = onRequestAction,
                                onOpenCleaningRequests = onOpenCleaningRequests,
                            )
                        }
                    }
                }
            }

            if (uiState.selectedRoomForAction != null && uiState.actionType != null) {
                RoomActionDialog(
                    room = uiState.selectedRoomForAction,
                    actionType = uiState.actionType,
                    isSubmitting = uiState.isSubmitting,
                    onConfirm = onConfirmAction,
                    onDismiss = onDismissDialog,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RoomStatusScreenPreview() {
    var state by remember {
        mutableStateOf(RoomStatusUiState(rooms = dummyStaffRoomsList))
    }

    MaterialTheme {
        RoomStatusScreen(
            onBack = {},
            uiState = state,
            onFilterSelected = { filter ->
                state = state.copy(selectedFilter = filter)
            },
            onRequestAction = { room, action ->
                state =
                    state.copy(
                        selectedRoomForAction = room,
                        actionType = action,
                    )
            },
            onOpenCleaningRequests = { roomNumber ->
                state = state.copy(successMessage = "Mở việc dọn phòng $roomNumber trong Công việc")
            },
            onConfirmAction = {
                val room = state.selectedRoomForAction
                val action = state.actionType
                if (room != null && action != null) {
                    val newStatus =
                        when (action) {
                            RoomActionType.START_MAINTENANCE -> RoomStatus.MAINTENANCE
                            RoomActionType.FINISH_MAINTENANCE -> RoomStatus.AVAILABLE
                        }
                    val updatedList =
                        state.rooms.map {
                            if (it.id == room.id) it.copy(status = newStatus) else it
                        }
                    state =
                        state.copy(
                            rooms = updatedList,
                            selectedRoomForAction = null,
                            actionType = null,
                        )
                }
            },
            onDismissDialog = {
                state =
                    state.copy(
                        selectedRoomForAction = null,
                        actionType = null,
                    )
            },
            onRetry = {},
        )
    }
}
