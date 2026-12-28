package org.mobile.resort.requests.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.network.dto.SupportRequestDto
import org.mobile.resort.requests.data.StayingBooking

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyRequestsScreen(
    uiState: MyRequestsUiState,
    onRefresh: () -> Unit,
    onSelectBooking: (String) -> Unit,
    onCreateRequest: (String, Boolean) -> Unit,
    onOpenRequest: (String, String) -> Unit,
    onMessage: (String?) -> Unit,
) {
    val booking = uiState.booking
    PullToRefreshBox(isRefreshing = uiState.isLoading, onRefresh = onRefresh, modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            uiState.errorMessage?.let { message ->
                item {
                    Text(message, color = MaterialTheme.colorScheme.error)
                    OutlinedButton(onClick = onRefresh) { Text("Tải lại") }
                }
            }
            if (uiState.fromCache)
                item {
                    Text("Đang xem dữ liệu đã lưu. Chưa tải được trạng thái và chi tiết xe mới nhất.")
                }
            if (uiState.bookings.size > 1)
                items(uiState.bookings, key = { "booking-${it.id}" }) { stay ->
                    FilterChip(
                        selected = stay.id == booking?.id,
                        onClick = { onSelectBooking(stay.id) },
                        label = { Text(stay.label) },
                    )
                }
            if (!uiState.isLoading)
                item {
                    SupportCard(booking, canCreate = !uiState.fromCache, onCreateRequest, onMessage)
                }
            if (booking != null) {
                item { Text("Yêu cầu của bạn", style = MaterialTheme.typography.titleMedium) }
                if (uiState.requests.isEmpty() && !uiState.isLoading && uiState.errorMessage == null) {
                    item { Text("Chưa có yêu cầu hỗ trợ.") }
                }
            }
            items(uiState.requests, key = { it.id }) { RequestCard(it) { onOpenRequest(it.bookingId, it.id) } }
        }
    }
}

@Composable
private fun SupportCard(
    booking: StayingBooking?,
    canCreate: Boolean,
    onCreateRequest: (String, Boolean) -> Unit,
    onMessage: (String?) -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Bạn cần hỗ trợ gì?", style = MaterialTheme.typography.titleLarge)
            Text(
                booking?.label ?: "Bạn có thể gửi yêu cầu hỗ trợ sau khi check-in.",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (booking != null && canCreate) {
                Button(
                    onClick = { onCreateRequest(booking.id, false) },
                    modifier = Modifier.fillMaxWidth(),
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary,
                        ),
                ) {
                    Text("Tạo yêu cầu")
                }
                OutlinedButton(onClick = { onCreateRequest(booking.id, true) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Đặt xe đưa đón")
                }
            }
            OutlinedButton(onClick = { onMessage(booking?.id) }, modifier = Modifier.fillMaxWidth()) {
                Text(if (booking == null) "Xem tin nhắn" else "Nhắn nhân viên")
            }
        }
    }
}

@Composable
private fun RequestCard(request: SupportRequestDto, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(request.type.displayName(), style = MaterialTheme.typography.titleMedium)
            Text(request.description, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                request.status.summary(request.type),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
internal fun LoadingRequestContent() {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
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
