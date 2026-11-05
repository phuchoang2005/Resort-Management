package org.mobile.resort.booking.model

import java.time.LocalDate
import org.mobile.resort.core.model.BookingStatus

data class BookingSummary(
    val id: String,
    val code: String,
    val guestId: String,
    val roomId: String,
    val checkIn: LocalDate,
    val checkOut: LocalDate,
    val guests: Int,
    val status: BookingStatus,
    val nightlyPriceSnapshotVnd: Long,
    val totalAmountVnd: Long,
)
