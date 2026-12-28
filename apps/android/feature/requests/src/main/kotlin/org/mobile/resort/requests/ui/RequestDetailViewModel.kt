package org.mobile.resort.requests.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.network.dto.SupportRequestDto
import org.mobile.resort.requests.data.RequestRepository

class RequestDetailViewModel(
    private val bookingId: String,
    private val requestId: String,
    private val guestId: String,
    private val repository: RequestRepository,
) : ViewModel() {
    var uiState by mutableStateOf(RequestDetailUiState())
        private set

    private var loading: Job? = null

    init {
        load()
    }

    fun load() {
        if (uiState.isCancelling || loading?.isActive == true) return
        uiState = uiState.copy(isLoading = true, canCancel = false, errorMessage = null)
        loading = viewModelScope.launch { refresh() }
    }

    fun cancel() {
        if (!uiState.canCancel || uiState.isCancelling) return
        uiState = uiState.copy(isCancelling = true, canCancel = false, errorMessage = null)
        viewModelScope.launch {
            try {
                val cancelled = repository.cancel(bookingId, requestId)
                uiState = uiState.copy(request = cancelled, isCancelling = false)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                // A server-side transition or a timeout can leave the displayed NEW state stale.
                refresh(requestError(error))
            }
        }
    }

    private suspend fun refresh(message: String? = null) {
        try {
            val result = repository.requestsFor(bookingId)
            val request = result.items.firstOrNull { it.id == requestId && it.bookingId == bookingId }
            uiState =
                uiState.copy(
                    request = request,
                    isLoading = false,
                    isCancelling = false,
                    fromCache = result.fromCache,
                    notFound = request == null && !result.fromCache,
                    canCancel = !result.fromCache && request?.canCancel() == true,
                    errorMessage = message,
                )
            if (request?.transfer != null && !result.fromCache && uiState.placeNames.isEmpty()) {
                val places = loadResult { repository.places() }.orEmpty()
                uiState = uiState.copy(placeNames = places.associate { it.id to it.name })
            }
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            val missing = error is ApiException && error.code == "NOT_FOUND"
            uiState =
                uiState.copy(
                    request = null,
                    isLoading = false,
                    isCancelling = false,
                    fromCache = false,
                    canCancel = false,
                    notFound = missing,
                    errorMessage = requestError(error),
                )
        }
    }

    private fun SupportRequestDto.canCancel(): Boolean =
        status == RequestStatus.NEW &&
            source == RequestSource.GUEST &&
            history.any { it.fromStatus == null && it.toStatus == RequestStatus.NEW && it.actorId == guestId }
}
