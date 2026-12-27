package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun CustomServiceRequestsScreen(
    state: CustomServiceRequestsUiState, canCreate: Boolean,
    onBack: () -> Unit, onRefresh: () -> Unit,
    onDescription: (String) -> Unit, onPreferredAt: (String) -> Unit,
    onParticipants: (String) -> Unit, onSubmit: () -> Unit,
    onAccept: (String) -> Unit, onDecline: (String) -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Row { TextButton(onClick = onBack) { Text("Quay lại") }; TextButton(onClick = onRefresh) { Text("Tải lại") } } }
        item { Text("DỊCH VỤ THEO YÊU CẦU") }
        if (canCreate) item { CustomServiceRequestForm(state, onDescription, onPreferredAt, onParticipants, onSubmit) }
        else item { Text("Không thể tạo yêu cầu mới hoặc chấp nhận báo giá khi kỳ ở không còn CHECKED_IN.") }
        state.infoMessage?.let { item { Text(it) } }
        state.errorMessage?.let { item { Text(it) } }
        if (state.isLoading) item { CircularProgressIndicator() }
        if (!state.isLoading && state.errorMessage == null && state.requests.isEmpty()) item { Text("Chưa có yêu cầu dịch vụ riêng.") }
        items(state.requests, key = { it.id }) { request ->
            CustomServiceRequestCard(request, canCreate, state.actionRequestId != null,
                { onAccept(request.id) }, { onDecline(request.id) })
        }
    }
}
