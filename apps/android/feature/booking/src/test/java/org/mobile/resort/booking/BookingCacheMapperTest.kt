package org.mobile.resort.booking

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mobile.resort.booking.data.BookingDto
import org.mobile.resort.booking.data.toEntity
import org.mobile.resort.booking.data.toModel
import org.mobile.resort.core.model.BookingStatus

class BookingCacheMapperTest {
    private val dto =
        BookingDto(
            "b-1",
            "BK-1",
            "g-1",
            "r-1",
            "2026-12-20",
            "2026-12-22",
            2,
            "CHECKED_IN",
            900_000,
            1_800_000,
        )

    @Test
    fun cachedBookingReadsBackSameAsServerResponse() {
        assertEquals(dto.toModel(), dto.toEntity().toModel())
    }

    @Test
    fun entityKeepsServerValuesAsStored() {
        val entity = dto.toEntity()

        assertEquals("g-1", entity.guestId)
        assertEquals("2026-12-20", entity.checkIn)
        assertEquals("CHECKED_IN", entity.status)
        assertEquals(1_800_000L, entity.totalAmountVnd)
    }

    @Test
    fun cachedBookingMapsDatesAndStatus() {
        val booking = dto.toEntity().toModel()

        assertEquals(LocalDate.of(2026, 12, 22), booking.checkOut)
        assertEquals(BookingStatus.CHECKED_IN, booking.status)
    }
}
