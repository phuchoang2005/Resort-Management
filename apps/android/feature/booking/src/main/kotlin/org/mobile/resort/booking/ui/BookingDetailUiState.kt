package org.mobile.resort.booking.ui

import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.ui.Loading
import org.mobile.resort.core.ui.UiState

data class BookingDetailUiState(
    val booking: UiState<BookingSummary> = Loading,
    val showCancelConfirm: Boolean = false,
    val isCancelling: Boolean = false,
    val cancelError: String? = null,
)
