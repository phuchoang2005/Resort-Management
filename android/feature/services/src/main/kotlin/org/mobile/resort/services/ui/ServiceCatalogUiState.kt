package org.mobile.resort.services.ui

import org.mobile.resort.services.data.ServiceDemoModel

data class ServiceCatalogUiState(
    val services: List<ServiceDemoModel> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)
