package org.mobile.resort.booking.ui

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class BookingFormatTest {
    @Test
    fun vndUsesDotThousandSeparator() {
        assertEquals("1.800.000 đ", formatVnd(1_800_000))
        assertEquals("600.000 đ", formatVnd(600_000))
        assertEquals("0 đ", formatVnd(0))
    }

    @Test
    fun dateIsDayMonthYear() {
        assertEquals("02/11/2026", formatDate(LocalDate.of(2026, 11, 2)))
    }
}
