package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.staff.ui.model.dummyStaffInvoice

@Composable
fun InvoiceRoute(onBack: () -> Unit, onCheckOut: () -> Unit) {
    var state by remember { mutableStateOf(InvoiceUiState(invoice = dummyStaffInvoice)) }
    InvoiceScreen(
        uiState = state,
        onSelectPaymentMethod = { state = state.copy(selectedPaymentMethod = it) },
        onRecordPayment = { state = state.copy(isPaymentSuccess = true) },
        onCheckOut = onCheckOut,
        onBack = onBack,
    )
}
