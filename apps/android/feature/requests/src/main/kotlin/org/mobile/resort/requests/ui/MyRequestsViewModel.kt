package org.mobile.resort.requests.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.mobile.resort.requests.data.RequestRepository

class MyRequestsViewModel(
    private val repository: RequestRepository,
    private val state: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {
    var uiState by mutableStateOf(MyRequestsUiState())
        private set

    private var loading: Job? = null

    init {
        load()
    }

    fun selectBooking(id: String) {
        if (uiState.bookings.none { it.id == id }) return
        state["bookingId"] = id
        load(refreshBookings = false)
    }

    fun load() = load(refreshBookings = true)

    private fun load(refreshBookings: Boolean) {
        loading?.cancel()
        uiState = uiState.copy(isLoading = true, errorMessage = null)
        loading = viewModelScope.launch {
            val bookings =
                try {
                    if (refreshBookings) repository.stayingBookings() else uiState.bookings
                } catch (error: java.io.IOException) {
                    if (uiState.bookings.isEmpty()) {
                        val cachedId = state.get<String>("bookingId")
                        if (cachedId != null) {
                            val cached = loadResult { repository.requestsFor(cachedId) }?.takeIf { it.fromCache }
                            if (cached != null) {
                                uiState =
                                    MyRequestsUiState(isLoading = false, requests = cached.items, fromCache = true)
                                return@launch
                            }
                        }
                        uiState =
                            MyRequestsUiState(isLoading = false, errorMessage = "Không thể tải kỳ ở. Hãy thử lại.")
                        return@launch
                    }
                    uiState.bookings
                } catch (error: kotlinx.coroutines.CancellationException) {
                    throw error
                } catch (error: Exception) {
                    uiState = MyRequestsUiState(isLoading = false, errorMessage = requestError(error))
                    return@launch
                }
            val selected = state.get<String>("bookingId")
            val booking = bookings.firstOrNull { it.id == selected } ?: bookings.firstOrNull()
            if (booking == null) {
                uiState = MyRequestsUiState(isLoading = false)
                return@launch
            }
            state["bookingId"] = booking.id
            try {
                val loaded = repository.requestsFor(booking.id)
                uiState = MyRequestsUiState(false, bookings, booking, loaded.items, loaded.fromCache)
            } catch (error: kotlinx.coroutines.CancellationException) {
                throw error
            } catch (error: Exception) {
                uiState = MyRequestsUiState(false, bookings, booking, errorMessage = requestError(error))
            }
        }
    }
}
