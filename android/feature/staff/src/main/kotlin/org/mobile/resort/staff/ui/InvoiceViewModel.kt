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
    private val repository: StaffRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(InvoiceUiState(isLoading = true))
    val uiState: StateFlow<InvoiceUiState> = _uiState.asStateFlow()

    init {
        loadInvoice()
    }

    fun loadInvoice() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.getInvoice(bookingId)
            result.onSuccess { inv ->
                _uiState.update { it.copy(isLoading = false, invoice = inv) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Lỗi tải hóa đơn") }
            }
        }
    }

    fun selectPaymentMethod(method: String) {
        _uiState.update { it.copy(selectedPaymentMethod = method) }
    }

    fun recordPayment() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val method = _uiState.value.selectedPaymentMethod
            val result = repository.recordPayment(bookingId, method)
            result.onSuccess {
                loadInvoice()
                _uiState.update { it.copy(userMessage = "Đã ghi nhận thanh toán $method thành công!") }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Lỗi ghi nhận thanh toán") }
            }
        }
    }

    fun checkOut() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.checkOut(bookingId)
            result.onSuccess {
                _uiState.update { it.copy(isLoading = false, isCheckOutSuccess = true, userMessage = "Check-out thành công!") }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message ?: "Lỗi check-out") }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(userMessage = null, errorMessage = null) }
    }
}
