package org.mobile.resort.services.ui

import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.mobile.resort.services.data.formatCustomServiceTime

class CustomServiceRequestInputTest {
    private val valid =
        CustomServiceRequestsUiState(
            description = " Tiệc BBQ ",
            preferredDate = LocalDate.of(2099, 1, 15),
            preferredTime = LocalTime.of(15, 30),
            participants = "2",
        )

    @Test
    fun sendsPickedTimeWithVietnamOffset() {
        assertEquals(CustomServiceRequestInput("Tiệc BBQ", "2099-01-15T15:30:00+07:00", 2), valid.toInput(true))
    }

    @Test
    fun rejectsInvalidInput() {
        assertThrows(IllegalArgumentException::class.java) { valid.toInput(false) }
        assertThrows(IllegalArgumentException::class.java) { valid.copy(participants = "0").toInput(true) }
        assertThrows(IllegalArgumentException::class.java) {
            valid.copy(preferredDate = LocalDate.of(2020, 1, 1)).toInput(true)
        }
    }

    @Test
    fun showsServerTimeInVietnamZone() {
        assertEquals("16/01/2099 01:00", formatCustomServiceTime("2099-01-15T18:00:00.000Z"))
    }
}
