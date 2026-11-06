package org.mobile.resort.services.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.mobile.resort.services.data.ServiceBookingDemoRepository

class ServiceBookingDetailViewModel(
    private val repository: ServiceBookingDemoRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ServiceBookingDetailUiState(isLoading = true))
    val state: StateFlow<ServiceBookingDetailUiState> = _state


    fun refresh() {
        _state.value = _state.value.copy(isLoading = true, error = null)
        _state.value = runCatching { repository.getBookings() }
            .fold(
                onSuccess = { _state.value.copy(bookings = it, isLoading = false) },
                onFailure = { _state.value.copy(isLoading = false, error = it.message ?: "Lỗi tải lịch sử.") },
            )
    }

    fun cancelBooking(id: String) {
        if (_state.value.cancellingBookingId != null) return
        _state.value = _state.value.copy(cancellingBookingId = id, error = null, message = null)
        runCatching { repository.cancelBooking(id) }
            .onSuccess {
                _state.value = _state.value.copy(
                    bookings = repository.getBookings(), cancellingBookingId = null,
                    message = "Đã hủy lượt đặt dịch vụ.",
                )
            }
            .onFailure {
                _state.value = _state.value.copy(
                    cancellingBookingId = null, error = it.message ?: "Không thể hủy lượt đặt.",
                )
            }
    }
}
