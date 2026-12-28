package org.mobile.resort.booking.data

import java.time.LocalDate
import kotlinx.serialization.Serializable
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.Invoice
import org.mobile.resort.booking.model.InvoiceItem
import org.mobile.resort.booking.model.InvoiceItemType
import org.mobile.resort.booking.model.RoomType
import org.mobile.resort.core.model.BookingStatus

@Serializable data class ItemsDto<T>(val items: List<T>)

@Serializable
data class AvailableRoomTypeDto(val id: String, val name: String, val capacity: Int, val photo: String? = null)

@Serializable
data class AvailableRoomDto(
    val id: String,
    val number: String,
    val roomType: AvailableRoomTypeDto,
    val nightlyPriceVnd: Long,
    val totalVnd: Long,
    val checkIn: String,
    val checkOut: String,
)

@Serializable
data class BookingDto(
    val id: String,
    val code: String,
    val guestId: String,
    val roomId: String,
    val checkIn: String,
    val checkOut: String,
    val guests: Int,
    val status: String,
    val nightlyPriceSnapshotVnd: Long,
    val totalAmountVnd: Long,
)

@Serializable
data class CreateBookingDto(val roomId: String, val checkIn: String, val checkOut: String, val guests: Int)

@Serializable
data class InvoiceItemDto(
    val id: String,
    val type: String,
    val referenceId: String,
    val amountVnd: Long,
    val active: Boolean,
)

@Serializable
data class InvoiceDto(
    val bookingId: String,
    val items: List<InvoiceItemDto>,
    val totalVnd: Long,
    val paidVnd: Long,
    val balanceVnd: Long,
)

fun AvailableRoomDto.toModel() =
    AvailableRoom(
        id = id,
        number = number,
        roomType = RoomType(roomType.id, roomType.name, roomType.capacity, roomType.photo),
        nightlyPriceVnd = nightlyPriceVnd,
        totalVnd = totalVnd,
        checkIn = LocalDate.parse(checkIn),
        checkOut = LocalDate.parse(checkOut),
    )

fun BookingDto.toModel() =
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

fun InvoiceDto.toModel() =
    Invoice(
        bookingId = bookingId,
        items =
            items.map { InvoiceItem(it.id, InvoiceItemType.valueOf(it.type), it.referenceId, it.amountVnd, it.active) },
        totalVnd = totalVnd,
        paidVnd = paidVnd,
        balanceVnd = balanceVnd,
    )
