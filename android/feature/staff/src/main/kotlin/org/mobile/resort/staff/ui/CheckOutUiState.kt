package org.mobile.resort.staff.ui

import org.mobile.resort.staff.data.StaffBookingItem
import org.mobile.resort.staff.data.StaffInvoiceItem

data class CheckOutUiState(
    val isLoading: Boolean = false,
    val booking: StaffBookingItem? = null,
    val invoice: StaffInvoiceItem? = null,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)
