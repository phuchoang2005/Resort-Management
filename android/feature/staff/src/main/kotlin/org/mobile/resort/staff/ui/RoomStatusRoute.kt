package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

@Composable
fun RoomStatusRoute(
    viewModel: RoomStatusViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    RoomStatusScreen(
        uiState = uiState,
        onFilterSelected = { viewModel.setFilter(it) },
        onToggleMaintenance = { id, currentStatus ->
            viewModel.toggleMaintenance(id, currentStatus)
        },
        onRefresh = { viewModel.loadRooms() },
        modifier = modifier
    )
}
