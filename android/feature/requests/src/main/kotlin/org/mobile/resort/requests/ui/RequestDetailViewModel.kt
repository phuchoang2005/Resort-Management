package org.mobile.resort.requests.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.requests.data.RequestRepository

class RequestDetailViewModel(
    private val requestId: String,
    private val repository: RequestRepository,
) : ViewModel() {
    var uiState by mutableStateOf(RequestDetailUiState())
        private set

    init {
        load()
    }

    fun load() {
        uiState = repository.request(requestId)?.let { RequestDetailUiState(isLoading = false, request = it) }
            ?: RequestDetailUiState(isLoading = false, errorMessage = "Không tìm thấy yêu cầu hỗ trợ.")
    }

    fun cancel() {
        val request = uiState.request ?: return
        if (request.status != RequestStatus.NEW) {
            uiState = uiState.copy(errorMessage = "Chỉ có thể hủy yêu cầu ở trạng thái NEW.")
            return
        }
        uiState = uiState.copy(isCancelling = true, errorMessage = null)
        runCatching { repository.cancel(request.id) }
            .onSuccess { uiState = uiState.copy(isCancelling = false, request = it) }
            .onFailure { uiState = uiState.copy(isCancelling = false, errorMessage = it.message ?: "Không thể hủy yêu cầu.") }
    }
}
