package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun InvoiceRoute(
    viewModel: InvoiceViewModel,
    onCheckOut: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    InvoiceScreen(
        uiState = uiState,
        onSelectPaymentMethod = viewModel::selectPaymentMethod,
        onRecordPayment = viewModel::recordPayment,
        onCheckOut = {
            viewModel.dismissPaymentSuccess()
            onCheckOut()
        },
        onBack = {
            viewModel.dismissPaymentSuccess()
            onBack()
        },
        modifier = modifier,
    )
}
