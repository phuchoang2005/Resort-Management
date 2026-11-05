package org.mobile.resort.booking.ui

import java.time.LocalDate
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.ui.UiState

data class SearchRoomsUiState(
    val checkIn: LocalDate? = null,
    val checkOut: LocalDate? = null,
    val guests: Int = 1,
    val checkInError: String? = null,
    val checkOutError: String? = null,
    val results: UiState<List<AvailableRoom>>? = null,
    val selectedRoom: AvailableRoom? = null,
    val isSubmitting: Boolean = false,
    val bookingError: String? = null,
    val createdBooking: BookingSummary? = null,
)
