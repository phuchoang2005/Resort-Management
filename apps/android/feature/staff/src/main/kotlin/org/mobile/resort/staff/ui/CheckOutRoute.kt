package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CheckOutRoute(
    viewModel: CheckOutViewModel,
    onNavigateToInvoice: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CheckOutScreen(
        uiState = uiState,
        onToggleKeyCard = viewModel::toggleKeyCard,
        onToggleRoomInspected = viewModel::toggleRoomInspected,
        onToggleMinibar = viewModel::toggleMinibar,
        onConfirmCheckOut = viewModel::confirmCheckOut,
        onNavigateToInvoice = onNavigateToInvoice,
        onDismissSuccess = {
            viewModel.dismissSuccess()
            onBack()
        },
        onBack = {
            viewModel.dismissSuccess()
            onBack()
        },
        modifier = modifier,
    )
}
