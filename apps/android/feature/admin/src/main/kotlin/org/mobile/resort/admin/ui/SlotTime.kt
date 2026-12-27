package org.mobile.resort.admin.ui

import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

private val resortZone = ZoneId.of("Asia/Ho_Chi_Minh")
private val slotFormat = DateTimeFormatter.ofPattern("dd/MM/uuuu HH:mm").withResolverStyle(ResolverStyle.STRICT)

internal fun displaySlotTime(value: String): String =
    OffsetDateTime.parse(value).atZoneSameInstant(resortZone).format(slotFormat)

internal fun parseSlotTime(value: String): String? = try {
    LocalDateTime.parse(value.trim(), slotFormat).atZone(resortZone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
} catch (_: DateTimeParseException) {
    null
}
