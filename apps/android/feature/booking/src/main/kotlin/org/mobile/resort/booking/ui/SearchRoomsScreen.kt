package org.mobile.resort.booking.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.EmptyView
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.ErrorView
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.LoadingView
import org.mobile.resort.core.ui.PrimaryActionButton

@Composable
fun SearchRoomsScreen(
    state: SearchRoomsUiState,
    onCheckInChange: (LocalDate) -> Unit,
    onCheckOutChange: (LocalDate) -> Unit,
    onGuestsChange: (Int) -> Unit,
    onSearch: () -> Unit,
    onRoomSelected: (AvailableRoom) -> Unit,
    onBook: () -> Unit,
    onBookingDismissed: () -> Unit,
    onBookingShown: () -> Unit,
    onOpenBooking: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { SearchForm(state, onCheckInChange, onCheckOutChange, onGuestsChange, onSearch) }
        when (val results = state.results) {
            null -> item { EmptyView("Bấm Tìm phòng để xem phòng trống", Modifier.height(160.dp)) }
            Loading -> item { LoadingView(Modifier.height(160.dp)) }
            Empty -> item { EmptyView("Không còn phòng phù hợp trong khoảng ngày này", Modifier.height(160.dp)) }
            is Error -> item { ErrorView(results, onRetry = onSearch, Modifier.height(160.dp)) }
            is Content -> {
                item { Text("${results.data.size} phòng trống", style = MaterialTheme.typography.titleMedium) }
                items(results.data, key = { it.id }) { room -> AvailableRoomCard(room, onClick = { onRoomSelected(room) }) }
            }
        }
    }
    state.selectedRoom?.let { room ->
        RoomDetailSheet(
            room = room,
            guests = state.guests,
            isSubmitting = state.isSubmitting,
            error = state.bookingError,
            onConfirm = onBook,
            onDismiss = onBookingDismissed,
        )
    }
    state.createdBooking?.let { booking ->
        BookingSuccessDialog(booking, onOpenBooking = { onOpenBooking(booking.id) }, onDismiss = onBookingShown)
    }
}

@Composable
private fun SearchForm(
    state: SearchRoomsUiState,
    onCheckInChange: (LocalDate) -> Unit,
    onCheckOutChange: (LocalDate) -> Unit,
    onGuestsChange: (Int) -> Unit,
    onSearch: () -> Unit,
) {
    Card {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                DateField("Ngày đến", state.checkIn, state.checkInError, onCheckInChange, Modifier.weight(1f))
                DateField("Ngày đi", state.checkOut, state.checkOutError, onCheckOutChange, Modifier.weight(1f))
            }
            GuestsStepper(state.guests, onGuestsChange)
            PrimaryActionButton("Tìm phòng", onSearch, enabled = state.results != Loading)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(
    label: String,
    value: LocalDate?,
    error: String?,
    onValueChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPicker by rememberSaveable { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = value?.let(::formatDate).orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            isError = error != null,
            supportingText = error?.let { { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.matchParentSize().clickable(onClickLabel = label) { showPicker = true })
    }
    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = value?.toUtcMillis(),
            selectableDates = FromToday,
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onValueChange(it.toLocalDate()) }
                    showPicker = false
                }) { Text("Chọn") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Hủy") }
            },
        ) {
            DatePicker(pickerState)
        }
    }
}

@Composable
private fun GuestsStepper(guests: Int, onGuestsChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Số khách", Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        OutlinedButton(
            onClick = { onGuestsChange(guests - 1) },
            enabled = guests > MIN_GUESTS,
            modifier = Modifier.semantics { contentDescription = "Giảm số khách" },
        ) { Text("−") }
        Text("$guests", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(
            onClick = { onGuestsChange(guests + 1) },
            enabled = guests < MAX_GUESTS,
            modifier = Modifier.semantics { contentDescription = "Tăng số khách" },
        ) { Text("+") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
private object FromToday : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= LocalDate.now().toUtcMillis()
}

private fun LocalDate.toUtcMillis() = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

private fun Long.toLocalDate() = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()
