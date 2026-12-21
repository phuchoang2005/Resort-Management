package org.mobile.resort.booking.ui

import org.mobile.resort.booking.model.Invoice
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.UiState

data class InvoiceUiState(val invoice: UiState<Invoice> = Loading)
