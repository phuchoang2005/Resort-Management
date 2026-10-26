package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.StaffRepository

class RoomStatusViewModel(
    private val repository: StaffRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RoomStatusUiState(isLoading = true))
    val uiState: StateFlow<RoomStatusUiState> = _uiState.asStateFlow()

    init {
        loadRooms()
    }

    fun loadRooms() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getRooms().collect { list ->
                _uiState.update { it.copy(isLoading = false, rooms = list) }
            }
        }
    }

    fun setFilter(status: RoomStatus?) {
        _uiState.update { it.copy(selectedStatusFilter = status) }
    }

    fun changeStatus(roomId: String, status: RoomStatus) {
        viewModelScope.launch {
            val result = repository.changeRoomStatus(roomId, status)
            result.onSuccess {
                _uiState.update { it.copy(userMessage = "Đã cập nhật trạng thái phòng thành công!") }
            }.onFailure { err ->
                _uiState.update { it.copy(errorMessage = err.message ?: "Lỗi đổi trạng thái phòng") }
            }
        }
    }

    fun toggleMaintenance(roomId: String, currentStatus: RoomStatus) {
        val targetStatus = if (currentStatus == RoomStatus.MAINTENANCE) {
            RoomStatus.AVAILABLE
        } else {
            RoomStatus.MAINTENANCE
        }
        changeStatus(roomId, targetStatus)
    }

    fun clearMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
