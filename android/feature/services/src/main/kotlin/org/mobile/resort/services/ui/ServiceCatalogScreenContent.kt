package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@Composable
fun ServiceCatalogScreenContent(
    state: ServiceCatalogUiState, onRetry: () -> Unit,
    onService: (String) -> Unit, onDate: (LocalDate) -> Unit,
    onSlot: (String) -> Unit, onRetrySlots: () -> Unit,
    onCreateBooking: (String) -> Unit = {}, onOpenHistory: () -> Unit = {},
) {
    val service = state.services.firstOrNull { it.id == state.selectedServiceId }
    val slot = state.slots.firstOrNull { it.id == state.selectedSlotId }
    LazyColumn(Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Column {
            Text("DỊCH VỤ RESORT", style = MaterialTheme.typography.titleLarge)
            Text("Khám phá dịch vụ")
            TextButton(onClick = onOpenHistory) { Text("Lượt dịch vụ đã đặt") }
        } }
        state.bookingMessage?.let { item { Text(it, color = MaterialTheme.colorScheme.primary) } }
        state.bookingError?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
        when {
            state.isLoading -> item { CircularProgressIndicator() }
            state.error != null -> item {
                Text(state.error ?: "Không thể tải dịch vụ.")
                Button(onClick = onRetry) { Text("Thử lại") }
            }
            state.services.isEmpty() -> item { Text("Hiện chưa có dịch vụ.") }
            else -> items(state.services, key = { it.id }) { item ->
                ServiceDemoCard(item) { onService(item.id) }
            }
        }
        service?.let { item {
            ServiceSlotDemoSection(
                it, state.selectedDate, state.slots, state.selectedSlotId,
                state.isLoadingSlots, state.slotError, onDate, onSlot, onRetrySlots,
            )
        } }
        if (service != null && slot != null) item {
            ServiceBookingConfirmButton(service, slot, state.isBooking, onCreateBooking)
        }
    }
}
