package org.mobile.resort.booking.data

import java.time.LocalDate
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.database.booking.CachedBookingEntity
import org.mobile.resort.core.model.BookingStatus

fun BookingDto.toEntity() =
    CachedBookingEntity(
        id = id,
        code = code,
        guestId = guestId,
        roomId = roomId,
        checkIn = checkIn,
        checkOut = checkOut,
        guests = guests,
        status = status,
        nightlyPriceSnapshotVnd = nightlyPriceSnapshotVnd,
        totalAmountVnd = totalAmountVnd,
    )

fun CachedBookingEntity.toModel() =
    BookingSummary(
        id = id,
        code = code,
        guestId = guestId,
        roomId = roomId,
        checkIn = LocalDate.parse(checkIn),
        checkOut = LocalDate.parse(checkOut),
        guests = guests,
        status = BookingStatus.valueOf(status),
        nightlyPriceSnapshotVnd = nightlyPriceSnapshotVnd,
        totalAmountVnd = totalAmountVnd,
    )
