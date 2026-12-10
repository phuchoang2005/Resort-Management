package org.mobile.resort.booking.data

import java.time.LocalDate
import kotlinx.coroutines.flow.Flow
import org.mobile.resort.booking.model.AvailableRoom
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.booking.model.Invoice

interface BookingRepository {
    suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int): Result<List<AvailableRoom>>

    suspend fun createBooking(roomId: String, checkIn: LocalDate, checkOut: LocalDate, guests: Int): Result<BookingSummary>

    suspend fun getMyBookings(): Result<List<BookingSummary>>

    fun observeMyBookings(): Flow<List<BookingSummary>>

    suspend fun refreshMyBookings(): Result<Unit>

    suspend fun getBooking(id: String): Result<BookingSummary>

    suspend fun cancelBooking(id: String): Result<BookingSummary>

    suspend fun getInvoice(bookingId: String): Result<Invoice>
}

class RoomUnavailableException : Exception("Phòng không còn trống trong khoảng ngày đã chọn")

class InvalidBookingStateException : Exception("Đơn này không thể hủy")

class InvoiceNotReadyException : Exception("Hóa đơn sẽ có sau khi nhận phòng")
