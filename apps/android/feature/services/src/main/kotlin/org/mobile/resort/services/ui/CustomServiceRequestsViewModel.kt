package org.mobile.resort.services.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.mobile.resort.services.data.CustomServiceRepository

class CustomServiceRequestsViewModel(
    repository: CustomServiceRepository,
    bookingId: String,
    serviceId: String?,
    checkedIn: Boolean,
) : ViewModel() {
    private val mutable = MutableStateFlow(CustomServiceRequestsUiState())
    val state = mutable.asStateFlow()
    private val actions = CustomServiceRequestsActions(repository, bookingId, serviceId, checkedIn, mutable)

    init { refresh() }
    fun refresh() = actions.refresh(viewModelScope)
    fun updateDescription(value: String) = mutable.update { it.copy(description = value.take(500), errorMessage = null) }
    fun updatePreferredAt(value: String) = mutable.update { it.copy(preferredAt = value, errorMessage = null) }
    fun updateParticipants(value: String) = mutable.update { it.copy(participants = value.filter(Char::isDigit), errorMessage = null) }
    fun submit() = actions.submit(viewModelScope)
    fun accept(id: String) = actions.accept(id, viewModelScope)
    fun decline(id: String) = actions.decline(id, viewModelScope)
}
