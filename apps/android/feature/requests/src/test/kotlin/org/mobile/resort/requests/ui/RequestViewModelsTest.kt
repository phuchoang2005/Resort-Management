package org.mobile.resort.requests.ui

import androidx.lifecycle.SavedStateHandle
import java.net.SocketTimeoutException
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RequestType
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.network.dto.CreateSupportRequestDto
import org.mobile.resort.core.network.dto.RequestHistoryDto
import org.mobile.resort.core.network.dto.SupportRequestDto
import org.mobile.resort.requests.data.RequestLoad
import org.mobile.resort.requests.data.RequestPlace
import org.mobile.resort.requests.data.RequestRepository
import org.mobile.resort.requests.data.StayingBooking

@OptIn(ExperimentalCoroutinesApi::class)
class RequestViewModelsTest {
    private val dispatcher = StandardTestDispatcher()
    private val repo = FakeRequests()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun keepsSelectedBookingOnRefreshAndShowsNoStayWhenListIsEmpty() =
        runTest(dispatcher) {
            val state = SavedStateHandle(mapOf("bookingId" to "other-stay"))
            val vm = MyRequestsViewModel(repo, state)
            assertTrue(vm.uiState.isLoading)
            advanceUntilIdle()
            assertEquals("other-stay", vm.uiState.booking?.id)
            repo.stays = repo.stays.reversed()
            vm.load()
            advanceUntilIdle()
            assertEquals("other-stay", vm.uiState.booking?.id)
            repo.stays = emptyList()
            vm.load()
            advanceUntilIdle()
            assertNull(vm.uiState.booking)
            assertTrue(vm.uiState.requests.isEmpty())
        }

    @Test
    fun resendsFrozenTransferWithSameKeyAfterTimeout() =
        runTest(dispatcher) {
            val vm =
                CreateRequestViewModel(
                    repo,
                    "other-stay",
                    RequestType.TRANSFER,
                    Clock.fixed(Instant.parse("2027-01-15T00:00:00Z"), ZoneOffset.UTC),
                ) {
                    "stable-key"
                }
            advanceUntilIdle()
            vm.updateDescription("  Đón ở spa  ")
            vm.updateTransfer(TransferDraft("spa", "food", "2027-01-15", "08:30", "2", "  Hai vali "))
            vm.submit()
            vm.submit()
            advanceUntilIdle()
            assertTrue(vm.uiState.retryPending)
            assertFalse(vm.uiState.canEdit)
            vm.updateDescription("Thay đổi")
            vm.submit()
            advanceUntilIdle()
            assertEquals(2, repo.sent.size)
            assertEquals(repo.sent.first(), repo.sent.last())
            val intent = repo.sent.last()
            assertEquals("other-stay", intent.first)
            assertEquals("stable-key", intent.second)
            assertEquals("Đón ở spa", intent.third.description)
            assertEquals("2027-01-15T08:30:00+07:00", intent.third.transfer?.requestedAt)
            assertEquals("Hai vali", intent.third.transfer?.luggageNote)
            assertEquals("request", vm.uiState.created?.id)
        }

    @Test
    fun restoresExactRouteAndReloadsAfterCancellationConflict() =
        runTest(dispatcher) {
            val missing = RequestDetailViewModel("stay", "unknown", "guest", repo)
            advanceUntilIdle()
            assertTrue(missing.uiState.notFound)
            assertNull(missing.uiState.request)
            val detail = RequestDetailViewModel("other-stay", "request", "guest", repo)
            advanceUntilIdle()
            assertEquals("other-stay", detail.uiState.request?.bookingId)
            assertTrue(detail.uiState.canCancel)
            detail.cancel()
            advanceUntilIdle()
            assertEquals(RequestStatus.IN_PROGRESS, detail.uiState.request?.status)
            assertFalse(detail.uiState.canCancel)
        }

    private class FakeRequests : RequestRepository {
        var stays = listOf(StayingBooking("stay", "BK1", "101"), StayingBooking("other-stay", "BK2", "102"))
        val sent = mutableListOf<Triple<String, String, CreateSupportRequestDto>>()
        private var status = RequestStatus.NEW

        override suspend fun stayingBookings() = stays

        override suspend fun places() = listOf(RequestPlace("spa", "Spa Sen"), RequestPlace("food", "Nhà hàng Biển"))

        override suspend fun requestsFor(bookingId: String) = RequestLoad(listOf(row(bookingId)))

        override suspend fun create(bookingId: String, key: String, body: CreateSupportRequestDto): SupportRequestDto {
            sent += Triple(bookingId, key, body)
            if (sent.size == 1) throw SocketTimeoutException("timeout")
            return row(bookingId).copy(type = body.type, transfer = body.transfer)
        }

        override suspend fun cancel(bookingId: String, id: String): SupportRequestDto {
            status = RequestStatus.IN_PROGRESS
            throw ApiException("INVALID_STATE", "Yêu cầu đã được tiếp nhận.")
        }

        private fun row(bookingId: String) =
            SupportRequestDto(
                "request",
                bookingId,
                "room",
                RequestType.AMENITY,
                RequestSource.GUEST,
                "Khăn",
                status,
                null,
                "2027-01-15T00:00:00Z",
                "2027-01-15T00:00:00Z",
                listOf(RequestHistoryDto("first", null, RequestStatus.NEW, "guest", "2027-01-15T00:00:00Z")),
            )
    }
}
