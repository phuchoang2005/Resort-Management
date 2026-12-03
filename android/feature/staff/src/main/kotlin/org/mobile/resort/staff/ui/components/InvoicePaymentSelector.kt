package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun InvoicePaymentSelector(
    selectedMethod: String,
    onSelectMethod: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Phương thức thanh toán:",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedMethod == "CASH",
                onClick = { onSelectMethod("CASH") },
                label = { Text("Tiền mặt (CASH)") },
                modifier = Modifier.weight(1f)
            )

            FilterChip(
                selected = selectedMethod == "TRANSFER",
                onClick = { onSelectMethod("TRANSFER") },
                label = { Text("Chuyển khoản (TRANSFER)") },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
