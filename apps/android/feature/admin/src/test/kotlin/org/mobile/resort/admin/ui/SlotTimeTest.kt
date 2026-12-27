package org.mobile.resort.admin.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SlotTimeTest {
    @Test
    fun showsServerTimeInResortZone() = assertEquals("15/01/2027 09:00", displaySlotTime("2027-01-15T02:00:00Z"))

    @Test
    fun sendsResortTimeWithOffset() = assertEquals("2027-01-15T09:00:00+07:00", parseSlotTime(" 15/01/2027 09:00 "))

    @Test
    fun rejectsInvalidInput() {
        assertNull(parseSlotTime("31/02/2027 09:00"))
        assertNull(parseSlotTime("2027-01-15T09:00:00+07:00"))
    }
}
