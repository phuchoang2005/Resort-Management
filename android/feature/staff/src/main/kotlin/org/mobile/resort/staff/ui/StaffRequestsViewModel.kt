package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.staff.data.StaffRepository

class StaffRequestsViewModel(
    private val repository: StaffRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StaffRequestsUiState(isLoading = true))
    val uiState: StateFlow<StaffRequestsUiState> = _uiState.asStateFlow()

    init {
        loadRequests()
    }

    fun loadRequests() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getRequests().collect { list ->
                _uiState.update { it.copy(isLoading = false, requests = list) }
            }
        }
    }

    fun setFilter(status: RequestStatus?) {
        _uiState.update { it.copy(selectedFilter = status) }
    }

    fun claimRequest(requestId: String, staffName: String = "Trung (Staff)") {
        viewModelScope.launch {
            val result = repository.claimRequest(requestId, staffName)
            result.onSuccess {
                _uiState.update { it.copy(userMessage = "Đã tiếp nhận xử lý yêu cầu!") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Lỗi tiếp nhận yêu cầu") }
            }
        }
    }

    fun completeRequest(requestId: String) {
        viewModelScope.launch {
            val result = repository.completeRequest(requestId)
            result.onSuccess {
                _uiState.update { it.copy(userMessage = "Đã hoàn thành công việc!") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Lỗi hoàn tất yêu cầu") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
