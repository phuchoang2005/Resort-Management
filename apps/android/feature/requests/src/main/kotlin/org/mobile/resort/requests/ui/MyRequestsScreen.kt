package org.mobile.resort.requests.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MyRequestsScreen(
    uiState: MyRequestsUiState,
    onRefresh: () -> Unit,
    onSelectBooking: (String) -> Unit,
    onCreateRequest: (String, Boolean) -> Unit,
    onOpenRequest: (String, String) -> Unit,
    onMessage: (String?) -> Unit,
) {
    if (uiState.isLoading) {
        LoadingRequestContent()
        return
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Yêu cầu hỗ trợ", style = MaterialTheme.typography.headlineSmall)
            TextButton(onClick = onRefresh) { Text("Tải lại") }
            uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (uiState.fromCache) Text("Đang xem dữ liệu đã lưu. Chưa tải được trạng thái và chi tiết xe mới nhất.")
        }
        items(uiState.bookings, key = { "booking-${it.id}" }) { booking ->
            FilterChip(selected = booking.id == uiState.booking?.id, onClick = { onSelectBooking(booking.id) },
                label = { Text(booking.label) })
        }
        item {
            val booking = uiState.booking
            TextButton(onClick = { onMessage(booking?.id) }) {
                Text(if (booking == null) "Xem tin nhắn" else "Nhắn nhân viên")
            }
            if (booking == null && uiState.errorMessage == null && !uiState.fromCache) {
                Text("Bạn có thể gửi yêu cầu hỗ trợ sau khi check-in.")
            } else if (booking != null && !uiState.fromCache) {
                Button(onClick = { onCreateRequest(booking.id, false) }) { Text("Tạo yêu cầu") }
                TextButton(onClick = { onCreateRequest(booking.id, true) }) { Text("Xe đưa đón") }
                if (uiState.requests.isEmpty() && uiState.errorMessage == null) Text("Chưa có yêu cầu hỗ trợ.")
            }
        }
        items(uiState.requests, key = { it.id }) { request ->
            Card(modifier = Modifier.fillMaxWidth().clickable { onOpenRequest(request.bookingId, request.id) }) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(request.type.displayName(), style = MaterialTheme.typography.titleMedium)
                    Text(request.description, maxLines = 2)
                    Text(request.status.summary(request.type), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
internal fun LoadingRequestContent() {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
    }
}

@Composable
internal fun EmptyRequestContent(title: String, detail: String, actionLabel: String, onAction: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(detail, style = MaterialTheme.typography.bodyMedium)
        Button(onClick = onAction) { Text(actionLabel) }
    }
}
