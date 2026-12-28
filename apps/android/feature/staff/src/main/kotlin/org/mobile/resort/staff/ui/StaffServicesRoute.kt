package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StaffServicesRoute(
    viewModel: StaffServicesViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StaffServicesScreen(
        uiState = uiState,
        onFilterSelected = viewModel::selectFilter,
        onRequestComplete = viewModel::requestComplete,
        onRequestCancel = viewModel::requestCancel,
        onConfirmComplete = viewModel::confirmComplete,
        onReasonChange = viewModel::updateReason,
        onDismissDialog = viewModel::dismissDialog,
        onRetry = viewModel::refresh,
        onBack = onBack,
        modifier = modifier,
    )
}
