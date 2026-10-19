package org.mobile.resort.staff.ui

import org.mobile.resort.staff.data.StaffInvoiceItem

data class InvoiceUiState(
    val isLoading: Boolean = false,
    val invoice: StaffInvoiceItem? = null,
    val selectedPaymentMethod: String = "CASH", // CASH or TRANSFER
    val isPaymentSuccess: Boolean = false,
    val isCheckOutSuccess: Boolean = false,
    val userMessage: String? = null,
    val errorMessage: String? = null
)
