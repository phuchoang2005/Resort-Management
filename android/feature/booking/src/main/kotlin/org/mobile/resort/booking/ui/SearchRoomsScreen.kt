package org.mobile.resort.booking.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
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
    onOpenBookings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Tìm phòng", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            DateField("Ngày đến", state.checkIn, state.checkInError, onCheckInChange, Modifier.weight(1f))
            DateField("Ngày đi", state.checkOut, state.checkOutError, onCheckOutChange, Modifier.weight(1f))
        }
        GuestsStepper(state.guests, onGuestsChange)
        Button(onClick = onSearch, enabled = state.results != Loading, modifier = Modifier.fillMaxWidth()) {
            Text("Tìm phòng")
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (val results = state.results) {
                null -> EmptyView("Chọn ngày và số khách để xem phòng trống")
                Loading -> LoadingView()
                Empty -> EmptyView("Không còn phòng phù hợp trong khoảng ngày này")
                is Error -> ErrorView(results, onRetry = onSearch)
                is Content -> LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(results.data, key = { it.id }) { room ->
                        AvailableRoomCard(room, Modifier.clickable(onClickLabel = "Đặt phòng") { onRoomSelected(room) })
                    }
                }
            }
        }
    }
    state.selectedRoom?.let { room ->
        BookingConfirmDialog(
            room = room,
            guests = state.guests,
            isSubmitting = state.isSubmitting,
            error = state.bookingError,
            onConfirm = onBook,
            onDismiss = onBookingDismissed,
        )
    }
    state.createdBooking?.let {
        BookingSuccessDialog(
            booking = it,
            onDismiss = onBookingShown,
            onOpenBookings = onOpenBookings,
        )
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
