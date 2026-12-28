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
import org.junit.Before
import org.junit.Test
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.ui.StaffCustomServicesViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class StaffCustomServicesViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun submitOffer_requiresCapacityConfirmationAndTransitionsToOffered() =
        runTest(dispatcher) {
            val repository = DefaultStaffRepository()
            val viewModel = StaffCustomServicesViewModel(repository)
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.isLoading)

            val pending = viewModel.uiState.value.items.first { it.status == CustomServiceStatus.PENDING_REVIEW }
            viewModel.openOfferDialog(pending)
            viewModel.updateOfferPrice("2500000")
            // Chưa xác nhận năng lực -> chặn gửi
            viewModel.confirmOffer()
            advanceUntilIdle()
            assertNotNull(viewModel.uiState.value.errorMessage)
            assertEquals(
                CustomServiceStatus.PENDING_REVIEW,
                repository.customServiceRequests.value.first { it.id == pending.id }.status,
            )

            viewModel.updateCapacityConfirmed(true)
            viewModel.updateOfferStartsAt("2099-01-15T18:00:00+07:00")
            viewModel.updateOfferExpiresAt("2099-01-15T12:00:00+07:00")
            viewModel.confirmOffer()
            advanceUntilIdle()

            val updated = repository.customServiceRequests.value.first { it.id == pending.id }
            assertEquals(CustomServiceStatus.OFFERED, updated.status)
            assertEquals(2500000L, updated.offer?.priceVnd)
            assertNull(viewModel.uiState.value.dialogMode)
            assertNotNull(viewModel.uiState.value.successMessage)
        }

    @Test
    fun declineRequest_requiresReasonAndTransitionsToDeclined() =
        runTest(dispatcher) {
            val repository = DefaultStaffRepository()
            val viewModel = StaffCustomServicesViewModel(repository)
            advanceUntilIdle()

            val offered = viewModel.uiState.value.items.first { it.status == CustomServiceStatus.OFFERED }
            viewModel.openDeclineDialog(offered)
            viewModel.confirmDecline()
            advanceUntilIdle()
            assertNotNull(viewModel.uiState.value.errorMessage)

            viewModel.updateDeclineReason("Đã hết nhân sự phụ trách")
            viewModel.confirmDecline()
            advanceUntilIdle()

            val updated = repository.customServiceRequests.value.first { it.id == offered.id }
            assertEquals(CustomServiceStatus.DECLINED, updated.status)
            assertEquals("Đã hết nhân sự phụ trách", updated.declineReason)
            assertNull(viewModel.uiState.value.dialogMode)
        }
}
