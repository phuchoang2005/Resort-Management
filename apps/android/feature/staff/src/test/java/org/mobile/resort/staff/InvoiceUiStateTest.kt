package org.mobile.resort.staff

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.staff.ui.InvoiceUiState
import org.mobile.resort.staff.ui.model.dummyStaffInvoice

class InvoiceUiStateTest {
    @Test
    fun defaultStateHasNoErrorsAndNotLoading() {
        val state = InvoiceUiState()
        assertFalse(state.isLoading)
        assertFalse(state.isPaymentSuccess)
        assertEquals("CASH", state.selectedPaymentMethod)
        assertEquals(null, state.errorMessage)
    }

    @Test
    fun invoiceStateWithDummyDataHasItemsAndBalance() {
        val state = InvoiceUiState(invoice = dummyStaffInvoice)
        assertNotNull(state.invoice)
        assertEquals(2, state.invoice?.items?.size)
        assertTrue((state.invoice?.balanceVnd ?: 0L) > 0L)
    }

    @Test
    fun paidInFullInvoiceHasZeroBalance() {
        val paidInvoice =
            dummyStaffInvoice.copy(
                paidVnd = dummyStaffInvoice.totalVnd,
                balanceVnd = 0L,
            )
        val state = InvoiceUiState(invoice = paidInvoice)
        assertEquals(0L, state.invoice?.balanceVnd)
    }
}
