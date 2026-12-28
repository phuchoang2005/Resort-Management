package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CheckInRoute(
    viewModel: CheckInViewModel,
    onBack: () -> Unit,
    onNavigateToInvoice: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CheckInScreen(
        uiState = uiState,
        onConfirmCheckIn = viewModel::confirmCheckIn,
        onBack = {
            viewModel.dismissSuccess()
            onBack()
        },
        onNavigateToInvoice = {
            viewModel.dismissSuccess()
            onNavigateToInvoice()
        },
        modifier = modifier,
    )
}
