package org.mobile.resort.services.ui

import java.time.LocalDate
import java.time.ZoneId
import org.mobile.resort.services.data.ServiceCategory
import org.mobile.resort.services.data.ServiceDemoModel
import org.mobile.resort.services.data.ServiceSlotDemoModel

data class ServiceCatalogUiState(
    val services: List<ServiceDemoModel> = emptyList(),
    val selectedCategory: ServiceCategory? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedServiceId: String? = null,
    val selectedDate: LocalDate = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh")).plusDays(1),
    val slots: List<ServiceSlotDemoModel> = emptyList(),
    val selectedSlotId: String? = null,
    val participants: Int = 1,
    val specialInstructions: String = "",
    val selectedBookingId: String? = null,
    val isGuestCheckedIn: Boolean = false,
    val bookingGuests: Int = 0,
    val isLoadingGuestContext: Boolean = false,
    val guestContextError: String? = null,
    val isLoadingSlots: Boolean = false,
    val slotError: String? = null,
    val isBooking: Boolean = false,
    val bookingMessage: String? = null,
    val bookingError: String? = null,
)
