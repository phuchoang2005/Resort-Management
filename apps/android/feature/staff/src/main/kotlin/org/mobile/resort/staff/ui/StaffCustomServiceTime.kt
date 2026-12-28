package org.mobile.resort.staff.ui

import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val vietnamZone = ZoneId.of("Asia/Ho_Chi_Minh")
private val displayFormat = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

internal fun parseVietnamTime(value: String): LocalDateTime? = runCatching {
    OffsetDateTime.parse(value).atZoneSameInstant(vietnamZone).toLocalDateTime()
}
    .getOrNull()

internal fun LocalDateTime.toVietnamIso(): String = atZone(vietnamZone).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

internal fun formatVietnamTime(value: String): String = parseVietnamTime(value)?.format(displayFormat) ?: value
