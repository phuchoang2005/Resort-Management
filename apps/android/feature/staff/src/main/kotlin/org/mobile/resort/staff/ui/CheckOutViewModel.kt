package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.staff.data.StaffRepository

class CheckOutViewModel(
    private val bookingId: String,
    private val repository: StaffRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(CheckOutUiState(isLoading = true))
    val uiState: StateFlow<CheckOutUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository
                .loadCheckOut(bookingId)
                .onSuccess { item ->
                    _uiState.update { it.copy(isLoading = false, checkOutItem = item) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Không thể tải thông tin trả phòng.",
                        )
                    }
                }
        }
    }

    fun toggleKeyCard(checked: Boolean) {
        _uiState.update { it.copy(keyCardReturned = checked) }
    }

    fun toggleRoomInspected(checked: Boolean) {
        _uiState.update { it.copy(roomInspected = checked) }
    }

    fun toggleMinibar(checked: Boolean) {
        _uiState.update { it.copy(minibarSettled = checked) }
    }

    fun confirmCheckOut() {
        if (!_uiState.value.canConfirmCheckOut) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository
                .checkOut(bookingId)
                .onSuccess { updated ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            checkOutItem = updated,
                            isSuccess = true,
                        )
                    }
                }
                .onFailure { error ->
                    val latest = repository.loadCheckOut(bookingId).getOrNull()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            checkOutItem = latest ?: it.checkOutItem,
                            errorMessage = error.message ?: "Không thể hoàn tất trả phòng.",
                        )
                    }
                }
        }
    }

    fun dismissSuccess() {
        _uiState.update { it.copy(isSuccess = false) }
    }
}
