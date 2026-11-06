package org.mobile.resort.services.ui

import androidx.lifecycle.ViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.mobile.resort.services.data.ServiceBookingDemoRepository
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

    fun selectService(id: String) {
        if (_state.value.services.none { it.id == id }) return
        _state.value = _state.value.copy(selectedServiceId = id, selectedSlotId = null)
        loadSlots(id, _state.value.selectedDate)
    }

    fun selectDate(date: LocalDate) {
        _state.value = _state.value.copy(selectedDate = date, selectedSlotId = null)
        _state.value.selectedServiceId?.let { loadSlots(it, date) }
    }

    fun selectSlot(id: String) {
        if (_state.value.slots.any { it.id == id && it.remaining > 0 }) {
            _state.value = _state.value.copy(selectedSlotId = id, bookingError = null)
        }
    }

    fun createBooking(slotId: String) {
        val current = _state.value
        val serviceId = current.selectedServiceId ?: return
        if (current.isBooking || current.selectedSlotId != slotId) return
        _state.value = current.copy(isBooking = true, bookingError = null, bookingMessage = null)
        runCatching { bookingRepository.createBooking(serviceId, slotId) }
            .onSuccess {
                _state.value = _state.value.copy(
                    isBooking = false, selectedSlotId = null,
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
