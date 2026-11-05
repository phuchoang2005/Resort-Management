package org.mobile.resort.booking.data

import java.time.LocalDate
import org.mobile.resort.booking.model.AvailableRoom

interface BookingRepository {
    suspend fun searchAvailable(checkIn: LocalDate, checkOut: LocalDate, guests: Int): Result<List<AvailableRoom>>
}
