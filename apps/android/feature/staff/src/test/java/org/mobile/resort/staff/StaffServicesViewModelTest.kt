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
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.data.StaffRepository
import org.mobile.resort.staff.ui.StaffServicesViewModel
import org.mobile.resort.staff.ui.model.StaffServiceItem

@OptIn(ExperimentalCoroutinesApi::class)
class StaffServicesViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun completeService_updatesSharedRepositoryAndFilter() =
        runTest(dispatcher) {
            val repository = DefaultStaffRepository()
            val viewModel = StaffServicesViewModel(repository)
            advanceUntilIdle()
            assertFalse(viewModel.uiState.value.isLoading)
            assertEquals(2, viewModel.uiState.value.bookedCount)

            viewModel.selectFilter(ServiceBookingStatus.BOOKED)
            val service = viewModel.uiState.value.filteredServices.first()
            viewModel.requestComplete(service)
            assertNotNull(viewModel.uiState.value.selectedServiceForAction)
            viewModel.confirmComplete()
            advanceUntilIdle()

            assertEquals(
                ServiceBookingStatus.DONE,
                repository.serviceBookings.value.first { it.id == service.id }.status,
            )
            assertEquals(1, viewModel.uiState.value.filteredServices.size)
            assertNull(viewModel.uiState.value.selectedServiceForAction)
            assertNotNull(viewModel.uiState.value.successMessage)
        }

    @Test
    fun failedCompletion_showsErrorAndKeepsServiceBooked() =
        runTest(dispatcher) {
            val base = DefaultStaffRepository()
            val repository =
                object : StaffRepository by base {
                    override suspend fun completeService(serviceBookingId: String): Result<StaffServiceItem> =
                        Result.failure(IllegalStateException("Dịch vụ đã bắt đầu"))
                }
            val viewModel = StaffServicesViewModel(repository)
            advanceUntilIdle()
            viewModel.requestComplete(viewModel.uiState.value.services.first())
            viewModel.confirmComplete()
            advanceUntilIdle()

            assertEquals("Dịch vụ đã bắt đầu", viewModel.uiState.value.errorMessage)
            assertNull(viewModel.uiState.value.selectedServiceForAction)
            assertEquals(ServiceBookingStatus.BOOKED, base.serviceBookings.value.first().status)
        }
}
