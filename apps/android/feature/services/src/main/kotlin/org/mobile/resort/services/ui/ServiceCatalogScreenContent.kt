package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import org.mobile.resort.services.data.ServiceCategory

@Composable
fun ServiceCatalogScreenContent(
    state: ServiceCatalogUiState,
    onRetry: () -> Unit,
    onService: (String) -> Unit,
    onDate: (LocalDate) -> Unit,
    onSlot: (String) -> Unit,
    onRetrySlots: () -> Unit,
    onCreateBooking: (String) -> Unit = {},
    onOpenHistory: () -> Unit = {},
    onCategory: (ServiceCategory?) -> Unit = {},
    onParticipants: (Int) -> Unit = {},
    onInstructions: (String) -> Unit = {},
    onOpenCustom: () -> Unit = {},
) {
    val slot = state.slots.firstOrNull { it.id == state.selectedSlotId }
    val visible = state.services.filter { state.selectedCategory == null || it.category == state.selectedCategory }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ServiceCatalogHeader(
                onOpenHistory,
                onOpenCustom,
                customEnabled = !state.isLoadingGuestContext && state.guestContextError == null,
            )
        }
        item { ServiceCategoryFilter(state.selectedCategory, onCategory) }
        state.guestContextError?.let { message ->
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(message)
                    Button(onClick = onRetry) { Text("Kiểm tra lại") }
                }
            }
        }
        if (state.isLoadingGuestContext) item { Text("Đang kiểm tra lượt lưu trú...") }
        else if (!state.isGuestCheckedIn && state.guestContextError == null) {
            item { Text("Bạn có thể đặt dịch vụ sau khi nhận phòng.") }
        }
        when {
            state.isLoading -> item { CircularProgressIndicator() }
            state.error != null ->
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(state.error)
                        Button(onClick = onRetry) { Text("Thử lại") }
                    }
                }
            visible.isEmpty() -> item { Text("Danh mục này hiện chưa có dịch vụ.") }
            else ->
                items(visible, key = { it.id }) { item ->
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ServiceDemoCard(item) { onService(item.id) }
                        if (item.id != state.selectedServiceId) return@Column
                        ServiceSlotDemoSection(
                            item,
                            state.selectedDate,
                            state.slots,
                            state.selectedSlotId,
                            state.isLoadingSlots,
                            state.slotError,
                            onDate,
                            onSlot,
                            onRetrySlots,
                        )
                        state.bookingMessage?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
                        state.bookingError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        if (
                            !state.isGuestCheckedIn && !state.isLoadingGuestContext && state.guestContextError == null
                        ) {
                            Text("Bạn cần nhận phòng trước khi đặt dịch vụ.", color = MaterialTheme.colorScheme.error)
                        }
                        if (slot != null && state.selectedBookingId != null && state.isGuestCheckedIn) {
                            ServiceBookingOptions(
                                item,
                                slot,
                                state.participants,
                                state.specialInstructions,
                                state.bookingGuests,
                                onParticipants,
                                onInstructions,
                            )
                            ServiceBookingConfirmButton(
                                item,
                                slot,
                                state.isBooking,
                                onCreateBooking,
                                state.participants,
                                state.specialInstructions,
                            )
                        }
                    }
                }
        }
    }
}
