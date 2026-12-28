package org.mobile.resort.staff

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.data.DefaultStaffRepository

class DefaultStaffRepositoryTest {

    @Test
    fun checkIn_updatesBookingToCheckedInAndRoomToOccupied() = runTest {
        val repo = DefaultStaffRepository()

        val result = repo.checkIn("b-001")

        assertTrue(result.isSuccess)
        assertEquals(BookingStatus.CHECKED_IN, repo.findBooking("b-001")?.status)
        assertEquals(RoomStatus.OCCUPIED, repo.findRoomByNumber("101")?.status)
    }

    @Test
    fun checkIn_failsWhenBookingAlreadyCheckedInOrRoomNotAvailable() = runTest {
        val repo = DefaultStaffRepository()

        val alreadyCheckedIn = repo.checkIn("b-002")
        assertTrue(alreadyCheckedIn.isFailure)

        assertTrue(repo.changeRoomStatus("r-101", RoomStatus.MAINTENANCE).isSuccess)
        val maintenanceRoom = repo.checkIn("b-001")
        assertTrue(maintenanceRoom.isFailure)
    }

    @Test
    fun checkOut_blockedWhenUnpaidOrPendingServicesExist() = runTest {
        val repo = DefaultStaffRepository()

        // b-002 chưa thanh toán đủ và còn 2 dịch vụ BOOKED
        assertTrue(repo.checkOut("b-002").isFailure)

        // Thanh toán đủ nhưng vẫn còn dịch vụ BOOKED -> vẫn chặn check-out
        assertTrue(repo.recordPayment("b-002", "CASH").isSuccess)
        assertEquals(0L, repo.loadInvoice("b-002").getOrThrow().balanceVnd)
        assertTrue(repo.checkOut("b-002").isFailure)

        // Hoàn thành cả 2 dịch vụ phòng 102 -> check-out thành công
        assertTrue(repo.completeService("srv-001").isSuccess)
        assertTrue(repo.completeService("srv-002").isSuccess)
        val checkOutResult = repo.checkOut("b-002")

        assertTrue(checkOutResult.isSuccess)
        assertEquals(BookingStatus.CHECKED_OUT, repo.findBooking("b-002")?.status)
        assertEquals(RoomStatus.DIRTY, repo.findRoomByNumber("102")?.status)
        assertTrue(repo.requests.value.any { it.roomNumber == "102" && it.status == RequestStatus.NEW })
    }

    @Test
    fun cleaningRequest_claimAndCompleteMovesDirtyRoomToAvailable() = runTest {
        val repo = DefaultStaffRepository()

        assertTrue(repo.claimRequest("req-001", "Trung").isSuccess)
        assertEquals(RequestStatus.IN_PROGRESS, repo.requests.value.first { it.id == "req-001" }.status)
        // Không cho claim lại lần 2
        assertTrue(repo.claimRequest("req-001", "Lan").isFailure)

        assertTrue(repo.completeRequest("req-001").isSuccess)
        assertEquals(RequestStatus.DONE, repo.requests.value.first { it.id == "req-001" }.status)
        assertEquals(RoomStatus.AVAILABLE, repo.findRoomByNumber("301")?.status)
    }

    @Test
    fun recordPayment_rejectsInvalidMethodAndDuplicatePayment() = runTest {
        val repo = DefaultStaffRepository()

        assertTrue(repo.recordPayment("b-001", "CRYPTO").isFailure)
        assertTrue(repo.recordPayment("b-001", "TRANSFER").isSuccess)
        assertTrue(repo.recordPayment("b-001", "CASH").isFailure)
    }

    @Test
    fun changeRoomStatus_enforcesValidTransitions() = runTest {
        val repo = DefaultStaffRepository()

        assertTrue(repo.changeRoomStatus("r-102", RoomStatus.AVAILABLE).isFailure)
        assertTrue(repo.changeRoomStatus("r-301", RoomStatus.AVAILABLE).isFailure)
        assertTrue(repo.changeRoomStatus("r-202", RoomStatus.AVAILABLE).isSuccess)
        assertEquals(RoomStatus.AVAILABLE, repo.findRoomByNumber("202")?.status)
        assertEquals(ServiceBookingStatus.BOOKED, repo.serviceBookings.value.first { it.id == "srv-001" }.status)
    }

    @Test
    fun customServiceRequest_offerAndDeclineEnforceStateRules() = runTest {
        val repo = DefaultStaffRepository()

        assertTrue(
            repo
                .submitCustomServiceOffer(
                    requestId = "csr-001",
                    description = "BBQ bãi biển trọn gói",
                    startsAt = "2026-10-20T18:30:00+07:00",
                    priceVnd = 2200000L,
                    expiresAt = "2026-10-20T12:00:00+07:00",
                )
                .isSuccess
        )
        assertEquals(CustomServiceStatus.OFFERED, repo.customServiceRequests.value.first { it.id == "csr-001" }.status)
        // Không gửi offer lần 2 cho yêu cầu đã OFFERED
        assertTrue(
            repo
                .submitCustomServiceOffer(
                    "csr-001",
                    "Khác",
                    "2026-10-20T19:00:00+07:00",
                    1000L,
                    "2026-10-20T12:00:00+07:00",
                )
                .isFailure
        )
        // Không từ chối yêu cầu đã ACCEPTED
        assertTrue(repo.declineCustomServiceRequest("csr-003", "Hết chỗ").isFailure)
        // Từ chối được yêu cầu đang OFFERED
        assertTrue(repo.declineCustomServiceRequest("csr-001", "Thời tiết xấu").isSuccess)
        assertEquals(CustomServiceStatus.DECLINED, repo.customServiceRequests.value.first { it.id == "csr-001" }.status)
    }
}
