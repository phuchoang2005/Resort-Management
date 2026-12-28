package org.mobile.resort.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.network.dto.RoomTypeDto
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.UiState

data class ExploreState(
    val stay: BookingSummary? = null,
    val stayError: String? = null,
    val roomTypes: UiState<List<RoomTypeDto>> = Loading,
    val places: UiState<List<PlaceDto>> = Loading,
)

class ExploreViewModel(private val api: ExploreApi, private val bookings: BookingRepository) : ViewModel() {
    private val _state = MutableStateFlow(ExploreState())
    val state: StateFlow<ExploreState> = _state

    init {
        viewModelScope.launch {
            bookings.observeMyBookings().collect { list ->
                _state.update { it.copy(stay = currentStay(list, LocalDate.now())) }
            }
        }
        loadStay()
        loadRoomTypes()
        loadPlaces()
    }

    fun loadStay() {
        _state.update { it.copy(stayError = null) }
        viewModelScope.launch {
            bookings.refreshMyBookings().onFailure { e ->
                _state.update { it.copy(stayError = e.message ?: "Không tải được đặt phòng của bạn") }
            }
        }
    }

    fun loadRoomTypes() {
        _state.update { it.copy(roomTypes = Loading) }
        viewModelScope.launch {
            val roomTypes = fetch { api.roomTypes() }
            _state.update { it.copy(roomTypes = roomTypes) }
        }
    }

    fun loadPlaces() {
        _state.update { it.copy(places = Loading) }
        viewModelScope.launch {
            val places = fetch { api.places() }
            _state.update { it.copy(places = places) }
        }
    }

    private suspend fun <T> fetch(block: suspend () -> List<T>): UiState<List<T>> =
        try {
            val items = block()
            if (items.isEmpty()) Empty else Content(items)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Error(if (e is ApiException) ApiErrorMapper.display(e) else "Không kết nối được máy chủ")
        }
}
