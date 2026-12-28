package org.mobile.resort.booking

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.MockRequestHandleScope
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.client.request.HttpResponseData
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.mobile.resort.booking.data.CreateBookingDto
import org.mobile.resort.booking.data.KtorBookingApi
import org.mobile.resort.core.network.ApiException

class KtorBookingApiTest {
    private val bookingJson =
        """{"id":"b-1","code":"BK-1","guestId":"g-1","roomId":"r-1","checkIn":"2026-12-20",
        "checkOut":"2026-12-22","guests":2,"status":"CONFIRMED","nightlyPriceSnapshotVnd":900000,"totalAmountVnd":1800000}"""
    private val requests = mutableListOf<HttpRequestData>()

    private fun api(
        token: String? = "token",
        baseUrl: () -> String = { "http://test/api/v1" },
        onUnauthorized: () -> Unit = {},
        handler: suspend MockRequestHandleScope.(HttpRequestData) -> HttpResponseData,
    ) =
        KtorBookingApi(
            client =
                HttpClient(
                    MockEngine { request ->
                        requests += request
                        handler(request)
                    }
                ),
            baseUrl = baseUrl,
            accessToken = { token },
            onUnauthorized = onUnauthorized,
        )

    private fun MockRequestHandleScope.json(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        respond(body, status, headersOf("Content-Type", "application/json"))

    @Test
    fun searchSendsDatesAndGuestsAsQuery() = runTest {
        val rooms = api {
            json("""{"items":[]}""")
        }
            .searchAvailable(LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22), 2)

        val url = requests.single().url
        assertEquals("/api/v1/rooms/available", url.encodedPath)
        assertEquals("2026-12-20", url.parameters["checkIn"])
        assertEquals("2", url.parameters["guests"])
        assertTrue(rooms.isEmpty())
    }

    @Test
    fun requestUsesCurrentServerAddress() = runTest {
        var server = "http://old/api/v1"
        val api = api(baseUrl = { server }) { json("""{"items":[]}""") }
        server = "http://192.168.1.20:3000/api/v1"

        api.getMyBookings()

        assertEquals("192.168.1.20", requests.single().url.host)
    }

    @Test
    fun createBookingSendsTokenAndIdempotencyKey() = runTest {
        val booking = api {
            json(bookingJson, HttpStatusCode.Created)
        }
            .createBooking(CreateBookingDto("r-1", "2026-12-20", "2026-12-22", 2), "key-1")

        val headers = requests.single().headers
        assertEquals("Bearer token", headers["Authorization"])
        assertEquals("key-1", headers["Idempotency-Key"])
        assertEquals("BK-1", booking.code)
    }

    @Test
    fun conflictBecomesApiExceptionWithServerCode() = runTest {
        val body = """{"error":{"code":"ROOM_UNAVAILABLE","message":"Phòng không còn trống","details":{}}}"""
        try {
            api { json(body, HttpStatusCode.Conflict) }
                .createBooking(CreateBookingDto("r-1", "2026-12-20", "2026-12-22", 2), "key-1")
            fail("Expected ApiException")
        } catch (e: ApiException) {
            assertEquals("ROOM_UNAVAILABLE", e.code)
        }
    }

    @Test
    fun invoiceIsReadForTheBookingWithToken() = runTest {
        val body = """{"bookingId":"b-1","items":[],"totalVnd":0,"paidVnd":0,"balanceVnd":0}"""

        val invoice = api { json(body) }.getInvoice("b-1")

        assertEquals("/api/v1/bookings/b-1/invoice", requests.single().url.encodedPath)
        assertEquals("Bearer token", requests.single().headers["Authorization"])
        assertEquals("b-1", invoice.bookingId)
    }

    @Test
    fun unauthorizedResponseNotifiesSession() = runTest {
        var loggedOut = false
        runCatching {
            api(onUnauthorized = { loggedOut = true }) { json("{}", HttpStatusCode.Unauthorized) }.getMyBookings()
        }

        assertTrue(loggedOut)
    }

    @Test
    fun missingTokenFailsWithoutCallingServer() = runTest {
        val result = runCatching { api(token = null) { json("""{"items":[]}""") }.getMyBookings() }

        assertEquals("UNAUTHENTICATED", (result.exceptionOrNull() as ApiException).code)
        assertTrue(requests.isEmpty())
    }
}
