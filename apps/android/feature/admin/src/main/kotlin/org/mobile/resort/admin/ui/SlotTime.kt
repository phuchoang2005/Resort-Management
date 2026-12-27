package org.mobile.resort.admin.ui

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val resortZone = ZoneId.of("Asia/Ho_Chi_Minh")
private val slotFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

internal fun slotLocalTime(value: String): LocalDateTime =
    OffsetDateTime.parse(value).atZoneSameInstant(resortZone).toLocalDateTime()

internal fun displaySlotTime(value: String): String = slotLocalTime(value).format(slotFormat)

internal fun slotTimestamp(date: LocalDate, time: LocalTime): String =
    date.atTime(time).atZone(resortZone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
