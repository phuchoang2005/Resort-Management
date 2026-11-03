package org.mobile.resort.booking.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary

@Composable
internal fun BookingConfirmDialog(
    room: AvailableRoom,
    guests: Int,
    isSubmitting: Boolean,
    error: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Xác nhận đặt phòng") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Phòng ${room.number} · ${room.roomType.name}")
                Text("${formatDate(room.checkIn)} – ${formatDate(room.checkOut)} · $guests khách")
                Text("Tạm tính ${formatVnd(room.totalVnd)}", style = MaterialTheme.typography.titleSmall)
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = !isSubmitting) {
                if (isSubmitting) CircularProgressIndicator(Modifier.padding(2.dp)) else Text("Đặt phòng")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Hủy") }
        },
    )
}

@Composable
internal fun BookingSuccessDialog(booking: BookingSummary, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Đặt phòng thành công") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Mã đặt phòng ${booking.code}")
                Text("${formatDate(booking.checkIn)} – ${formatDate(booking.checkOut)}")
                Text("Tổng ${formatVnd(booking.totalAmountVnd)}", style = MaterialTheme.typography.titleSmall)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Đóng") }
        },
    )
}
