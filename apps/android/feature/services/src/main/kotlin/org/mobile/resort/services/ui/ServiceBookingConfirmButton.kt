package org.mobile.resort.services.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import java.text.NumberFormat
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.mobile.resort.services.data.ServiceDemoModel
import org.mobile.resort.services.data.ServiceSlotDemoModel

@Composable
fun ServiceBookingConfirmButton(
    service: ServiceDemoModel,
    slot: ServiceSlotDemoModel,
    isBooking: Boolean,
    onConfirm: (String) -> Unit,
    participants: Int = 1,
    instructions: String = "",
) {
    val showDialog = remember { mutableStateOf(false) }
    Button(onClick = { showDialog.value = true }, enabled = !isBooking) {
        Text(if (isBooking) "Đang đặt..." else "Đặt dịch vụ")
    }
    if (showDialog.value)
        AlertDialog(
            onDismissRequest = { showDialog.value = false },
            title = { Text("Xác nhận đặt dịch vụ") },
            text = {
                Text(
                    buildString {
                        append(service.name)
                        append("\n").append(dateTime(slot.startsAt))
                        append("\nSố người: ").append(participants)
                        append("\n").append(price(service.priceVnd))
                        if (instructions.isNotBlank()) append("\nGhi chú: ").append(instructions.trim())
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDialog.value = false
                        onConfirm(slot.id)
                    }
                ) {
                    Text("Xác nhận đặt")
                }
            },
            dismissButton = { TextButton(onClick = { showDialog.value = false }) { Text("Quay lại") } },
        )
}

private fun dateTime(value: String) =
    OffsetDateTime.parse(value)
        .atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh"))
        .format(DateTimeFormatter.ofPattern("dd/MM/yyyy - HH:mm"))

private fun price(value: Long) =
    "Giá cho cả lượt đặt: ${NumberFormat.getNumberInstance(Locale("vi", "VN")).format(value)} ₫"
