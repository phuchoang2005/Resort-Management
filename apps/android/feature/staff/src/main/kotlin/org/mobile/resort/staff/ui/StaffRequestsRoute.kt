package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StaffRequestsRoute(
    viewModel: StaffRequestsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StaffRequestsScreen(
        uiState = uiState,
        onFilterSelected = viewModel::selectFilter,
        onRequestAction = viewModel::requestAction,
        onConfirmAction = viewModel::confirmAction,
        onReasonChange = viewModel::updateReason,
        onDismissDialog = viewModel::dismissDialog,
        onRetry = viewModel::refresh,
        onBack = onBack,
        modifier = modifier,
    )
}
