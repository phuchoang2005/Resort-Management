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
import org.mobile.resort.staff.ui.model.StaffRoomItem

class RoomStatusViewModel(private val repository: StaffRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(RoomStatusUiState(isLoading = true))
    val uiState: StateFlow<RoomStatusUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.rooms.collect { rooms ->
                _uiState.update { it.copy(rooms = rooms) }
            }
        }
        refresh()
    }

    fun selectFilter(status: RoomStatus?) {
        _uiState.update { it.copy(selectedFilter = status) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository
                .loadRooms()
                .onSuccess { list -> _uiState.update { it.copy(rooms = list, isLoading = false) } }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Không thể tải phòng.")
                    }
                }
        }
    }

    fun requestAction(room: StaffRoomItem, action: RoomActionType) {
        if (_uiState.value.isSubmitting) return
        val allowed =
            when (action) {
                RoomActionType.START_MAINTENANCE -> room.status == RoomStatus.AVAILABLE
                RoomActionType.FINISH_MAINTENANCE -> room.status == RoomStatus.MAINTENANCE
            }
        if (!allowed) {
            _uiState.update { it.copy(errorMessage = "Trạng thái phòng đã thay đổi. Hãy tải lại.") }
            return
        }
        _uiState.update {
            it.copy(selectedRoomForAction = room, actionType = action, errorMessage = null, successMessage = null)
        }
    }

    fun dismissDialog() {
        if (!_uiState.value.isSubmitting) {
            _uiState.update { it.copy(selectedRoomForAction = null, actionType = null) }
        }
    }

    fun confirmAction() {
        val selected = _uiState.value.selectedRoomForAction ?: return
        val action = _uiState.value.actionType ?: return
        if (_uiState.value.isSubmitting) return
        val target =
            when (action) {
                RoomActionType.START_MAINTENANCE -> RoomStatus.MAINTENANCE
                RoomActionType.FINISH_MAINTENANCE -> RoomStatus.AVAILABLE
            }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            repository
                .changeRoomStatus(selected.id, target)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedRoomForAction = null,
                            actionType = null,
                            successMessage = "Đã cập nhật phòng ${selected.number}",
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedRoomForAction = null,
                            actionType = null,
                            errorMessage = error.message ?: "Không thể cập nhật phòng.",
                        )
                    }
                }
        }
    }
}
