package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

@Composable
fun CheckInRoute(
    viewModel: CheckInViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToInvoice: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    CheckInScreen(
        uiState = uiState,
        onConfirmCheckIn = { viewModel.confirmCheckIn() },
        onBack = onNavigateBack,
        onNavigateToInvoice = {
            uiState.booking?.id?.let { onNavigateToInvoice(it) }
        },
        modifier = modifier
    )
}
