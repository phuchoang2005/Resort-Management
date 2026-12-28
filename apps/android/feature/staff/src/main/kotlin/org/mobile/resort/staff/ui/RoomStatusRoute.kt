package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun RoomStatusRoute(
    viewModel: RoomStatusViewModel,
    onOpenCleaningRequests: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    RoomStatusScreen(
        uiState = uiState,
        onFilterSelected = viewModel::selectFilter,
        onRequestAction = viewModel::requestAction,
        onOpenCleaningRequests = onOpenCleaningRequests,
        onConfirmAction = viewModel::confirmAction,
        onDismissDialog = viewModel::dismissDialog,
        onRetry = viewModel::refresh,
        onBack = onBack,
        modifier = modifier,
    )
}
