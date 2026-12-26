package org.mobile.resort.services.ui

import androidx.lifecycle.ViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.mobile.resort.services.data.ServiceBookingDemoRepository
import org.mobile.resort.services.data.ServiceCategory
import org.mobile.resort.services.data.ServiceCatalogDemoRepository
import org.mobile.resort.services.data.ServiceSlotDemoRepository
import org.mobile.resort.services.data.ServiceWorkflowDemoRepositoryProvider

class ServiceCatalogViewModel(
    private val repository: ServiceCatalogDemoRepository,
    private val slotRepository: ServiceSlotDemoRepository,
    private val bookingRepository: ServiceBookingDemoRepository =
        ServiceWorkflowDemoRepositoryProvider.instance,
) : ViewModel() {
    private val _state = MutableStateFlow(ServiceCatalogUiState(isLoading = true))
    val state: StateFlow<ServiceCatalogUiState> = _state

    init { loadServices() }

    fun loadServices() {
        _state.value = _state.value.copy(isLoading = true, error = null)
        _state.value = try {
            _state.value.copy(services = repository.getActiveServices(), isLoading = false)
        } catch (e: Exception) {
            _state.value.copy(isLoading = false, error = e.message ?: "Lỗi tải dịch vụ")
        }
    }

    fun selectCategory(category: ServiceCategory?) {
        val current = _state.value
        val selected = current.services.firstOrNull { it.id == current.selectedServiceId }
        val keepSelection = selected != null && (category == null || selected.category == category)
        _state.value = current.copy(
            selectedCategory = category,
            selectedServiceId = if (keepSelection) current.selectedServiceId else null,
            selectedSlotId = if (keepSelection) current.selectedSlotId else null,
            slots = if (keepSelection) current.slots else emptyList(),
            isLoadingSlots = if (keepSelection) current.isLoadingSlots else false,
            slotError = if (keepSelection) current.slotError else null,
            participants = 1,
            specialInstructions = if (keepSelection) current.specialInstructions else "",
        )
    }

    fun selectParticipants(value: Int) {
        val current = _state.value
        val service = current.services.firstOrNull { it.id == current.selectedServiceId } ?: return
        val slot = current.slots.firstOrNull { it.id == current.selectedSlotId } ?: return
        val limit = minOf(service.maxParticipants, slot.remaining)
        if (value in 1..limit) _state.value = current.copy(participants = value)
    }

    fun updateSpecialInstructions(value: String) {
        if (value.length <= 500) _state.value = _state.value.copy(specialInstructions = value)
    }

    fun selectService(id: String) {
        if (_state.value.services.none { it.id == id }) return
        _state.value = _state.value.copy(
            selectedServiceId = id, selectedSlotId = null, participants = 1, specialInstructions = "",
        )
        loadSlots(id, _state.value.selectedDate)
    }

    fun selectDate(date: LocalDate) {
        _state.value = _state.value.copy(
            selectedDate = date, selectedSlotId = null, participants = 1, specialInstructions = "",
        )
        _state.value.selectedServiceId?.let { loadSlots(it, date) }
    }

    fun selectSlot(id: String) {
        if (_state.value.slots.any { it.id == id && it.remaining > 0 }) {
            _state.value = _state.value.copy(
                selectedSlotId = id, participants = 1, bookingError = null,
            )
        }
    }

    fun createBooking(slotId: String) {
        val current = _state.value
        val serviceId = current.selectedServiceId ?: return
        if (current.isBooking || current.selectedSlotId != slotId) return
        _state.value = current.copy(isBooking = true, bookingError = null, bookingMessage = null)
        runCatching {
            bookingRepository.createBooking(
                serviceId, slotId, current.participants,
                current.specialInstructions.trim().takeIf { it.isNotEmpty() },
            )
        }
            .onSuccess {
                _state.value = _state.value.copy(
                    isBooking = false, selectedSlotId = null, participants = 1, specialInstructions = "",
                    bookingMessage = "Đặt dịch vụ thành công!",
                )
                loadSlots(serviceId, current.selectedDate)
            }.onFailure {
                _state.value = _state.value.copy(
                    isBooking = false, bookingError = it.message ?: "Không thể đặt dịch vụ.",
                )
            }
    }

    fun retrySlots() {
        _state.value.selectedServiceId?.let { loadSlots(it, _state.value.selectedDate) }
    }

    private fun loadSlots(id: String, date: LocalDate) {
        _state.value = _state.value.copy(
            isLoadingSlots = true, slotError = null, slots = emptyList(), selectedSlotId = null,
        )
        _state.value = try {
            _state.value.copy(slots = slotRepository.getSlots(id, date), isLoadingSlots = false)
        } catch (e: Exception) {
            _state.value.copy(isLoadingSlots = false, slotError = e.message ?: "Không thể tải khung giờ")
        }
    }
}
