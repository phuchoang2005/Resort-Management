package org.mobile.resort.explore

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpStatusCode
import java.time.LocalDate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mobile.resort.booking.model.BookingSummary
import org.mobile.resort.core.R
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.ui.roomPhoto
import org.mobile.resort.core.util.formatVnd

class ExploreTest {
    private val today = LocalDate.of(2026, 12, 27)

    private fun booking(id: String, status: BookingStatus, checkIn: Long, checkOut: Long) =
        BookingSummary(
            id,
            "BK-$id",
            "guest",
            "room",
            today.plusDays(checkIn),
            today.plusDays(checkOut),
            2,
            status,
            0,
            0,
        )

    private fun api(body: String, status: HttpStatusCode = HttpStatusCode.OK) =
        ExploreApi(HttpClient(MockEngine { respond(body, status) })) { "http://test/api/v1" }

    @Test
    fun parsesAndFiltersPlaces() = runTest {
        val places =
            api(
                    """{"items":[
                {"id":"1","name":"Spa","category":"WELLNESS","description":"d","address":"a","openingHours":"h","latitude":10.3,"longitude":107.0,"active":true},
                {"id":"2","name":"Bến xe","category":"PARKING","description":"d","address":"a","openingHours":"h","latitude":null,"longitude":null,"active":true}
            ]}"""
                )
                .places()

        assertEquals(10.3, places.first().latitude)
        assertNull(places.last().latitude)
        assertEquals(places, filterPlaces(places, null))
        assertEquals(listOf("1"), filterPlaces(places, "Thư giãn").map { it.id })
        assertEquals(listOf("2"), filterPlaces(places, "Khác").map { it.id })
    }

    @Test
    fun surfacesServerError() = runTest {
        val api = api("""{"error":{"code":"INTERNAL","message":"Lỗi máy chủ"}}""", HttpStatusCode.InternalServerError)
        val error = runCatching { api.roomTypes() }.exceptionOrNull() as ApiException
        assertEquals("Lỗi máy chủ", error.message)
    }

    @Test
    fun prefersCheckedInThenNearestUpcomingStay() {
        val past = booking("past", BookingStatus.CONFIRMED, -3, 0)
        val later = booking("later", BookingStatus.CONFIRMED, 10, 12)
        val soon = booking("soon", BookingStatus.CONFIRMED, 2, 4)
        val cancelled = booking("cancelled", BookingStatus.CANCELLED, 1, 2)
        val staying = booking("staying", BookingStatus.CHECKED_IN, -1, 1)

        assertEquals(staying, currentStay(listOf(soon, staying), today))
        assertEquals(soon, currentStay(listOf(past, later, soon, cancelled), today))
        assertNull(currentStay(listOf(past, cancelled), today))
    }

    @Test
    fun formatsCardValues() {
        assertEquals("BK-1a2b3c4d", shortCode("BK-1a2b3c4d-0000-4000-8000-000000000000"))
        assertEquals("BK-0001", shortCode("BK-0001"))
        assertEquals("1.450.000 ₫", formatVnd(1_450_000))
        assertEquals(R.drawable.room_sea, roomPhoto("Superior Sea View"))
        assertEquals(R.drawable.room_garden, roomPhoto("Deluxe Garden"))
    }
}
