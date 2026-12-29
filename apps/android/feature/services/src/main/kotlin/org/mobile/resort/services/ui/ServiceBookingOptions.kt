package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.mobile.resort.services.data.ServiceDemoModel
import org.mobile.resort.services.data.ServiceSlotDemoModel

@Composable
fun ServiceBookingOptions(
    service: ServiceDemoModel,
    slot: ServiceSlotDemoModel,
    participants: Int,
    instructions: String,
    bookingGuests: Int,
    onParticipants: (Int) -> Unit,
    onInstructions: (String) -> Unit,
) {
    val limit = minOf(service.maxParticipants, slot.remaining, bookingGuests)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Thông tin đặt dịch vụ", style = MaterialTheme.typography.titleMedium)
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Số người tham gia", Modifier.weight(1f))
            OutlinedButton(
                onClick = { onParticipants(participants - 1) },
                enabled = participants > 1,
                modifier = Modifier.semantics { contentDescription = "Giảm số người" },
            ) {
                Text("−")
            }
            Text("$participants", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(
                onClick = { onParticipants(participants + 1) },
                enabled = participants < limit,
                modifier = Modifier.semantics { contentDescription = "Tăng số người" },
            ) {
                Text("+")
            }
        }
        Text("Tối đa $limit người theo dịch vụ, lượt lưu trú và sức chứa.", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            value = instructions,
            onValueChange = onInstructions,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Ghi chú cá nhân (không bắt buộc)") },
            supportingText = { Text("${instructions.length}/500 ký tự") },
            minLines = 2,
        )
    }
}
