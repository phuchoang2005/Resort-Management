package org.mobile.resort.booking.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.RoomType
import org.mobile.resort.core.ui.PrimaryActionButton
import org.mobile.resort.core.ui.roomPhoto
import org.mobile.resort.core.util.formatVnd

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun RoomDetailSheet(
    room: AvailableRoom,
    guests: Int,
    isSubmitting: Boolean,
    error: String?,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val submitting by rememberUpdatedState(isSubmitting)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = { !submitting })
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        RoomDetail(room, guests, isSubmitting, error, onConfirm)
    }
}

@Composable
private fun RoomDetail(room: AvailableRoom, guests: Int, isSubmitting: Boolean, error: String?, onConfirm: () -> Unit) {
    val nights = ChronoUnit.DAYS.between(room.checkIn, room.checkOut)
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Image(
            painterResource(roomPhoto(room.roomType.name)),
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(220.dp).clip(MaterialTheme.shapes.large),
            contentScale = ContentScale.Crop,
        )
        Text(room.roomType.name, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.headlineSmall)
        Text(
            "Phòng ${room.number} · tối đa ${room.roomType.capacity} khách",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        DetailRow("Ngày đến", formatDate(room.checkIn))
        DetailRow("Ngày đi", formatDate(room.checkOut))
        DetailRow("Số khách", "$guests")
        DetailRow("${formatVnd(room.nightlyPriceVnd)} × $nights đêm", formatVnd(room.totalVnd))
        HorizontalDivider()
        Row {
            Text("Tổng tiền", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            Text(
                formatVnd(room.totalVnd),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Text(
            "Thanh toán tại quầy lễ tân khi trả phòng",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        PrimaryActionButton("Đặt phòng", onConfirm, isLoading = isSubmitting)
    }
}

@Composable
internal fun BookingSuccessDialog(booking: BookingSummary, onOpenBooking: () -> Unit, onDismiss: () -> Unit) {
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
        confirmButton = { TextButton(onClick = onOpenBooking) { Text("Xem đơn") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Đóng") } },
    )
}

@Preview
@Composable
private fun RoomDetailPreview() {
    val checkIn = LocalDate.of(2026, 11, 2)
    val room = AvailableRoom(
        id = "r-201",
        number = "201",
        roomType = RoomType("rt-deluxe", "Deluxe hướng biển", 2),
        nightlyPriceVnd = 900_000,
        totalVnd = 1_800_000,
        checkIn = checkIn,
        checkOut = checkIn.plusDays(2),
    )
    MaterialTheme {
        Surface { RoomDetail(room, 2, false, "Phòng vừa có người đặt, vui lòng chọn phòng khác", onConfirm = {}) }
    }
}
