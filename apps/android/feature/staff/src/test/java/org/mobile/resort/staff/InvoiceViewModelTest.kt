package org.mobile.resort.staff

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.ui.InvoiceViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class InvoiceViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun load_populatesUnpaidInvoice() =
        runTest(dispatcher) {
            val viewModel = InvoiceViewModel("b-002", DefaultStaffRepository())
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertFalse(state.isLoading)
            assertNull(state.errorMessage)
            assertEquals("BK-0002", state.invoice?.bookingCode)
            assertEquals(2400000L, state.invoice?.balanceVnd)
        }

    @Test
    fun selectMethodAndRecordPayment_clearsBalanceAndSetsSuccess() =
        runTest(dispatcher) {
            val viewModel = InvoiceViewModel("b-002", DefaultStaffRepository())
            advanceUntilIdle()

            viewModel.selectPaymentMethod("TRANSFER")
            assertEquals("TRANSFER", viewModel.uiState.value.selectedPaymentMethod)

            viewModel.recordPayment()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state.isPaymentSuccess)
            assertEquals(0L, state.invoice?.balanceVnd)
            assertEquals(2400000L, state.invoice?.paidVnd)

            viewModel.dismissPaymentSuccess()
            assertFalse(viewModel.uiState.value.isPaymentSuccess)
        }

    @Test
    fun load_unknownBookingSetsErrorMessage() =
        runTest(dispatcher) {
            val viewModel = InvoiceViewModel("unknown", DefaultStaffRepository())
            advanceUntilIdle()

            assertNull(viewModel.uiState.value.invoice)
            assertNotNull(viewModel.uiState.value.errorMessage)
        }
}
