package org.mobile.resort.staff.ui

import org.mobile.resort.staff.ui.model.StaffInvoiceItem

data class InvoiceUiState(
    val isLoading: Boolean = false,
    val invoice: StaffInvoiceItem? = null,
    val selectedPaymentMethod: String = "CASH",
    val isPaymentSuccess: Boolean = false,
    val errorMessage: String? = null,
)
