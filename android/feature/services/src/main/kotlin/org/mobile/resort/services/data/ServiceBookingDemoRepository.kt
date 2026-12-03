package org.mobile.resort.services.data

interface ServiceBookingDemoRepository {
    fun getBookings(): List<ServiceBookingDemoModel>
    fun createBooking(serviceId: String, slotId: String): ServiceBookingDemoModel
    fun cancelBooking(bookingId: String): ServiceBookingDemoModel
}
