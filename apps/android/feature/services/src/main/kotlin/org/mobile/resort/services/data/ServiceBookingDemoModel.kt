package org.mobile.resort.services.data

import org.mobile.resort.core.model.ServiceBookingStatus

data class ServiceBookingDemoModel(
    val id: String,
    val bookingId: String,
    val serviceId: String?,
    val serviceName: String,
    val slotId: String?,
    val startsAt: String,
    val status: ServiceBookingStatus,
    val priceSnapshotVnd: Long,
    val participants: Int = 1,
    val specialInstructions: String? = null,
    val cancelReason: String? = null,
) {
    init {
        require(participants > 0)
        require(priceSnapshotVnd >= 0)
    }
}
