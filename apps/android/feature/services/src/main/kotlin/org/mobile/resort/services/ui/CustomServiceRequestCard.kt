package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import org.mobile.resort.services.data.CustomServiceRequestModel

@Composable
internal fun CustomServiceRequestCard(
    request: CustomServiceRequestModel, canAccept: Boolean, busy: Boolean,
    onAccept: () -> Unit, onDecline: () -> Unit,
) {
    Card {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Yêu cầu: ${request.description}")
            Text("Trạng thái: ${request.status.customServiceStatusLabel()}")
            Text("Thời gian mong muốn: ${request.preferredAt}")
            Text("Số khách: ${request.participants}")
            request.offer?.let { offer ->
                Text("Phương án: ${offer.description}")
                Text("Thực hiện: ${offer.startsAt}")
                Text("Giá trọn gói: ${offer.priceVnd} đ")
                Text("Hạn phản hồi: ${offer.expiresAt}")
            }
            request.declineReason?.let { Text("Lý do từ chối: $it") }
            if (request.status == "OFFERED") Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (canAccept) Button(onClick = onAccept, enabled = !busy) { Text("Chấp nhận") }
                TextButton(onClick = onDecline, enabled = !busy) { Text("Từ chối") }
            }
            request.serviceBookingId?.let { Text("Mã lượt dịch vụ: $it") }
        }
    }
}
