package org.mobile.resort.booking.ui

import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.UiState

data class MyBookingsUiState(
    val bookings: UiState<List<BookingSummary>> = Loading,
    val refreshError: String? = null,
)
