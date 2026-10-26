package org.mobile.resort.staff

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.data.DefaultStaffRepository

class DefaultStaffRepositoryTest {

    private lateinit var repository: DefaultStaffRepository

    @Before
    fun setUp() {
        repository = DefaultStaffRepository()
    }

    @Test
    fun checkIn_success_whenBookingConfirmedAndRoomAvailable() = runBlocking {
        // b-001 is CONFIRMED and room 101 is AVAILABLE
        val result = repository.checkIn("b-001")
        assertTrue("Check-in should succeed", result.isSuccess)

        val bookings = repository.getBookings().first()
        val booking = bookings.find { it.id == "b-001" }
        assertNotNull(booking)
        assertEquals(BookingStatus.CHECKED_IN, booking!!.status)

        val rooms = repository.getRooms().first()
        val room = rooms.find { it.number == "101" }
        assertNotNull(room)
        assertEquals(RoomStatus.OCCUPIED, room!!.status)
    }

    @Test
    fun checkOut_blocks_whenBalanceIsNotZero() = runBlocking {
        // b-002 is CHECKED_IN with unpaid balance
        val invoiceResult = repository.getInvoice("b-002")
        assertTrue(invoiceResult.isSuccess)
        val invoice = invoiceResult.getOrThrow()
        assertTrue("Balance should be > 0", invoice.balanceVnd > 0)

        val checkOutResult = repository.checkOut("b-002")
        assertTrue("Check-out should fail due to unpaid balance", checkOutResult.isFailure)
        assertTrue(
            checkOutResult.exceptionOrNull()?.message?.contains("thanh toán") == true
        )
    }

    @Test
    fun checkOut_blocks_whenActiveServicesExist() = runBlocking {
        // Record payment to clear balance for b-002
        val payResult = repository.recordPayment("b-002", "CASH")
        assertTrue(payResult.isSuccess)

        // But b-002 has active services sb-001 and sb-002 in BOOKED status for room 201
        val checkOutResult = repository.checkOut("b-002")
        assertTrue("Check-out should fail due to active service", checkOutResult.isFailure)
        assertTrue(
            checkOutResult.exceptionOrNull()?.message?.contains("dịch vụ") == true
        )
    }

    @Test
    fun checkOut_success_setsRoomDirty_andGeneratesHousekeepingRequest() = runBlocking {
        // Clear payment
        repository.recordPayment("b-002", "CASH")
        // Complete all active services for room 201
        repository.completeService("sb-001")
        repository.completeService("sb-002")

        // Now check-out should succeed
        val checkOutResult = repository.checkOut("b-002")
        assertTrue("Check-out should succeed now", checkOutResult.isSuccess)

        // Room 201 should become DIRTY
        val rooms = repository.getRooms().first()
        val room = rooms.find { it.number == "201" }
        assertNotNull(room)
        assertEquals(RoomStatus.DIRTY, room!!.status)

        // System should auto-create a checkout housekeeping request
        val requests = repository.getRequests().first()
        val housekeepingRequest = requests.find {
            it.roomNumber == "201" && it.source == "CHECKOUT" && it.type == "HOUSEKEEPING"
        }
        assertNotNull("Should create auto housekeeping request", housekeepingRequest)
        assertEquals(RequestStatus.NEW, housekeepingRequest!!.status)

        // Completing the housekeeping request should free the room to AVAILABLE
        val completeResult = repository.completeRequest(housekeepingRequest.id)
        assertTrue("Complete request should succeed", completeResult.isSuccess)

        val updatedRooms = repository.getRooms().first()
        val updatedRoom = updatedRooms.find { it.number == "201" }
        assertEquals(RoomStatus.AVAILABLE, updatedRoom!!.status)
    }
}
