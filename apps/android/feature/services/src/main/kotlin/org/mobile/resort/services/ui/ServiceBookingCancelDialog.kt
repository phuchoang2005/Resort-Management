package org.mobile.resort.services.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import org.mobile.resort.services.data.ServiceBookingDemoModel

@Composable
fun ServiceBookingCancelDialog(
    booking: ServiceBookingDemoModel,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Xác nhận hủy") },
        text = { Text("Bạn có chắc muốn hủy lượt ${booking.serviceName}?") },
        confirmButton = { Button(onClick = onConfirm) { Text("Đồng ý hủy") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Không") } },
    )
}
