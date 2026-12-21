package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mobile.resort.staff.ui.components.InvoiceActionButton
import org.mobile.resort.staff.ui.components.InvoiceLineItemRow
import org.mobile.resort.staff.ui.components.InvoicePaymentSelector
import org.mobile.resort.staff.ui.components.InvoiceSummaryCard
import org.mobile.resort.staff.ui.components.InvoiceTopAppBar
import org.mobile.resort.staff.ui.components.RecordPaymentDialog
import org.mobile.resort.staff.ui.model.dummyStaffInvoice

@Composable
fun InvoiceScreen(
    uiState: InvoiceUiState,
    onSelectPaymentMethod: (String) -> Unit,
    onRecordPayment: () -> Unit,
    onCheckOut: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = { InvoiceTopAppBar(onBack = onBack) },
        modifier = modifier
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    uiState.invoice?.let { InvoiceSummaryCard(invoice = it) }
                }

                item {
                    Text(
                        text = "Chi tiết các khoản phí:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                items(uiState.invoice?.items.orEmpty()) { lineItem ->
                    InvoiceLineItemRow(item = lineItem)
                }

                if (uiState.errorMessage != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.errorMessage,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                val balance = uiState.invoice?.balanceVnd ?: 0L
                if (balance > 0L) {
                    item {
                        InvoicePaymentSelector(
                            selectedMethod = uiState.selectedPaymentMethod,
                            onSelectMethod = onSelectPaymentMethod
                        )
                    }
                }

                if (uiState.invoice != null) {
                    item {
                        InvoiceActionButton(
                            balanceVnd = balance,
                            onRecordPayment = onRecordPayment,
                            onCheckOut = onCheckOut
                        )
                    }
                }
            }
        }

        if (uiState.isPaymentSuccess) {
            RecordPaymentDialog(
                onDismiss = onBack,
                onCheckOut = onCheckOut
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InvoiceScreenPreview() {
    MaterialTheme {
        InvoiceScreen(
            uiState = InvoiceUiState(invoice = dummyStaffInvoice),
            onSelectPaymentMethod = {},
            onRecordPayment = {},
            onCheckOut = {},
            onBack = {}
        )
    }
}
