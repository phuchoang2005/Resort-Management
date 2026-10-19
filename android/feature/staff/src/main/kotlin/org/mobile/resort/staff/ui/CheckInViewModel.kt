package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.staff.data.StaffRepository

class CheckInViewModel(
    private val bookingId: String,
    private val repository: StaffRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CheckInUiState(isLoading = true))
    val uiState: StateFlow<CheckInUiState> = _uiState.asStateFlow()

    init {
        loadBookingDetails()
    }

    fun loadBookingDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val bookings = repository.getBookings().firstOrNull() ?: emptyList()
            val booking = bookings.find { it.id == bookingId }
            if (booking == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Không tìm thấy thông tin đặt phòng") }
                return@launch
            }

            val rooms = repository.getRooms().firstOrNull() ?: emptyList()
            val room = rooms.find { it.number == booking.roomNumber }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    booking = booking,
                    room = room
                )
            }
        }
    }

    fun confirmCheckIn() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.checkIn(bookingId)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Check-in thất bại") }
            }
        }
    }
}
