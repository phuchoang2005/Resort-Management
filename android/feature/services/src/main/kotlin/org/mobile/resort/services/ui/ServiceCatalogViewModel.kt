package org.mobile.resort.services.ui

import androidx.lifecycle.ViewModel
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.mobile.resort.services.data.ServiceCatalogDemoRepository
import org.mobile.resort.services.data.ServiceSlotDemoRepository

class ServiceCatalogViewModel(
    private val repository: ServiceCatalogDemoRepository,
    private val slotRepository: ServiceSlotDemoRepository,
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
        val date = _state.value.selectedDate
        _state.value = _state.value.copy(selectedServiceId = id, selectedSlotId = null)
        loadSlots(id, date)
    }

    fun selectDate(date: LocalDate) {
        val serviceId = _state.value.selectedServiceId
        _state.value = _state.value.copy(selectedDate = date, selectedSlotId = null)
        if (serviceId != null) loadSlots(serviceId, date)
    }

    fun selectSlot(id: String) {
        val slot = _state.value.slots.firstOrNull { it.id == id }
        if (slot != null && slot.remaining > 0) {
            _state.value = _state.value.copy(selectedSlotId = id)
        }
    }

    fun retrySlots() {
        val id = _state.value.selectedServiceId ?: return
        loadSlots(id, _state.value.selectedDate)
    }

    private fun loadSlots(id: String, date: LocalDate) {
        _state.value = _state.value.copy(
            isLoadingSlots = true, slotError = null,
            slots = emptyList(), selectedSlotId = null,
        )
        _state.value = try {
            _state.value.copy(
                slots = slotRepository.getSlots(id, date),
                isLoadingSlots = false,
            )
        } catch (e: Exception) {
            _state.value.copy(
                isLoadingSlots = false,
                slotError = e.message ?: "Không thể tải khung giờ",
            )
        }
    }
}
