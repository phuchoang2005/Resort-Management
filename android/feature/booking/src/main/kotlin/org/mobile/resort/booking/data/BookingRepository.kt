package org.mobile.resort.booking.data

import java.time.LocalDate
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary

interface BookingRepository {
    suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int): Result<List<AvailableRoom>>

    suspend fun createBooking(roomId: String, checkIn: LocalDate, checkOut: LocalDate, guests: Int): Result<BookingSummary>

    suspend fun getMyBookings(): Result<List<BookingSummary>>

    suspend fun getBooking(id: String): Result<BookingSummary>

    suspend fun cancelBooking(id: String): Result<BookingSummary>
}

class RoomUnavailableException : Exception("Phòng không còn trống trong khoảng ngày đã chọn")

class InvalidBookingStateException : Exception("Đặt phòng này không thể hủy")
