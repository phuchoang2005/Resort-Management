package org.mobile.resort.services.data

enum class ServiceBookingStatus { BOOKED, DONE, CANCELLED }

data class ServiceBookingDemoModel(
    val id: String,
    val bookingId: String,
    val serviceId: String,
    val serviceName: String,
    val slotId: String,
    val startsAt: String,
    val status: ServiceBookingStatus,
    val priceSnapshotVnd: Long,
)
