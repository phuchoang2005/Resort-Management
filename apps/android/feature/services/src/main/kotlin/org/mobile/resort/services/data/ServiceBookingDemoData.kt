package org.mobile.resort.services.data

import java.time.OffsetDateTime
import java.time.ZoneId

object ServiceBookingDemoData {
    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")
    private val now = OffsetDateTime.now(zone)
    private val spa = ServiceDemoData.services.first()
    private val buffet = ServiceDemoData.services[1]

    fun initialBookings() = listOf(
        booking("20000000-0000-4000-8000-000000000001", spa,
            "past-spa-slot", now.minusDays(2), ServiceBookingStatus.DONE),
        booking("20000000-0000-4000-8000-000000000002", buffet,
            "past-buffet-slot", now.minusDays(1), ServiceBookingStatus.CANCELLED),
    )

    private fun booking(
        id: String, service: ServiceDemoModel, slotId: String,
        time: OffsetDateTime, status: ServiceBookingStatus,
    ) = ServiceBookingDemoModel(
        id, "30000000-0000-4000-8000-000000000001", service.id,
        service.name, slotId, time.toString(), status, service.priceVnd,
    )
}
