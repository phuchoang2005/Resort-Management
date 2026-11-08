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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.RoomType
import org.mobile.resort.core.model.BookingStatus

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
            TextButton(onClick = onDismiss, enabled = !isSubmitting) { Text("Quay lại") }
        },
    )
}

@Composable
internal fun BookingSuccessDialog(
    booking: BookingSummary,
    onDismiss: () -> Unit,
    onOpenBookings: () -> Unit = {},
) {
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
            TextButton(onClick = onOpenBookings) { Text("Phòng đã đặt") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
    )
}

private val previewCheckIn = LocalDate.of(2026, 11, 2)

private val previewRoom = AvailableRoom(
    id = "r-201",
    number = "201",
    roomType = RoomType("rt-deluxe", "Deluxe hướng biển", 2),
    nightlyPriceVnd = 900_000,
    totalVnd = 1_800_000,
    checkIn = previewCheckIn,
    checkOut = previewCheckIn.plusDays(2),
)

@Preview
@Composable
private fun BookingConfirmDialogPreview() {
    MaterialTheme {
        BookingConfirmDialog(previewRoom, guests = 2, isSubmitting = false, error = null, onConfirm = {}, onDismiss = {})
    }
}

@Preview
@Composable
private fun BookingRoomTakenPreview() {
    MaterialTheme {
        BookingConfirmDialog(
            previewRoom,
            guests = 2,
            isSubmitting = false,
            error = "Phòng vừa có người đặt, vui lòng chọn phòng khác",
            onConfirm = {},
            onDismiss = {},
        )
    }
}

@Preview
@Composable
private fun BookingSuccessDialogPreview() {
    MaterialTheme {
        BookingSuccessDialog(
            BookingSummary(
                id = "b-preview",
                code = "BK-0002",
                guestId = "11111111-1111-4111-8111-111111111111",
                roomId = previewRoom.id,
                checkIn = previewRoom.checkIn,
                checkOut = previewRoom.checkOut,
                guests = 2,
                status = BookingStatus.CONFIRMED,
                nightlyPriceSnapshotVnd = 900_000,
                totalAmountVnd = 1_800_000,
            ),
            onDismiss = {},
        )
    }
}
