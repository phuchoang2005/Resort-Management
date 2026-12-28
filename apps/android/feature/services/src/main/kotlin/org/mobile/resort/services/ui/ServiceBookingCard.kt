package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.services.data.ServiceBookingDemoModel

@Composable
fun ServiceBookingCard(
    booking: ServiceBookingDemoModel,
    isCancelling: Boolean,
    onCancel: (String) -> Unit,
    allowCancel: Boolean = true,
) {
    val confirm = remember { mutableStateOf(false) }
    val canCancel =
        allowCancel &&
            booking.status == ServiceBookingStatus.BOOKED &&
            OffsetDateTime.parse(booking.startsAt).isAfter(OffsetDateTime.now())
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(booking.serviceName, style = MaterialTheme.typography.titleMedium)
            Text(bookingTime(booking.startsAt))
            Text("Số người tham gia: ${booking.participants}")
            Text(bookingPrice(booking.priceSnapshotVnd))
            booking.specialInstructions?.let { Text("Ghi chú: $it") }
            booking.cancelReason?.let { Text("Lý do hủy: $it") }
            Text("Trạng thái: ${booking.status.displayName()}")
            if (canCancel)
                Button(onClick = { confirm.value = true }, enabled = !isCancelling) {
                    Text(if (isCancelling) "Đang hủy..." else "Hủy lượt đặt")
                }
        }
    }
    if (confirm.value)
        ServiceBookingCancelDialog(
            booking,
            onDismiss = { confirm.value = false },
            onConfirm = {
                confirm.value = false
                onCancel(booking.id)
            },
        )
}

private fun bookingTime(value: String) =
    OffsetDateTime.parse(value)
        .atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh"))
        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm"))

private fun bookingPrice(value: Long) =
    "Giá đã chốt: ${NumberFormat.getNumberInstance(Locale("vi", "VN")).format(value)} ₫"

private fun ServiceBookingStatus.displayName() =
    when (this) {
        ServiceBookingStatus.BOOKED -> "Đã đặt"
        ServiceBookingStatus.DONE -> "Đã hoàn thành"
        ServiceBookingStatus.CANCELLED -> "Đã hủy"
    }
