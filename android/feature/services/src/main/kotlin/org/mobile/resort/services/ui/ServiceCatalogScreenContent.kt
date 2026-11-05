package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun ServiceCatalogScreenContent(
    state: ServiceCatalogUiState, onRetry: () -> Unit,
    onService: (String) -> Unit, onDate: (LocalDate) -> Unit,
    onSlot: (String) -> Unit, onRetrySlots: () -> Unit,
) {
    val selected = state.services.firstOrNull { it.id == state.selectedServiceId }
    LazyColumn(Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Column {
            Text("DỊCH VỤ RESORT")
            Text("Khám phá dịch vụ")
        } }
        when {
            state.isLoading -> item { CircularProgressIndicator() }
            state.error != null -> item { Column {
                Text(state.error)
                Button(onClick = onRetry) { Text("Thử lại") }
            } }
            state.services.isEmpty() -> item { Text("Hiện chưa có dịch vụ.") }
            else -> items(state.services, key = { it.id }) { service ->
                ServiceDemoCard(service) { onService(service.id) }
            }
        }
        selected?.let { service -> item {
            ServiceSlotDemoSection(
                service, state.selectedDate, state.slots,
                state.selectedSlotId, state.isLoadingSlots, state.slotError,
                onDate, onSlot, onRetrySlots,
            )
        } }
    }
}
