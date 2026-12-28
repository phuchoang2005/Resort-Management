package org.mobile.resort.requests.data

import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.serialization.Serializable
import org.mobile.resort.core.network.dto.SupportRequestDto

data class StayingBooking(val id: String, val code: String, val roomNumber: String?) {
    val label: String
        get() = roomNumber?.let { "$code · Phòng $it" } ?: code
}

@Serializable data class RequestPlace(val id: String, val name: String, val active: Boolean = true)

data class RequestLoad(val items: List<SupportRequestDto>, val fromCache: Boolean = false)

class RequestValidationException(message: String) : IllegalArgumentException(message)

internal val resortZone = ZoneId.of("Asia/Ho_Chi_Minh")
internal val requestDateFormat = DateTimeFormatter.ofPattern("HH:mm · dd/MM/yyyy")

internal fun displayResortTime(value: String): String = runCatching {
    OffsetDateTime.parse(value).atZoneSameInstant(resortZone).format(requestDateFormat)
}
    .getOrDefault(value)
