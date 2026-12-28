package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.util.formatVnd
import org.mobile.resort.services.data.CustomServiceRequestModel
import org.mobile.resort.services.data.formatCustomServiceTime

@Composable
internal fun CustomServiceRequestCard(
    request: CustomServiceRequestModel,
    canAccept: Boolean,
    busy: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    var confirming by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(request.description, style = MaterialTheme.typography.titleMedium)
            Text(request.status.customServiceStatusLabel(), color = MaterialTheme.colorScheme.primary)
            Text("Thời gian mong muốn: ${formatCustomServiceTime(request.preferredAt)}")
            Text("Số khách: ${request.participants}")
            request.offer?.let { offer ->
                Text("Phương án: ${offer.description}")
                Text("Thời gian thực hiện: ${formatCustomServiceTime(offer.startsAt)}")
                Text("Giá trọn gói: ${formatVnd(offer.priceVnd)}", style = MaterialTheme.typography.titleMedium)
                Text("Hạn phản hồi: ${formatCustomServiceTime(offer.expiresAt)}")
            }
            request.declineReason?.let { Text("Lý do từ chối: $it") }
            if (request.status == "OFFERED")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (canAccept) Button(onClick = { confirming = true }, enabled = !busy) { Text("Chấp nhận") }
                    TextButton(onClick = onDecline, enabled = !busy) { Text("Từ chối") }
                }
            if (request.serviceBookingId != null) Text("Đã thêm vào mục Lượt dịch vụ đã đặt.")
        }
    }
    val offer = request.offer
    if (confirming && offer != null)
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("Chấp nhận phương án?") },
            text = {
                Text(
                    "Giá trọn gói: ${formatVnd(offer.priceVnd)}\n" +
                        "Thời gian thực hiện: ${formatCustomServiceTime(offer.startsAt)}\n" +
                        "Khoản phí này sẽ được tính vào hóa đơn của bạn."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirming = false
                        onAccept()
                    }
                ) {
                    Text("Chấp nhận")
                }
            },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("Quay lại") } },
        )
}
