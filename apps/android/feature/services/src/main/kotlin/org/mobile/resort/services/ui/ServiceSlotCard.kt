package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import org.mobile.resort.services.data.ServiceSlotDemoModel

@Composable
fun ServiceSlotCard(
    slot: ServiceSlotDemoModel,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val time =
        OffsetDateTime.parse(slot.startsAt)
            .atZoneSameInstant(ZoneId.of("Asia/Ho_Chi_Minh"))
            .format(DateTimeFormatter.ofPattern("HH:mm"))
    Card(
        onClick = onClick,
        enabled = slot.remaining > 0,
        modifier = Modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant
            ),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(time, style = MaterialTheme.typography.titleMedium)
                Text(if (slot.remaining > 0) "Còn ${slot.remaining}/${slot.capacity} chỗ" else "Hết chỗ")
            }
            if (selected) Text("Đã chọn", color = MaterialTheme.colorScheme.primary)
        }
    }
}
