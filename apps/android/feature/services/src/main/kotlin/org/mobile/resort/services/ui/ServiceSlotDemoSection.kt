package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import org.mobile.resort.services.data.ServiceDemoModel
import org.mobile.resort.services.data.ServiceSlotDemoModel

@Composable
fun ServiceSlotDemoSection(
    service: ServiceDemoModel,
    date: LocalDate,
    slots: List<ServiceSlotDemoModel>,
    selectedId: String?,
    loading: Boolean,
    error: String?,
    onDate: (LocalDate) -> Unit,
    onSlot: (String) -> Unit,
    onRetry: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Khung giờ - ${service.name}", style = MaterialTheme.typography.titleLarge)
        ServiceDateSelector(date, onDate)
        when {
            loading -> CircularProgressIndicator()
            error != null ->
                Column {
                    Text(error, color = MaterialTheme.colorScheme.error)
                    Button(onClick = onRetry) { Text("Thử lại") }
                }
            slots.isEmpty() -> Text("Ngày này chưa có khung giờ.")
            else ->
                slots.forEach { slot ->
                    ServiceSlotCard(slot, slot.id == selectedId) { onSlot(slot.id) }
                }
        }
    }
}
