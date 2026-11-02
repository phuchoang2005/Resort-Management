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
    onCreateRequest: () -> Unit,
    onOpenRequest: (String) -> Unit,
) {
    when {
        uiState.isLoading -> LoadingRequestContent()
        uiState.errorMessage != null -> ErrorRequestContent(uiState.errorMessage, onRefresh)
        uiState.booking == null -> EmptyRequestContent(
            title = "Chưa có booking đang lưu trú",
            detail = "Bạn có thể gửi yêu cầu hỗ trợ sau khi check-in.",
            actionLabel = "Tải lại",
            onAction = onRefresh,
        )
        uiState.requests.isEmpty() -> EmptyRequestContent(
            title = "Chưa có yêu cầu hỗ trợ",
            detail = "Gửi yêu cầu cho phòng ${uiState.booking.roomNumber} khi bạn cần hỗ trợ.",
            actionLabel = "Tạo yêu cầu",
            onAction = onCreateRequest,
        )
        else -> LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Yêu cầu hỗ trợ", style = MaterialTheme.typography.headlineSmall)
                Text("${uiState.booking.code} · Phòng ${uiState.booking.roomNumber}", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onCreateRequest, modifier = Modifier.padding(top = 12.dp)) { Text("Tạo yêu cầu") }
            }
            items(uiState.requests, key = { it.id }) { request ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenRequest(request.id) },
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(request.type.displayName(), style = MaterialTheme.typography.titleMedium)
                        Text(request.description, maxLines = 2)
                        Text("Trạng thái: ${request.status.displayName()}", style = MaterialTheme.typography.labelLarge)
                    }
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
private fun ErrorRequestContent(message: String, onRetry: () -> Unit) {
    EmptyRequestContent("Không thể tải yêu cầu", message, "Thử lại", onRetry)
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
