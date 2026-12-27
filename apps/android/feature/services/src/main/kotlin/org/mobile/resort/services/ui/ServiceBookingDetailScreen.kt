package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ServiceBookingDetailScreen(
    state: ServiceBookingDetailUiState, onBack: () -> Unit,
    onRetry: () -> Unit, onCancel: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack) { Text("Quay lại") }
            Text("Lượt dịch vụ đã đặt")
        }
        state.message?.let { Text(it) }
        state.error?.let { Text(it) }
        when {
            state.isLoading -> CircularProgressIndicator()
            state.error != null -> Button(onClick = onRetry) { Text("Thử lại") }
            state.bookings.isEmpty() -> Text("Bạn chưa có lượt đặt dịch vụ nào.")
            else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.bookings, key = { it.id }) { booking ->
                    ServiceBookingCard(
                        booking, state.cancellingBookingId == booking.id, onCancel,
                        allowCancel = state.isGuestCheckedIn,
                    )
                }
            }
        }
    }
}
