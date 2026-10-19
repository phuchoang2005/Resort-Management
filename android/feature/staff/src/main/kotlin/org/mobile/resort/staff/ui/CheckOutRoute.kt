package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

@Composable
fun CheckOutRoute(
    viewModel: CheckOutViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    CheckOutScreen(
        uiState = uiState,
        onConfirmCheckOut = { viewModel.confirmCheckOut() },
        onBack = onNavigateBack,
        modifier = modifier
    )
}
