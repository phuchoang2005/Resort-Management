package org.mobile.resort.staff.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun CheckInSuccessDialog(
    onDismiss: () -> Unit,
    onNavigateToInvoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Text(
                text = "✓",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(text = "Nhận phòng thành công!")
        },
        text = {
            Text(
                text = "Khách đã hoàn tất thủ tục nhận phòng. Trạng thái phòng được cập nhật thành Đang ở (OCCUPIED)."
            )
        },
        confirmButton = {
            Button(onClick = onNavigateToInvoice) {
                Text(text = "Xem hóa đơn")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Về danh sách")
            }
        },
        modifier = modifier
    )
}
