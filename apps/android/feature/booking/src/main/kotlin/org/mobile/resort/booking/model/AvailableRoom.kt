package org.mobile.resort.booking.model

import java.time.LocalDate

data class RoomType(val id: String, val name: String, val capacity: Int, val photo: String? = null)

data class AvailableRoom(
    val id: String,
    val number: String,
    val roomType: RoomType,
    val nightlyPriceVnd: Long,
    val totalVnd: Long,
    val checkIn: LocalDate,
    val checkOut: LocalDate,
)
