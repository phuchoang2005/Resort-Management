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

class StaffServicesViewModel(
    private val repository: StaffRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffServicesUiState(isLoading = true))
    val uiState: StateFlow<StaffServicesUiState> = _uiState.asStateFlow()

    init {
        loadServices()
    }

    fun loadServices() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getServiceBookings().collect { list ->
                _uiState.update { it.copy(isLoading = false, services = list) }
            }
        }
    }

    fun loadServiceBookings() = loadServices()

    fun setFilter(status: ServiceBookingStatus?) {
        _uiState.update { it.copy(selectedFilter = status) }
    }

    fun completeService(id: String) {
        viewModelScope.launch {
            val result = repository.completeService(id)
            result.onSuccess {
                _uiState.update { it.copy(userMessage = "Đã hoàn thành dịch vụ!") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Lỗi hoàn thành dịch vụ") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
