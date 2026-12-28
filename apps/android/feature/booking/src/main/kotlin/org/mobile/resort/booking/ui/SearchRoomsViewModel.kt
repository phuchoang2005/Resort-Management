package org.mobile.resort.booking.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.data.RoomUnavailableException
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.UiState

const val MIN_GUESTS = 1
const val MAX_GUESTS = 10

class SearchRoomsViewModel(
    private val repository: BookingRepository,
    initial: SearchRoomsUiState = SearchRoomsUiState(),
) : ViewModel() {
    private val _state = MutableStateFlow(initial)
    val state: StateFlow<SearchRoomsUiState> = _state

    fun onCheckInChange(value: LocalDate) = _state.update {
        it.copy(checkIn = value, checkInError = null, checkOutError = null, results = null)
    }

    fun onCheckOutChange(value: LocalDate) = _state.update {
        it.copy(checkOut = value, checkOutError = null, results = null)
    }

    fun onGuestsChange(value: Int) = _state.update {
        it.copy(guests = value.coerceIn(MIN_GUESTS, MAX_GUESTS), results = null)
    }

    fun search() {
        val s = _state.value
        if (s.results == Loading) return
        val checkInError = if (s.checkIn == null) "Chọn ngày đến" else null
        val checkOutError =
            when {
                s.checkOut == null -> "Chọn ngày đi"
                s.checkIn != null && !s.checkOut.isAfter(s.checkIn) -> "Ngày đi phải sau ngày đến"
                else -> null
            }
        if (s.checkIn == null || s.checkOut == null || checkOutError != null) {
            _state.update { it.copy(checkInError = checkInError, checkOutError = checkOutError) }
            return
        }
        _state.update { it.copy(results = Loading) }
        viewModelScope.launch {
            repository
                .searchAvailable(s.checkIn, s.checkOut, s.guests)
                .onSuccess { rooms ->
                    _state.update { it.copy(results = if (rooms.isEmpty()) Empty else Content(rooms)) }
                }
                .onFailure { e ->
                    _state.update { it.copy(results = Error(e.message ?: "Không tải được danh sách phòng")) }
                }
        }
    }

    fun onRoomSelected(room: AvailableRoom) = _state.update { it.copy(selectedRoom = room, bookingError = null) }

    fun onBookingDismissed() {
        if (_state.value.isSubmitting) return
        _state.update { it.copy(selectedRoom = null, bookingError = null) }
    }

    fun onBookingShown() = _state.update { it.copy(createdBooking = null) }

    fun book() {
        val s = _state.value
        val room = s.selectedRoom ?: return
        if (s.isSubmitting) return
        _state.update { it.copy(isSubmitting = true, bookingError = null) }
        viewModelScope.launch {
            repository
                .createBooking(room.id, room.checkIn, room.checkOut, s.guests)
                .onSuccess { booking ->
                    _state.update { it.copy(isSubmitting = false, selectedRoom = null, createdBooking = booking) }
                }
                .onFailure { e ->
                    if (e is RoomUnavailableException) {
                        _state.update {
                            it.copy(
                                isSubmitting = false,
                                bookingError = "Phòng vừa có người đặt, vui lòng chọn phòng khác",
                                results = it.results.without(room),
                            )
                        }
                    } else {
                        _state.update {
                            it.copy(isSubmitting = false, bookingError = e.message ?: "Không đặt được phòng")
                        }
                    }
                }
        }
    }
}

private fun UiState<List<AvailableRoom>>?.without(room: AvailableRoom): UiState<List<AvailableRoom>>? {
    if (this !is Content) return this
    val remaining = data.filterNot { it.id == room.id }
    return if (remaining.isEmpty()) Empty else Content(remaining)
}
