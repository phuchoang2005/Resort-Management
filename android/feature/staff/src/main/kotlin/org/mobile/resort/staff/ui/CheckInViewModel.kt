package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.staff.data.StaffRepository

/** ViewModel điều phối nghiệp vụ nhận phòng cho một booking cụ thể. */
class CheckInViewModel(
    private val bookingId: String,
    private val repository: StaffRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(CheckInUiState(isLoading = true))
    val uiState: StateFlow<CheckInUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        val booking = repository.findBooking(bookingId)
        val room = booking?.let { repository.findRoomByNumber(it.roomNumber) }
        _uiState.value = if (booking == null) {
            CheckInUiState(
                isLoading = false,
                errorMessage = "Không tìm thấy thông tin đặt phòng ($bookingId)."
            )
        } else {
            CheckInUiState(
                isLoading = false,
                booking = booking,
                room = room,
                errorMessage = if (room == null) "Không tìm thấy thông tin phòng ${booking.roomNumber}." else null
            )
        }
    }

    fun confirmCheckIn() {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.checkIn(bookingId)
                .onSuccess { updatedBooking ->
                    val updatedRoom = repository.findRoomByNumber(updatedBooking.roomNumber)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            booking = updatedBooking,
                            room = updatedRoom,
                            isSuccess = true
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Không thể nhận phòng."
                        )
                    }
                }
        }
    }

    fun dismissSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }
}
