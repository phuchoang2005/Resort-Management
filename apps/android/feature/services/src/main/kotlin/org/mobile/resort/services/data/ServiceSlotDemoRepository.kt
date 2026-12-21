package org.mobile.resort.services.data

import java.time.LocalDate

interface ServiceSlotDemoRepository {
    fun getSlots(
        serviceId: String,
        date: LocalDate,
    ): List<ServiceSlotDemoModel>
}
