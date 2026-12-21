package org.mobile.resort.staff.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.util.Locale

@Composable
fun InvoiceActionButton(
    balanceVnd: Long,
    onRecordPayment: () -> Unit,
    onCheckOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
    if (balanceVnd > 0L) {
        Button(
            onClick = onRecordPayment,
            modifier = modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(text = "Ghi nhận thu (${formatter.format(balanceVnd)} ₫)")
        }
    } else {
        Button(
            onClick = onCheckOut,
            modifier = modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text(text = "Tiến hành trả phòng (Check-out)")
        }
    }
}
