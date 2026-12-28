package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.data.StaffRepository
import org.mobile.resort.staff.ui.model.StaffServiceItem

class StaffServicesViewModel(private val repository: StaffRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(StaffServicesUiState(isLoading = true))
    val uiState: StateFlow<StaffServicesUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.serviceBookings.collect { services ->
                _uiState.update { it.copy(services = services) }
            }
        }
        refresh()
    }

    fun selectFilter(status: ServiceBookingStatus?) {
        _uiState.update { it.copy(selectedFilter = status) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository
                .loadServiceBookings()
                .onSuccess { list -> _uiState.update { it.copy(services = list, isLoading = false) } }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Không thể tải dịch vụ.")
                    }
                }
        }
    }

    fun requestComplete(service: StaffServiceItem) {
        if (_uiState.value.isSubmitting) return
        if (service.status != ServiceBookingStatus.BOOKED) {
            _uiState.update { it.copy(errorMessage = "Chỉ có thể hoàn thành dịch vụ đang chờ.") }
            return
        }
        _uiState.update {
            it.copy(
                selectedServiceForAction = service,
                actionType = StaffServiceActionType.COMPLETE,
                reason = "",
                errorMessage = null,
                successMessage = null,
            )
        }
    }

    fun requestCancel(service: StaffServiceItem) {
        if (_uiState.value.isSubmitting || service.status != ServiceBookingStatus.BOOKED) return
        _uiState.update {
            it.copy(
                selectedServiceForAction = service,
                actionType = StaffServiceActionType.CANCEL,
                reason = "",
                errorMessage = null,
                successMessage = null,
            )
        }
    }

    fun updateReason(value: String) {
        _uiState.update { it.copy(reason = value.take(500)) }
    }

    fun dismissDialog() {
        if (!_uiState.value.isSubmitting) _uiState.update { it.copy(selectedServiceForAction = null) }
    }

    fun confirmComplete() {
        val selected = _uiState.value.selectedServiceForAction ?: return
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result =
                if (_uiState.value.actionType == StaffServiceActionType.CANCEL) {
                    if (_uiState.value.reason.isBlank()) {
                        _uiState.update { it.copy(isSubmitting = false, errorMessage = "Nhập lý do hủy") }
                        return@launch
                    }
                    repository.cancelService(selected.id, _uiState.value.reason)
                } else repository.completeService(selected.id)
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedServiceForAction = null,
                            successMessage =
                                if (it.actionType == StaffServiceActionType.CANCEL) "Dịch vụ đã hủy"
                                else "Dịch vụ đã hoàn tất",
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedServiceForAction = null,
                            errorMessage = error.message ?: "Không thể hoàn thành dịch vụ.",
                        )
                    }
                }
        }
    }
}
