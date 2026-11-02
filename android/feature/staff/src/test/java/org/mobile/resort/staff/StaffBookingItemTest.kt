package org.mobile.resort.staff

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.ui.model.dummyStaffBookings

class StaffBookingItemTest {
    @Test
    fun dummyBookingsAreNotEmpty() {
        assertNotNull(dummyStaffBookings)
        assertEquals(3, dummyStaffBookings.size)
    }

    @Test
    fun dummyBookingsContainExpectedStatuses() {
        val statuses = dummyStaffBookings.map { it.status }
        assertTrue(statuses.contains(BookingStatus.CONFIRMED))
        assertTrue(statuses.contains(BookingStatus.CHECKED_IN))
        assertTrue(statuses.contains(BookingStatus.CHECKED_OUT))
    }
}
