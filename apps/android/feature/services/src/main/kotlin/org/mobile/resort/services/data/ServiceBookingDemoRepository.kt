package org.mobile.resort.services.data

interface ServiceBookingDemoRepository {
    fun getBookings(): List<ServiceBookingDemoModel>

    fun createBooking(
        serviceId: String,
        slotId: String,
        participants: Int = 1,
        specialInstructions: String? = null,
    ): ServiceBookingDemoModel

    fun cancelBooking(bookingId: String): ServiceBookingDemoModel
}
