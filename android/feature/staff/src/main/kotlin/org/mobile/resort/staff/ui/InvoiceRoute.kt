package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

@Composable
fun InvoiceRoute(
    viewModel: InvoiceViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    InvoiceScreen(
        uiState = uiState,
        onSelectPaymentMethod = { viewModel.selectPaymentMethod(it) },
        onRecordPayment = { viewModel.recordPayment() },
        onCheckOut = { viewModel.checkOut() },
        onBack = onNavigateBack,
        modifier = modifier
    )
}
