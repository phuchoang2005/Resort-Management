package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.data.StaffRepository

class StaffBookingsViewModel(
    private val repository: StaffRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffBookingsUiState(isLoading = true))
    val uiState: StateFlow<StaffBookingsUiState> = _uiState.asStateFlow()

    init {
        loadBookings()
    }

    fun loadBookings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getBookings().collect { list ->
                _uiState.update { it.copy(isLoading = false, bookings = list) }
            }
        }
    }

    fun setFilter(status: BookingStatus?) {
        _uiState.update { it.copy(selectedFilter = status) }
    }

    fun checkIn(bookingId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = repository.checkIn(bookingId)
            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        userMessage = "Check-in thành công!",
                        errorMessage = null
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = err.message ?: "Check-in thất bại"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
