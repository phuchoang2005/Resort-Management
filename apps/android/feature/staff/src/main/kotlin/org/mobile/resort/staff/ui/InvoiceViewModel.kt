package org.mobile.resort.staff.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.staff.data.StaffRepository

class InvoiceViewModel(
    private val bookingId: String,
    private val repository: StaffRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(InvoiceUiState(isLoading = true))
    val uiState: StateFlow<InvoiceUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository
                .loadInvoice(bookingId)
                .onSuccess { invoice ->
                    _uiState.update { it.copy(isLoading = false, invoice = invoice) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Không thể tải hóa đơn.",
                        )
                    }
                }
        }
    }

    fun selectPaymentMethod(method: String) {
        _uiState.update { it.copy(selectedPaymentMethod = method, errorMessage = null) }
    }

    fun recordPayment() {
        if (_uiState.value.isLoading) return
        val method = _uiState.value.selectedPaymentMethod
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository
                .recordPayment(bookingId, method)
                .onSuccess { updatedInvoice ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            invoice = updatedInvoice,
                            isPaymentSuccess = true,
                        )
                    }
                }
                .onFailure { error ->
                    val latest = repository.loadInvoice(bookingId).getOrNull()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            invoice = latest ?: it.invoice,
                            errorMessage = error.message ?: "Không thể ghi nhận thanh toán.",
                        )
                    }
                }
        }
    }

    fun dismissPaymentSuccess() {
        _uiState.update { it.copy(isPaymentSuccess = false) }
    }
}
