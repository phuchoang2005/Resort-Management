package org.mobile.resort.booking.data

import java.time.LocalDate
import kotlinx.serialization.Serializable
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.RoomType
import org.mobile.resort.core.model.BookingStatus

@Serializable
data class ItemsDto<T>(val items: List<T>)

@Serializable
data class AvailableRoomTypeDto(val id: String, val name: String, val capacity: Int)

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

fun AvailableRoomDto.toModel() = AvailableRoom(
    id = id,
    number = number,
    roomType = RoomType(roomType.id, roomType.name, roomType.capacity),
    nightlyPriceVnd = nightlyPriceVnd,
    totalVnd = totalVnd,
    checkIn = LocalDate.parse(checkIn),
    checkOut = LocalDate.parse(checkOut),
)

fun BookingDto.toModel() = BookingSummary(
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
