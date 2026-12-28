package org.mobile.resort.booking.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.data.InvalidBookingStateException
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading

class BookingDetailViewModel(
    private val bookingId: String,
    private val repository: BookingRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(BookingDetailUiState())
    val state: StateFlow<BookingDetailUiState> = _state

    init {
        load()
    }

    fun load() {
        _state.update { it.copy(booking = Loading) }
        viewModelScope.launch {
            repository
                .getBooking(bookingId)
                .onSuccess { booking -> _state.update { it.copy(booking = Content(booking)) } }
                .onFailure { e ->
                    _state.update { it.copy(booking = Error(e.message ?: "Không tải được đơn đặt phòng")) }
                }
        }
    }

    fun onCancelClick() {
        val booking = (_state.value.booking as? Content)?.data ?: return
        if (booking.status != BookingStatus.CONFIRMED) return
        _state.update { it.copy(showCancelConfirm = true, cancelError = null) }
    }

    fun onCancelDismissed() {
        if (_state.value.isCancelling) return
        _state.update { it.copy(showCancelConfirm = false, cancelError = null) }
    }

    fun cancel() {
        if (_state.value.isCancelling) return
        _state.update { it.copy(isCancelling = true, cancelError = null) }
        viewModelScope.launch {
            repository
                .cancelBooking(bookingId)
                .onSuccess { booking ->
                    _state.update {
                        it.copy(booking = Content(booking), isCancelling = false, showCancelConfirm = false)
                    }
                }
                .onFailure { e ->
                    val message =
                        if (e is InvalidBookingStateException) {
                            "Đơn này không còn hủy được"
                        } else {
                            e.message ?: "Không hủy được đơn đặt phòng"
                        }
                    _state.update { it.copy(isCancelling = false, cancelError = message) }
                }
        }
    }
}
