package org.mobile.resort.staff

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.session.Session
import org.mobile.resort.core.session.SessionManager
import org.mobile.resort.staff.data.LiveStaffRepository

class LiveStaffRepositoryTest {
    private fun session() =
        SessionManager().apply { onLogin(Session("staff-id", "Trần Bình", Role.STAFF, "test-token")) }

    private val headers = headersOf(HttpHeaders.ContentType, "application/json")
    private val booking =
        """{"id":"booking-id","code":"BK-1","guestName":"An","roomNumber":"A101","checkIn":"2027-01-14","checkOut":"2027-01-16","guests":2,"status":"CHECKED_IN","totalAmountVnd":1800000}"""

    @Test
    fun acceptsContractBookingAndQueueShapesWithoutDisplayFields() = runTest {
        val engine = MockEngine { request ->
            val response =
                when (request.url.encodedPath) {
                    "/api/v1/staff/bookings" ->
                        """{"items":[{"id":"booking-id","code":"BK-1","guestId":"guest-id","roomId":"room-id","checkIn":"2027-01-14","checkOut":"2027-01-16","guests":2,"status":"CHECKED_IN","totalAmountVnd":1800000}]}"""
                    "/api/v1/staff/rooms" ->
                        """{"items":[{"id":"room-id","number":"A101","roomType":{"name":"Deluxe","capacity":2},"status":"OCCUPIED"}]}"""
                    "/api/v1/staff/service-bookings" ->
                        """{"items":[{"id":"service-id","bookingId":"booking-id","slotId":"slot-id","startsAt":"2027-01-15T09:00:00Z","priceSnapshotVnd":500000,"status":"BOOKED","participants":1,"specialInstructions":null}]}"""
                    "/api/v1/staff/requests" ->
                        """{"items":[{"id":"request-id","bookingId":"booking-id","roomId":"room-id","type":"AMENITY","source":"GUEST","description":"Khăn","status":"IN_PROGRESS","assignedTo":"staff-id","createdAt":"2027-01-15T09:00:00Z"}]}"""
                    else -> error("Unexpected path ${request.url.encodedPath}")
                }
            respond(response, headers = headers)
        }
        val repository = LiveStaffRepository(session(), HttpClient(engine), { "http://test/api/v1" })
        assertEquals("A101", repository.loadBookings().getOrThrow().single().roomNumber)
        assertEquals("A101", repository.loadServiceBookings().getOrThrow().single().roomNumber)
        assertEquals("Trần Bình", repository.loadRequests().getOrThrow().single().assignedStaff)
    }

    @Test
    fun mapsLiveQueuesIncludingGuestNotesAndRequestOwnership() = runTest {
        val engine = MockEngine { request ->
            val response =
                when (request.url.encodedPath) {
                    "/api/v1/staff/bookings" -> """{"items":[$booking]}"""
                    "/api/v1/staff/rooms" ->
                        """{"items":[{"id":"room-id","number":"A101","roomType":{"name":"Deluxe","capacity":2},"status":"OCCUPIED"}]}"""
                    "/api/v1/staff/service-bookings" ->
                        """{"items":[{"id":"service-id","bookingId":"booking-id","serviceName":"Spa","guestName":"An","roomNumber":"A101","startsAt":"2027-01-15T09:00:00Z","priceSnapshotVnd":500000,"status":"BOOKED","specialInstructions":"Không dùng dầu thơm"}]}"""
                    "/api/v1/staff/requests" ->
                        """{"items":[{"id":"request-id","type":"TRANSFER","source":"GUEST","status":"IN_PROGRESS","guestName":"An","roomNumber":"A101","description":"Đón tại sảnh","createdAt":"2027-01-15T09:00:00Z","assignedTo":"staff-id","assignedStaffName":"Trần Bình","transfer":{"requestedAt":"2027-01-15T10:00:00Z","passengers":2,"fromPlaceName":"Spa Sen","toPlaceName":"Nhà hàng Biển","luggageNote":"Hai vali"}}]}"""
                    else -> error("Unexpected path ${request.url.encodedPath}")
                }
            respond(response, headers = headers)
        }
        val repository = LiveStaffRepository(session(), HttpClient(engine), { "http://test/api/v1" })

        assertEquals("An", repository.loadBookings().getOrThrow().single().guestName)
        assertEquals("Deluxe", repository.loadRooms().getOrThrow().single().roomTypeName)
        assertEquals("Không dùng dầu thơm", repository.loadServiceBookings().getOrThrow().single().specialInstructions)
        val request = repository.loadRequests().getOrThrow().single()
        assertEquals(RequestStatus.IN_PROGRESS, request.status)
        assertEquals("staff-id", request.assignedStaffId)
        assertTrue(request.note.contains("2 khách"))
        assertTrue(request.note.contains("Spa Sen → Nhà hàng Biển"))
        assertTrue(request.note.contains("Hai vali"))
        repository.clear()
        assertTrue(repository.requests.value.isEmpty())
    }

    @Test
    fun paymentRetryUsesSameIdempotencyKeyAfterUncertainFailure() = runTest {
        val keys = mutableListOf<String>()
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/staff/bookings" -> respond("""{"items":[$booking]}""", headers = headers)
                "/api/v1/staff/bookings/booking-id/record-payment" -> {
                    keys += request.headers["Idempotency-Key"].orEmpty()
                    if (keys.size == 1)
                        respond(
                            """{"error":{"code":"HTTP_503","message":"Thử lại"}}""",
                            HttpStatusCode.ServiceUnavailable,
                            headers,
                        )
                    else
                        respond(
                            """{"bookingId":"booking-id","items":[],"totalVnd":1800000,"paidVnd":1800000,"balanceVnd":0}""",
                            headers = headers,
                        )
                }
                else -> error("Unexpected path ${request.url.encodedPath}")
            }
        }
        val repository = LiveStaffRepository(session(), HttpClient(engine), { "http://test/api/v1" })
        assertFalse(repository.recordPayment("booking-id", "CASH").isSuccess)
        assertEquals(0L, repository.recordPayment("booking-id", "CASH").getOrThrow().balanceVnd)
        assertEquals(2, keys.size)
        assertTrue(keys[0].isNotEmpty())
        assertEquals(keys[0], keys[1])
    }

    @Test
    fun conflictRefreshesQueueBeforeShowingError() = runTest {
        var loads = 0
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/staff/requests" -> {
                    if (request.url.parameters["status"] != null)
                        return@MockEngine respond("""{"items":[]}""", headers = headers)
                    loads++
                    val status = if (loads == 1) "NEW" else "IN_PROGRESS"
                    val assignedTo = if (loads == 1) "null" else "\"other-staff\""
                    val assignedName = if (loads == 1) "null" else "\"Nguyễn Linh\""
                    respond(
                        """{"items":[{"id":"request-id","type":"AMENITY","source":"GUEST","status":"$status","guestName":"An","roomNumber":"A101","description":"Khăn","createdAt":"2027-01-15T09:00:00Z","assignedTo":$assignedTo,"assignedStaffName":$assignedName}]}""",
                        headers = headers,
                    )
                }
                "/api/v1/staff/requests/request-id/claim" ->
                    respond(
                        """{"error":{"code":"REQUEST_ALREADY_CLAIMED","message":"Đã nhận"}}""",
                        HttpStatusCode.Conflict,
                        headers,
                    )
                else -> error("Unexpected path ${request.url.encodedPath}")
            }
        }
        val repository = LiveStaffRepository(session(), HttpClient(engine), { "http://test/api/v1" })
        assertEquals(RequestStatus.NEW, repository.loadRequests().getOrThrow().single().status)
        assertTrue(repository.claimRequest("request-id", "Trần Bình").isFailure)
        assertEquals(RequestStatus.IN_PROGRESS, repository.requests.value.single().status)
        assertNotNull(repository.requests.value.single().assignedStaff)
    }

    @Test
    fun customServiceOfferRetryUsesSameIdempotencyKey() = runTest {
        val keys = mutableListOf<String>()
        val engine = MockEngine { request ->
            when (request.url.encodedPath) {
                "/api/v1/staff/custom-service-requests" -> respond("""{"items":[]}""", headers = headers)
                "/api/v1/staff/custom-service-requests/csr-1/offer" -> {
                    keys += request.headers["Idempotency-Key"].orEmpty()
                    if (keys.size == 1) {
                        respond(
                            """{"error":{"code":"HTTP_503","message":"Thử lại"}}""",
                            HttpStatusCode.ServiceUnavailable,
                            headers,
                        )
                    } else {
                        respond(
                            """{"id":"csr-1","bookingId":"booking-id","serviceId":null,"description":"BBQ","preferredAt":"2027-01-15T18:00:00+07:00","participants":4,"status":"OFFERED","offer":{"description":"Set BBQ","startsAt":"2027-01-15T18:00:00+07:00","priceVnd":2000000,"expiresAt":"2027-01-15T12:00:00+07:00"},"declineReason":null,"serviceBookingId":null}""",
                            headers = headers,
                        )
                    }
                }
                else -> error("Unexpected path ${request.url.encodedPath}")
            }
        }
        val repository = LiveStaffRepository(session(), HttpClient(engine), { "http://test/api/v1" })
        assertTrue(
            repository
                .submitCustomServiceOffer(
                    "csr-1",
                    "Set BBQ",
                    "2027-01-15T18:00:00+07:00",
                    2000000L,
                    "2027-01-15T12:00:00+07:00",
                )
                .isFailure
        )
        val offered =
            repository
                .submitCustomServiceOffer(
                    "csr-1",
                    "Set BBQ",
                    "2027-01-15T18:00:00+07:00",
                    2000000L,
                    "2027-01-15T12:00:00+07:00",
                )
                .getOrThrow()
        assertEquals(CustomServiceStatus.OFFERED, offered.status)
        assertEquals(2000000L, offered.offer?.priceVnd)
        assertEquals(2, keys.size)
        assertTrue(keys[0].isNotEmpty())
        assertEquals(keys[0], keys[1])
    }
}
