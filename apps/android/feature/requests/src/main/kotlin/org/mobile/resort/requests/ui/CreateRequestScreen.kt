package org.mobile.resort.requests.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.LocalTime
import org.mobile.resort.core.model.RequestType
import org.mobile.resort.core.ui.DateField
import org.mobile.resort.core.ui.TimeField
import org.mobile.resort.requests.data.RequestPlace

@Composable
fun CreateRequestScreen(
    uiState: CreateRequestUiState,
    onSelectBooking: (String) -> Unit,
    onSelectType: (RequestType) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onTransferChange: (TransferDraft) -> Unit,
    onRetry: () -> Unit,
    onRetryPlaces: () -> Unit,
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
        if (uiState.bookings.isEmpty()) {
            Text(uiState.errorMessage ?: "Bạn có thể gửi yêu cầu sau khi check-in.")
            Button(onClick = onRetry) { Text("Tải lại") }
            return@Column
        }
        Text("Kỳ ở", style = MaterialTheme.typography.titleMedium)
        uiState.bookings.forEach { booking ->
            FilterChip(
                selected = booking.id == uiState.selectedBookingId,
                enabled = uiState.canEdit,
                onClick = { onSelectBooking(booking.id) },
                label = { Text(booking.label) },
            )
        }
        Text("Loại yêu cầu", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RequestType.entries.forEach { type ->
                FilterChip(
                    selected = uiState.type == type,
                    enabled = uiState.canEdit,
                    onClick = { onSelectType(type) },
                    label = { Text(type.displayName()) },
                )
            }
        }
        OutlinedTextField(
            value = uiState.description,
            onValueChange = onDescriptionChange,
            enabled = uiState.canEdit,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Chi tiết theo ý bạn") },
            supportingText = { Text("${uiState.description.trim().codePoints().count()}/500") },
            minLines = 3,
        )
        if (uiState.type == RequestType.TRANSFER) TransferFields(uiState, onTransferChange, onRetryPlaces)
        uiState.errorMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        if (uiState.retryPending) Text("Chưa xác nhận kết quả. Gửi lại sẽ dùng cùng yêu cầu.")
        Button(
            onClick = onSubmit,
            enabled =
                !uiState.isSaving &&
                    !uiState.isLoadingPlaces &&
                    (uiState.retryPending || uiState.type != RequestType.TRANSFER || uiState.placesError == null),
            modifier = Modifier.fillMaxWidth(),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary,
                    contentColor = MaterialTheme.colorScheme.onTertiary,
                ),
        ) {
            if (uiState.isSaving) CircularProgressIndicator()
            else Text(if (uiState.retryPending) "Gửi lại" else "Gửi yêu cầu")
        }
    }
}

@Composable
private fun TransferFields(state: CreateRequestUiState, change: (TransferDraft) -> Unit, retry: () -> Unit) {
    val draft = state.transfer
    if (state.isLoadingPlaces) CircularProgressIndicator()
    state.placesError?.let {
        Text(it, color = MaterialTheme.colorScheme.error)
        TextButton(onClick = retry) { Text("Tải lại địa điểm") }
    }
    PlacePicker("Điểm đón", draft.fromPlaceId, state.places, state.canEdit) { change(draft.copy(fromPlaceId = it)) }
    PlacePicker("Điểm đến", draft.toPlaceId, state.places, state.canEdit) { change(draft.copy(toPlaceId = it)) }
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        DateField(
            "Ngày đón",
            draft.date.ifEmpty { null }?.let(LocalDate::parse),
            { change(draft.copy(date = it.toString())) },
            Modifier.weight(1f),
            enabled = state.canEdit,
        )
        TimeField(
            "Giờ đón",
            draft.time.ifEmpty { null }?.let(LocalTime::parse),
            { change(draft.copy(time = it.toString())) },
            Modifier.weight(1f),
            enabled = state.canEdit,
        )
    }
    OutlinedTextField(
        draft.passengers,
        { change(draft.copy(passengers = it)) },
        enabled = state.canEdit,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text("Số khách") },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    OutlinedTextField(
        draft.luggageNote,
        { change(draft.copy(luggageNote = it)) },
        enabled = state.canEdit,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Ghi chú hành lý") },
        supportingText = { Text("${draft.luggageNote.trim().codePoints().count()}/200") },
    )
}

@Composable
private fun PlacePicker(
    label: String,
    selectedId: String?,
    places: List<RequestPlace>,
    enabled: Boolean,
    select: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        OutlinedButton(onClick = { expanded = true }, enabled = enabled && places.isNotEmpty()) {
            Text(places.firstOrNull { it.id == selectedId }?.let { "$label · ${it.name}" } ?: label)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            places.forEach { place ->
                DropdownMenuItem(
                    text = { Text(place.name) },
                    onClick = {
                        expanded = false
                        select(place.id)
                    },
                )
            }
        }
    }
}
