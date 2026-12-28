package org.mobile.resort.booking.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.booking.data.BookingRepository
import org.mobile.resort.booking.data.InvoiceNotReadyException
import org.mobile.resort.core.ui.Content
import org.mobile.resort.core.ui.Empty
import org.mobile.resort.core.ui.Error
import org.mobile.resort.core.ui.Loading

class InvoiceViewModel(
    private val bookingId: String,
    private val repository: BookingRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(InvoiceUiState())
    val state: StateFlow<InvoiceUiState> = _state
    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        if (loadJob?.isActive == true) return
        _state.update { it.copy(invoice = Loading) }
        loadJob = viewModelScope.launch {
            repository
                .getInvoice(bookingId)
                .onSuccess { invoice -> _state.update { it.copy(invoice = Content(invoice)) } }
                .onFailure { e ->
                    val invoice =
                        if (e is InvoiceNotReadyException) {
                            Empty
                        } else {
                            Error(e.message ?: "Không tải được hóa đơn")
                        }
                    _state.update { it.copy(invoice = invoice) }
                }
        }
    }
}
