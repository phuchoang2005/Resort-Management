package org.mobile.resort.booking.ui

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mobile.resort.core.util.formatVnd

class BookingFormatTest {
    @Test
    fun vndUsesDotThousandSeparator() {
        assertEquals("1.800.000 ₫", formatVnd(1_800_000))
        assertEquals("600.000 ₫", formatVnd(600_000))
        assertEquals("0 ₫", formatVnd(0))
    }

    @Test
    fun dateIsDayMonthYear() {
        assertEquals("02/11/2026", formatDate(LocalDate.of(2026, 11, 2)))
    }
}
