package org.mobile.resort.staff.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight

@Composable
fun CheckOutSuccessDialog(
    roomNumber: String,
    guestName: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "✓ Trả phòng thành công",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        },
        text = {
            Text(
                text =
                    "Đã hoàn tất trả phòng cho khách $guestName. Phòng $roomNumber đã được chuyển sang trạng thái Cần dọn dẹp và tự động tạo việc dọn buồng phòng.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Về danh sách đặt phòng")
            }
        },
    )
}
