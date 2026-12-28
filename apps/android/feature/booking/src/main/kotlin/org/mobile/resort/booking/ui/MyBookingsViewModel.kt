package org.mobile.resort.booking.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading

class MyBookingsViewModel(private val repository: BookingRepository) : ViewModel() {
    private val _state = MutableStateFlow(MyBookingsUiState())
    val state: StateFlow<MyBookingsUiState> = _state
    private var loadJob: Job? = null
    private var cached: List<BookingSummary> = emptyList()
    private var refreshed = false

    init {
        viewModelScope.launch {
            repository.observeMyBookings().collect { list ->
                cached = list
                if (list.isNotEmpty() || refreshed) show(list)
            }
        }
        load()
    }

    fun load() {
        if (loadJob?.isActive == true) return
        _state.update { it.copy(bookings = if (it.bookings is Content) it.bookings else Loading, refreshError = null) }
        loadJob = viewModelScope.launch {
            repository
                .refreshMyBookings()
                .onSuccess {
                    refreshed = true
                    show(cached)
                }
                .onFailure { e ->
                    val message = e.message ?: "Không tải được danh sách phòng đã đặt"
                    _state.update {
                        if (it.bookings is Content) it.copy(refreshError = message)
                        else it.copy(bookings = Error(message))
                    }
                }
        }
    }

    private fun show(list: List<BookingSummary>) = _state.update {
        it.copy(bookings = if (list.isEmpty()) Empty else Content(list))
    }
}
