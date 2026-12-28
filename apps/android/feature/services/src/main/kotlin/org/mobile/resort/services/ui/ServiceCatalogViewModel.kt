package org.mobile.resort.services.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.services.data.ServiceCategory
import org.mobile.resort.services.data.ServiceRepository

class ServiceCatalogViewModel(private val repository: ServiceRepository) : ViewModel() {
    private val _state = MutableStateFlow(ServiceCatalogUiState(isLoading = true, isLoadingGuestContext = true))
    val state: StateFlow<ServiceCatalogUiState> = _state
    private var slotJob: Job? = null

    init {
        loadServices()
    }

    fun loadGuestContext() = viewModelScope.launch {
        _state.update { it.copy(isLoadingGuestContext = true, guestContextError = null) }
        repository
            .loadGuestContext()
            .fold(
                onSuccess = { context ->
                    _state.update {
                        it.copy(
                            selectedBookingId = context?.bookingId,
                            isGuestCheckedIn = context?.isCheckedIn == true,
                            bookingGuests = context?.bookingGuests ?: 0,
                            isLoadingGuestContext = false,
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isLoadingGuestContext = false,
                            guestContextError = error.message ?: "Không kiểm tra được lượt lưu trú.",
                        )
                    }
                },
            )
    }

    fun loadServices() = viewModelScope.launch {
        _state.update { it.copy(isLoading = true, error = null) }
        repository
            .loadServices()
            .fold(
                onSuccess = { rows -> _state.update { it.copy(services = rows, isLoading = false) } },
                onFailure = { error ->
                    _state.update { it.copy(isLoading = false, error = error.message ?: "Lỗi tải dịch vụ") }
                },
            )
    }

    fun selectCategory(category: ServiceCategory?) {
        val current = _state.value
        val selected = current.services.firstOrNull { it.id == current.selectedServiceId }
        val keep = selected != null && (category == null || selected.category == category)
        if (!keep) slotJob?.cancel()
        _state.value =
            current.copy(
                selectedCategory = category,
                selectedServiceId = if (keep) current.selectedServiceId else null,
                selectedSlotId = if (keep) current.selectedSlotId else null,
                slots = if (keep) current.slots else emptyList(),
                isLoadingSlots = if (keep) current.isLoadingSlots else false,
                slotError = if (keep) current.slotError else null,
                participants = 1,
                specialInstructions = if (keep) current.specialInstructions else "",
            )
    }

    fun selectParticipants(value: Int) {
        val current = _state.value
        val service = current.services.firstOrNull { it.id == current.selectedServiceId } ?: return
        val slot = current.slots.firstOrNull { it.id == current.selectedSlotId } ?: return
        val limit = minOf(service.maxParticipants, slot.remaining, current.bookingGuests)
        if (value in 1..limit) _state.update { it.copy(participants = value) }
    }

    fun updateSpecialInstructions(value: String) {
        if (value.length <= 500) _state.update { it.copy(specialInstructions = value) }
    }

    fun selectService(id: String) {
        if (_state.value.services.none { it.id == id }) return
        _state.update {
            it.copy(
                selectedServiceId = id,
                selectedSlotId = null,
                participants = 1,
                specialInstructions = "",
                bookingMessage = null,
                bookingError = null,
            )
        }
        loadSlots(id, _state.value.selectedDate)
    }

    fun selectDate(date: LocalDate) {
        _state.update {
            it.copy(selectedDate = date, selectedSlotId = null, participants = 1, specialInstructions = "")
        }
        _state.value.selectedServiceId?.let { loadSlots(it, date) }
    }

    fun selectSlot(id: String) {
        if (_state.value.slots.any { it.id == id && it.remaining > 0 }) {
            _state.update { it.copy(selectedSlotId = id, participants = 1, bookingError = null) }
        }
    }

    fun createBooking(slotId: String) {
        val current = _state.value
        val serviceId = current.selectedServiceId ?: return
        val bookingId = current.selectedBookingId
        if (bookingId == null || !current.isGuestCheckedIn) {
            _state.update { it.copy(bookingError = "Bạn cần nhận phòng trước khi đặt dịch vụ.") }
            return
        }
        val slot = current.slots.firstOrNull { it.id == slotId } ?: return
        val limit =
            minOf(
                current.services.first { it.id == serviceId }.maxParticipants,
                slot.remaining,
                current.bookingGuests,
            )
        if (current.isBooking || current.selectedSlotId != slotId || current.participants !in 1..limit) return
        _state.update { it.copy(isBooking = true, bookingError = null, bookingMessage = null) }
        viewModelScope.launch {
            repository
                .submitBooking(
                    bookingId,
                    serviceId,
                    slotId,
                    current.participants,
                    current.specialInstructions.trim().takeIf { it.isNotEmpty() },
                )
                .fold(
                    onSuccess = {
                        _state.update {
                            it.copy(
                                isBooking = false,
                                selectedSlotId = null,
                                participants = 1,
                                specialInstructions = "",
                                bookingMessage = "Đặt dịch vụ thành công!",
                            )
                        }
                        loadSlots(serviceId, current.selectedDate)
                    },
                    onFailure = { error ->
                        _state.update {
                            it.copy(
                                isBooking = false,
                                bookingError = error.message ?: "Không thể đặt dịch vụ.",
                            )
                        }
                        if ((error as? ApiException)?.code == "SERVICE_FULL") {
                            loadSlots(serviceId, current.selectedDate)
                        }
                    },
                )
        }
    }

    fun retrySlots() {
        _state.value.selectedServiceId?.let { loadSlots(it, _state.value.selectedDate) }
    }

    private fun loadSlots(id: String, date: LocalDate) {
        slotJob?.cancel()
        _state.update { it.copy(isLoadingSlots = true, slotError = null, slots = emptyList(), selectedSlotId = null) }
        slotJob = viewModelScope.launch {
            repository
                .loadSlots(id, date)
                .fold(
                    onSuccess = { rows ->
                        _state.update { current ->
                            if (current.selectedServiceId == id && current.selectedDate == date)
                                current.copy(slots = rows, isLoadingSlots = false)
                            else current
                        }
                    },
                    onFailure = { error ->
                        _state.update { current ->
                            if (current.selectedServiceId == id && current.selectedDate == date)
                                current.copy(
                                    isLoadingSlots = false,
                                    slotError = error.message ?: "Không thể tải khung giờ",
                                )
                            else current
                        }
                    },
                )
        }
    }
}
