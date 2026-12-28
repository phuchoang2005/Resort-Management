package org.mobile.resort.booking.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mobile.resort.booking.model.Invoice
import org.mobile.resort.booking.model.InvoiceItem
import org.mobile.resort.booking.model.InvoiceItemType
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.EmptyView
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.ErrorView
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.LoadingView
import org.mobile.resort.core.util.formatVnd

@Composable
fun InvoiceScreen(state: InvoiceUiState, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (val invoice = state.invoice) {
                Loading -> LoadingView()
                Empty -> EmptyView("Hóa đơn sẽ có sau khi nhận phòng")
                is Error -> ErrorView(invoice, onRetry = onRetry)
                is Content -> InvoiceContent(invoice.data)
            }
        }
    }
}

@Composable
private fun InvoiceContent(invoice: Invoice) {
    Card(Modifier.verticalScroll(rememberScrollState())) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            invoice.items.forEach { InvoiceItemRow(it) }
            HorizontalDivider()
            AmountRow("Tổng cộng", invoice.totalVnd)
            AmountRow("Đã thanh toán", invoice.paidVnd)
            AmountRow("Còn lại", invoice.balanceVnd, MaterialTheme.typography.titleMedium)
            if (invoice.balanceVnd > 0) {
                Text(
                    "Thanh toán tại quầy lễ tân khi trả phòng",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun InvoiceItemRow(item: InvoiceItem) {
    val label =
        when (item.type) {
            InvoiceItemType.ROOM -> "Tiền phòng"
            InvoiceItemType.SERVICE -> if (item.active) "Dịch vụ" else "Dịch vụ (đã hủy)"
        }
    val color = if (item.active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
    Row {
        Text(label, Modifier.weight(1f), color = color)
        Text(
            formatVnd(item.amountVnd),
            color = color,
            textDecoration = if (item.active) null else TextDecoration.LineThrough,
        )
    }
}

@Composable
private fun AmountRow(label: String, amountVnd: Long, style: TextStyle = MaterialTheme.typography.bodyLarge) {
    Row {
        Text(label, Modifier.weight(1f), style = style)
        Text(formatVnd(amountVnd), style = style)
    }
}

private val previewInvoice =
    Invoice(
        bookingId = "88888888-8888-4888-8888-888888888888",
        items =
            listOf(
                InvoiceItem(
                    "ii-room-BK-0001",
                    InvoiceItemType.ROOM,
                    "88888888-8888-4888-8888-888888888888",
                    2_700_000,
                    true,
                ),
                InvoiceItem("ii-spa", InvoiceItemType.SERVICE, "sb-spa", 500_000, true),
                InvoiceItem("ii-kayak", InvoiceItemType.SERVICE, "sb-kayak", 300_000, false),
            ),
        totalVnd = 3_200_000,
        paidVnd = 0,
        balanceVnd = 3_200_000,
    )

@Preview(showBackground = true)
@Composable
private fun InvoiceContentPreview() {
    MaterialTheme {
        Surface { InvoiceScreen(InvoiceUiState(Content(previewInvoice)), onRetry = {}) }
    }
}

@Preview(showBackground = true)
@Composable
private fun InvoicePaidPreview() {
    val paid = previewInvoice.copy(paidVnd = 3_200_000, balanceVnd = 0)
    MaterialTheme {
        Surface { InvoiceScreen(InvoiceUiState(Content(paid)), onRetry = {}) }
    }
}

@Preview(showBackground = true)
@Composable
private fun InvoiceEmptyPreview() {
    MaterialTheme {
        Surface { InvoiceScreen(InvoiceUiState(Empty), onRetry = {}) }
    }
}
