package org.mobile.resort.services.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.mobile.resort.services.data.ServiceCatalogDemoRepository

class ServiceCatalogViewModel(
    private val repository: ServiceCatalogDemoRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(ServiceCatalogUiState(isLoading = true))
    val state: StateFlow<ServiceCatalogUiState> = _state

    init {
        loadServices()
    }

    fun loadServices() {
        _state.value = ServiceCatalogUiState(isLoading = true)
        _state.value = try {
            ServiceCatalogUiState(services = repository.getActiveServices())
        } catch (exception: Exception) {
            ServiceCatalogUiState(error = exception.message ?: "Không thể tải dịch vụ")
        }
    }
}
