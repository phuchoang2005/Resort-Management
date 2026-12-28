package org.mobile.resort.services.data

import java.time.LocalDate

interface ServiceRepository {
    suspend fun loadGuestContext(): Result<ServiceGuestDemoContext?>

    suspend fun loadServices(): Result<List<ServiceDemoModel>>

    suspend fun loadSlots(serviceId: String, date: LocalDate): Result<List<ServiceSlotDemoModel>>

    suspend fun loadBookings(bookingId: String): Result<List<ServiceBookingDemoModel>>

    suspend fun submitBooking(
        bookingId: String,
        serviceId: String,
        slotId: String,
        participants: Int,
        specialInstructions: String?,
    ): Result<ServiceBookingDemoModel>

    suspend fun cancelServiceBooking(
        bookingId: String,
        serviceBookingId: String,
    ): Result<ServiceBookingDemoModel>
}
