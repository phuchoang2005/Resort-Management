package org.mobile.resort.services.data

import java.time.LocalDate
import java.time.LocalTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val customServiceZone = ZoneId.of("Asia/Ho_Chi_Minh")
private val customServiceDisplay = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

fun defaultCustomServiceDate(): LocalDate = LocalDate.now(customServiceZone).plusDays(1)

internal fun toCustomServiceOffset(date: LocalDate, time: LocalTime): String =
    date.atTime(time).atZone(customServiceZone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

internal fun formatCustomServiceTime(value: String): String =
    OffsetDateTime.parse(value).atZoneSameInstant(customServiceZone).format(customServiceDisplay)
