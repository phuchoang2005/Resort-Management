package org.mobile.resort.services.data

data class ServiceGuestDemoContext(
    val isCheckedIn: Boolean = true,
    val invoiceFullyPaid: Boolean = false,
    val bookingGuests: Int = 4, // Fixture only; production must use the current booking guest count.
) {
    init {
        require(bookingGuests > 0)
    }
}
