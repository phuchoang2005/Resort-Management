package org.mobile.resort.services.data

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId

class FakeServiceSlotDemoRepository(private val slots: List<ServiceSlotDemoModel> = ServiceSlotDemoData.slots) :
    ServiceSlotDemoRepository {

    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")

    override fun getSlots(
        serviceId: String,
        date: LocalDate,
    ): List<ServiceSlotDemoModel> =
        slots
            .filter {
                it.serviceId == serviceId &&
                    OffsetDateTime.parse(it.startsAt).atZoneSameInstant(zone).toLocalDate() == date
            }
            .sortedBy {
                OffsetDateTime.parse(it.startsAt).toInstant()
            }
}
