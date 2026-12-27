package org.mobile.resort.admin.ui

import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class SlotTimeTest {
    @Test
    fun showsServerTimeInResortZone() = assertEquals("15/01/2027 09:00", displaySlotTime("2027-01-15T02:00:00Z"))

    @Test
    fun sendsResortTimeWithOffset() =
        assertEquals("2027-01-15T09:00:00+07:00", slotTimestamp(LocalDate.of(2027, 1, 15), LocalTime.of(9, 0)))
}
