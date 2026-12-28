package org.mobile.resort.services.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.services.data.ServiceRepository

class ServiceBookingDetailViewModel(private val repository: ServiceRepository) : ViewModel() {
    private val _state = MutableStateFlow(ServiceBookingDetailUiState(isLoading = true))
    val state: StateFlow<ServiceBookingDetailUiState> = _state
    private var activeBookingId: String? = null

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null, isGuestCheckedIn = false) }
            repository
                .loadGuestContext()
                .fold(
                    onSuccess = { context ->
                        val bookingId = context?.bookingId
                        activeBookingId = bookingId
                        _state.update { it.copy(isGuestCheckedIn = context?.isCheckedIn == true) }
                        if (bookingId == null) {
                            _state.update { it.copy(isLoading = false, bookings = emptyList()) }
                        } else
                            repository
                                .loadBookings(bookingId)
                                .fold(
                                    onSuccess = { rows ->
                                        _state.update { it.copy(bookings = rows, isLoading = false) }
                                    },
                                    onFailure = { error ->
                                        _state.update {
                                            it.copy(isLoading = false, error = error.message ?: "Lỗi tải lịch sử.")
                                        }
                                    },
                                )
                    },
                    onFailure = { error ->
                        _state.update {
                            it.copy(isLoading = false, error = error.message ?: "Không kiểm tra được lượt lưu trú.")
                        }
                    },
                )
        }
    }

    fun cancelBooking(serviceBookingId: String) {
        if (!_state.value.isGuestCheckedIn) return
        val bookingId = activeBookingId ?: return
        if (_state.value.cancellingBookingId != null) return
        viewModelScope.launch {
            _state.update { it.copy(cancellingBookingId = serviceBookingId, error = null, message = null) }
            repository
                .cancelServiceBooking(bookingId, serviceBookingId)
                .fold(
                    onSuccess = {
                        _state.update { it.copy(cancellingBookingId = null, message = "Đã hủy lượt đặt dịch vụ.") }
                        refresh()
                    },
                    onFailure = { error ->
                        val message = error.message ?: "Không thể hủy lượt đặt."
                        repository
                            .loadBookings(bookingId)
                            .fold(
                                onSuccess = { rows ->
                                    _state.update {
                                        it.copy(
                                            cancellingBookingId = null,
                                            bookings = rows,
                                            error = message,
                                        )
                                    }
                                },
                                onFailure = { _state.update { it.copy(cancellingBookingId = null, error = message) } },
                            )
                    },
                )
        }
    }
}
