package org.mobile.resort.requests.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import org.mobile.resort.requests.data.RequestRepository

class MyRequestsViewModel(private val repository: RequestRepository) : ViewModel() {
    var uiState by mutableStateOf(MyRequestsUiState())
        private set

    init {
        load()
    }

    fun load() {
        val booking = repository.stayingBookings().firstOrNull()
        uiState = if (booking == null) {
            MyRequestsUiState(isLoading = false)
        } else {
            runCatching { repository.requestsFor(booking.id) }
                .fold(
                    onSuccess = { MyRequestsUiState(isLoading = false, booking = booking, requests = it) },
                    onFailure = { MyRequestsUiState(isLoading = false, booking = booking, errorMessage = "Không thể tải yêu cầu. Hãy thử lại.") },
                )
        }
    }
}
