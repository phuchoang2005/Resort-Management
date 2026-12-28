package org.mobile.resort.explore

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.model.BookingStatus

private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

internal fun formatDate(date: LocalDate): String = date.format(dateFormatter)

internal fun currentStay(bookings: List<BookingSummary>, today: LocalDate): BookingSummary? =
    bookings.filter { it.status == BookingStatus.CHECKED_IN }.minByOrNull { it.checkIn }
        ?: bookings.filter { it.status == BookingStatus.CONFIRMED && it.checkOut > today }.minByOrNull { it.checkIn }

internal fun shortCode(code: String): String = if (code.startsWith("BK-")) code.take(11) else code

internal fun categoryLabel(code: String): String =
    when (code) {
        "RECREATION" -> "Giải trí"
        "DINING" -> "Ẩm thực"
        "WELLNESS" -> "Thư giãn"
        "RECEPTION" -> "Lễ tân"
        else -> "Khác"
    }

internal fun filterPlaces(places: List<PlaceDto>, label: String?): List<PlaceDto> = places.filter {
    label == null || categoryLabel(it.category) == label
}
