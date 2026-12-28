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

/** ViewModel quản lý danh sách và bộ lọc đặt phòng cho nhân viên lễ tân. */
class StaffBookingsViewModel(private val repository: StaffRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(StaffBookingsUiState(isLoading = true))
    val uiState: StateFlow<StaffBookingsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.bookings.collect { bookings ->
                _uiState.update { it.copy(bookings = bookings, isLoading = false) }
            }
        }
        refresh()
    }

    fun selectFilter(status: BookingStatus?) {
        _uiState.update { it.copy(selectedFilter = status) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository
                .loadBookings()
                .onSuccess { list ->
                    _uiState.update { it.copy(bookings = list, isLoading = false) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Không thể tải danh sách đặt phòng.",
                        )
                    }
                }
        }
    }
}
