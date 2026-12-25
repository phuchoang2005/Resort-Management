package org.mobile.resort.services.data

data class ServiceGuestDemoContext(
    val isCheckedIn: Boolean = true,
    val invoiceFullyPaid: Boolean = false,
    val bookingGuests: Int = 1,
) {
    init {
        require(bookingGuests > 0)
    }
}
