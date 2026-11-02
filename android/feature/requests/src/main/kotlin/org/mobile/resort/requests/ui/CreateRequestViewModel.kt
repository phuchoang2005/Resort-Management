package org.mobile.resort.requests.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.mobile.resort.core.model.RequestType
import org.mobile.resort.requests.data.RequestRepository

class CreateRequestViewModel(private val repository: RequestRepository) : ViewModel() {
    var uiState by mutableStateOf(CreateRequestUiState())
        private set

    init {
        val bookings = repository.stayingBookings()
        uiState = CreateRequestUiState(
            isLoading = false,
            bookings = bookings,
            selectedBookingId = bookings.firstOrNull()?.id,
        )
    }

    fun selectBooking(id: String) {
        uiState = uiState.copy(selectedBookingId = id, errorMessage = null)
    }

    fun selectType(type: RequestType) {
        uiState = uiState.copy(type = type, errorMessage = null)
    }

    fun updateDescription(value: String) {
        if (value.length <= MAX_DESCRIPTION_LENGTH) {
            uiState = uiState.copy(description = value, errorMessage = null)
        }
    }

    fun submit() {
        val bookingId = uiState.selectedBookingId
        if (bookingId == null) {
            uiState = uiState.copy(errorMessage = "Chọn booking đang lưu trú trước khi gửi.")
            return
        }
        uiState = uiState.copy(isSaving = true, errorMessage = null)
        runCatching { repository.create(bookingId, uiState.type, uiState.description) }
            .onSuccess { created ->
                uiState = uiState.copy(isSaving = false, createdRequestId = created.id, description = "")
            }
            .onFailure { error ->
                uiState = uiState.copy(isSaving = false, errorMessage = error.message ?: "Không thể gửi yêu cầu.")
            }
    }

    fun consumeCreatedRequest() {
        uiState = uiState.copy(createdRequestId = null)
    }

    private companion object {
        const val MAX_DESCRIPTION_LENGTH = 500
    }
}
