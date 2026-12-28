package org.mobile.resort.booking

import java.time.LocalDate
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mobile.resort.booking.data.AvailableRoomDto
import org.mobile.resort.booking.data.BookingDto
import org.mobile.resort.booking.data.InvoiceDto
import org.mobile.resort.booking.data.ItemsDto
import org.mobile.resort.booking.data.toModel
import org.mobile.resort.booking.model.InvoiceItemType
import org.mobile.resort.core.model.BookingStatus

class BookingDtosTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun availableRoomsResponseMapsToModel() {
        val body =
            """{"items":[{"id":"r-1","number":"101","roomType":{"id":"rt-1","name":"Standard","capacity":2},
            "nightlyPriceVnd":900000,"totalVnd":1800000,"checkIn":"2026-12-20","checkOut":"2026-12-22"}]}"""

        val room = json.decodeFromString<ItemsDto<AvailableRoomDto>>(body).items.single().toModel()

        assertEquals("101", room.number)
        assertEquals("Standard", room.roomType.name)
        assertEquals(1_800_000L, room.totalVnd)
        assertEquals(LocalDate.of(2026, 12, 22), room.checkOut)
    }

    @Test
    fun bookingResponseMapsStatusAndDates() {
        val body =
            """{"id":"b-1","code":"BK-1","guestId":"g-1","roomId":"r-1","checkIn":"2026-12-20",
            "checkOut":"2026-12-22","guests":2,"status":"CANCELLED","nightlyPriceSnapshotVnd":900000,
            "totalAmountVnd":1800000,"room":{"id":"r-1","number":"101","status":"AVAILABLE"}}"""

        val booking = json.decodeFromString<BookingDto>(body).toModel()

        assertEquals(BookingStatus.CANCELLED, booking.status)
        assertEquals(LocalDate.of(2026, 12, 20), booking.checkIn)
        assertEquals(900_000L, booking.nightlyPriceSnapshotVnd)
    }

    @Test
    fun invoiceResponseKeepsInactiveItemsAndServerTotals() {
        val body =
            """{"bookingId":"b-1","items":[{"id":"i-1","type":"ROOM","referenceId":"b-1","amountVnd":1800000,
            "active":true},{"id":"i-2","type":"SERVICE","referenceId":"sb-1","amountVnd":300000,"active":false}],
            "totalVnd":1800000,"paidVnd":0,"balanceVnd":1800000}"""

        val invoice = json.decodeFromString<InvoiceDto>(body).toModel()

        assertEquals(listOf(InvoiceItemType.ROOM, InvoiceItemType.SERVICE), invoice.items.map { it.type })
        assertEquals(false, invoice.items[1].active)
        assertEquals(1_800_000L, invoice.totalVnd)
        assertEquals(1_800_000L, invoice.balanceVnd)
    }
}
