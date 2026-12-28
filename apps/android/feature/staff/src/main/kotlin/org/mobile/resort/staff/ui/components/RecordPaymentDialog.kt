package org.mobile.resort.staff.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun RecordPaymentDialog(
    onDismiss: () -> Unit,
    onCheckOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Text(
                text = "✓",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        title = {
            Text(text = "Thanh toán thành công!")
        },
        text = {
            Text(
                text =
                    "Đã ghi nhận thanh toán toàn bộ số dư hóa đơn. Bạn có thể tiến hành thủ tục trả phòng (Check-out) ngay bây giờ."
            )
        },
        confirmButton = {
            Button(onClick = onCheckOut) {
                Text(text = "Tiến hành Check-out")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Đóng")
            }
        },
        modifier = modifier,
    )
}
