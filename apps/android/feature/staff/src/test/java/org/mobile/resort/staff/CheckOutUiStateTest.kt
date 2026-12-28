package org.mobile.resort.staff

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.staff.ui.CheckOutUiState
import org.mobile.resort.staff.ui.model.dummyReadyCheckOut
import org.mobile.resort.staff.ui.model.dummyUnpaidCheckOut

class CheckOutUiStateTest {

    @Test
    fun checkOutItem_isPaidInFull_calculatesCorrectly() {
        assertTrue(dummyReadyCheckOut.isPaidInFull)
        assertEquals(0L, dummyReadyCheckOut.balanceVnd)

        assertFalse(dummyUnpaidCheckOut.isPaidInFull)
        assertEquals(1200000L, dummyUnpaidCheckOut.balanceVnd)
    }

    @Test
    fun canConfirmCheckOut_requiresFullPaymentAndChecklist() {
        val unpaidState =
            CheckOutUiState(
                checkOutItem = dummyUnpaidCheckOut,
                keyCardReturned = true,
                roomInspected = true,
                minibarSettled = true,
            )
        assertFalse(unpaidState.canConfirmCheckOut)

        val missingChecklistState =
            CheckOutUiState(
                checkOutItem = dummyReadyCheckOut,
                keyCardReturned = true,
                roomInspected = false,
                minibarSettled = true,
            )
        assertFalse(missingChecklistState.canConfirmCheckOut)

        val pendingServicesState =
            CheckOutUiState(
                checkOutItem = dummyReadyCheckOut.copy(pendingServicesCount = 1),
                keyCardReturned = true,
                roomInspected = true,
                minibarSettled = true,
            )
        assertFalse(pendingServicesState.canConfirmCheckOut)

        val readyState =
            CheckOutUiState(
                checkOutItem = dummyReadyCheckOut,
                keyCardReturned = true,
                roomInspected = true,
                minibarSettled = true,
            )
        assertTrue(readyState.canConfirmCheckOut)
    }
}
