package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.LocalTime
import org.mobile.resort.core.ui.BackButton

@Composable
internal fun CustomServiceHeader(onBack: () -> Unit, onRefresh: (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        BackButton(onBack)
        Text("Yêu cầu riêng", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        onRefresh?.let { TextButton(onClick = it) { Text("Tải lại") } }
    }
}

@Composable
internal fun CustomServiceRequestsScreen(
    state: CustomServiceRequestsUiState,
    canCreate: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onDescription: (String) -> Unit,
    onDate: (LocalDate) -> Unit,
    onTime: (LocalTime) -> Unit,
    onParticipants: (String) -> Unit,
    onSubmit: () -> Unit,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit,
) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { CustomServiceHeader(onBack, onRefresh) }
        if (canCreate) item { CustomServiceRequestForm(state, onDescription, onDate, onTime, onParticipants, onSubmit) }
        else item { Text("Bạn cần nhận phòng trước khi gửi yêu cầu.") }
        state.infoMessage?.let { item { Text(it, color = MaterialTheme.colorScheme.primary) } }
        state.errorMessage?.let { item { Text(it, color = MaterialTheme.colorScheme.error) } }
        if (state.isLoading) item { CircularProgressIndicator() }
        if (!state.isLoading && state.errorMessage == null && state.requests.isEmpty()) {
            item { Text("Bạn chưa gửi yêu cầu riêng nào.") }
        }
        items(state.requests, key = { it.id }) { request ->
            CustomServiceRequestCard(
                request,
                canCreate,
                state.actionRequestId != null,
                { onAccept(request.id) },
                { onDecline(request.id) },
            )
        }
    }
}
