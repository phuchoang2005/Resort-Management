package org.mobile.resort.requests.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.RequestType

@Composable
fun CreateRequestScreen(
    uiState: CreateRequestUiState,
    onSelectBooking: (String) -> Unit,
    onSelectType: (RequestType) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    if (uiState.isLoading) {
        LoadingRequestContent()
        return
    }
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tạo yêu cầu hỗ trợ", style = MaterialTheme.typography.headlineSmall)
        Text("Booking đang lưu trú")
        uiState.bookings.forEach { booking ->
            FilterChip(
                selected = booking.id == uiState.selectedBookingId,
                onClick = { onSelectBooking(booking.id) },
                label = { Text("${booking.code} · Phòng ${booking.roomNumber}") },
            )
        }
        Text("Loại yêu cầu")
        RequestType.entries.filter { it != RequestType.TRANSFER }.forEach { type ->
            FilterChip(
                selected = uiState.type == type,
                onClick = { onSelectType(type) },
                label = { Text(type.displayName()) },
            )
        }
        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Mô tả") },
            supportingText = { Text("${uiState.description.length}/500") },
            minLines = 4,
            isError = uiState.errorMessage != null,
        )
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = onSubmit,
            enabled = !uiState.isSaving,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (uiState.isSaving) CircularProgressIndicator() else Text("Gửi yêu cầu")
        }
    }
}
