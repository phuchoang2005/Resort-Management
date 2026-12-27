package org.mobile.resort.services.data

import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.format.ResolverStyle

private val customServiceZone = ZoneId.of("Asia/Ho_Chi_Minh")
private val customServiceInput = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm")
    .withResolverStyle(ResolverStyle.STRICT)

fun defaultCustomServiceTime(): String = LocalDateTime.now(customServiceZone)
    .plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0).format(customServiceInput)

internal fun toCustomServiceOffset(value: String): String? = try {
    LocalDateTime.parse(value, customServiceInput).atZone(customServiceZone)
        .toOffsetDateTime().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)
} catch (_: DateTimeParseException) { null }
