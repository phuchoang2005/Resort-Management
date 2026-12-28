package org.mobile.resort.services.data

data class ServiceGuestDemoContext(
    val bookingId: String = SAMPLE_BOOKING_ID,
    val isCheckedIn: Boolean = true,
    val invoiceFullyPaid: Boolean = false,
    val bookingGuests: Int = 4,
) {
    init {
        require(bookingGuests > 0)
    }

    companion object {
        const val SAMPLE_BOOKING_ID = "30000000-0000-4000-8000-000000000001"
    }
}
