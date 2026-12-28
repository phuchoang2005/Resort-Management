package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.staff.data.StaffRepository
import org.mobile.resort.staff.ui.model.StaffRequestItem

class StaffRequestsViewModel(
    private val repository: StaffRepository,
    private val staffName: String,
    private val staffId: String? = null,
) : ViewModel() {
    private val _uiState =
        MutableStateFlow(StaffRequestsUiState(staffName = staffName, staffId = staffId, isLoading = true))
    val uiState: StateFlow<StaffRequestsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.requests.collect { requests ->
                _uiState.update { it.copy(requests = requests) }
            }
        }
        refresh()
    }

    fun selectFilter(status: RequestStatus?) {
        _uiState.update { it.copy(selectedFilter = status) }
    }

    fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository
                .loadRequests()
                .onSuccess { list -> _uiState.update { it.copy(requests = list, isLoading = false) } }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Không thể tải yêu cầu.")
                    }
                }
        }
    }

    fun requestAction(request: StaffRequestItem, action: StaffRequestActionType) {
        if (_uiState.value.isSubmitting) return
        val allowed =
            when (action) {
                StaffRequestActionType.CLAIM -> request.status == RequestStatus.NEW
                StaffRequestActionType.COMPLETE -> request.status == RequestStatus.IN_PROGRESS && isMine(request)
                StaffRequestActionType.DECLINE ->
                    request.source != RequestSource.CHECKOUT &&
                        (request.status == RequestStatus.NEW ||
                            (request.status == RequestStatus.IN_PROGRESS && isMine(request)))
            }
        if (!allowed) {
            _uiState.update { it.copy(errorMessage = "Yêu cầu đã thay đổi hoặc không thuộc bạn. Hãy tải lại.") }
            return
        }
        _uiState.update {
            it.copy(
                selectedRequestForAction = request,
                actionType = action,
                reason = "",
                errorMessage = null,
                successMessage = null,
            )
        }
    }

    private fun isMine(request: StaffRequestItem): Boolean =
        if (staffId != null && request.assignedStaffId != null) request.assignedStaffId == staffId
        else request.assignedStaff == staffName

    fun updateReason(value: String) {
        _uiState.update { it.copy(reason = if (value.codePoints().count() <= 500L) value else it.reason) }
    }

    fun dismissDialog() {
        if (!_uiState.value.isSubmitting) {
            _uiState.update { it.copy(selectedRequestForAction = null, actionType = null) }
        }
    }

    fun confirmAction() {
        val selected = _uiState.value.selectedRequestForAction ?: return
        val action = _uiState.value.actionType ?: return
        if (_uiState.value.isSubmitting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            val result =
                when (action) {
                    StaffRequestActionType.CLAIM -> repository.claimRequest(selected.id, staffName)
                    StaffRequestActionType.COMPLETE -> repository.completeRequest(selected.id, _uiState.value.reason)
                    StaffRequestActionType.DECLINE -> {
                        if (_uiState.value.reason.isBlank()) {
                            _uiState.update { it.copy(isSubmitting = false, errorMessage = "Nhập lý do từ chối") }
                            return@launch
                        }
                        repository.declineRequest(selected.id, _uiState.value.reason)
                    }
                }
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedRequestForAction = null,
                            actionType = null,
                            successMessage = "Cập nhật yêu cầu thành công",
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            selectedRequestForAction = null,
                            actionType = null,
                            errorMessage = error.message ?: "Không thể cập nhật yêu cầu.",
                        )
                    }
                }
        }
    }
}
