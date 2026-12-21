package org.mobile.resort.services.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object ServiceSlotDemoData {
    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")
    private val day1 = LocalDate.now(zone).plusDays(1)
    private val day2 = day1.plusDays(1)

    private const val SPA = "0f6b7f1a-2a51-4b1d-9d3a-001000000001"
    private const val BUFFET = "0f6b7f1a-2a51-4b1d-9d3a-001000000002"
    private const val TRANSFER = "0f6b7f1a-2a51-4b1d-9d3a-001000000003"

    val slots = listOf(
        slot("10000000-0000-4000-8000-000000000001", SPA, day1, "09:00", 8, 5),
        slot("10000000-0000-4000-8000-000000000002", SPA, day1, "14:00", 8, 2),
        slot("10000000-0000-4000-8000-000000000003", SPA, day1, "16:00", 6, 0),
        slot("10000000-0000-4000-8000-000000000004", SPA, day2, "10:00", 8, 4),
        slot("10000000-0000-4000-8000-000000000005", BUFFET, day1, "07:00", 20, 12),
        slot("10000000-0000-4000-8000-000000000006", BUFFET, day1, "08:30", 20, 0),
        slot("10000000-0000-4000-8000-000000000007", TRANSFER, day2, "11:00", 4, 3),
    )

    private fun slot(
        id: String, serviceId: String, date: LocalDate,
        time: String, capacity: Int, remaining: Int,
    ): ServiceSlotDemoModel {
        val startsAt = date.atTime(LocalTime.parse(time))
            .atZone(zone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        return ServiceSlotDemoModel(id, serviceId, startsAt, capacity, remaining)
    }
}
