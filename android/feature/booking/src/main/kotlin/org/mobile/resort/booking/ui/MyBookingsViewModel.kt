package org.mobile.resort.booking.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading

class MyBookingsViewModel(private val repository: BookingRepository) : ViewModel() {
    private val _state = MutableStateFlow(MyBookingsUiState())
    val state: StateFlow<MyBookingsUiState> = _state
    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        if (loadJob?.isActive == true) return
        _state.update { it.copy(bookings = Loading) }
        loadJob = viewModelScope.launch {
            repository.getMyBookings()
                .onSuccess { list ->
                    _state.update { it.copy(bookings = if (list.isEmpty()) Empty else Content(list)) }
                }
                .onFailure { e ->
                    _state.update { it.copy(bookings = Error(e.message ?: "Không tải được danh sách phòng đã đặt")) }
                }
        }
    }
}
