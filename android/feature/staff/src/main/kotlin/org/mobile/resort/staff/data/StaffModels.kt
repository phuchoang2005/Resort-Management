package org.mobile.resort.staff.data

import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.core.model.ServiceBookingStatus

data class StaffBookingItem(
    val id: String,
    val code: String,
    val guestName: String,
    val roomNumber: String,
    val checkInDate: String,
    val checkOutDate: String,
    val guests: Int,
    val status: BookingStatus,
    val totalAmountVnd: Long
)

data class StaffRoomItem(
    val id: String,
    val number: String,
    val roomTypeName: String,
    val capacity: Int,
    val status: RoomStatus
)

data class StaffInvoiceLineItem(
    val id: String,
    val type: String, // "ROOM" or "SERVICE"
    val description: String,
    val amountVnd: Long
)

data class StaffInvoiceItem(
    val bookingId: String,
    val bookingCode: String,
    val guestName: String,
    val roomNumber: String,
    val totalVnd: Long,
    val paidVnd: Long,
    val balanceVnd: Long,
    val items: List<StaffInvoiceLineItem>
)

data class StaffServiceBookingItem(
    val id: String,
    val serviceName: String,
    val guestName: String,
    val roomNumber: String,
    val startsAt: String,
    val priceVnd: Long,
    val status: ServiceBookingStatus
)

data class StaffRequestItem(
    val id: String,
    val bookingId: String,
    val roomNumber: String,
    val type: String, // "HOUSEKEEPING", "AMENITY", "MAINTENANCE", "OTHER"
    val source: String, // "GUEST", "CHECKOUT"
    val description: String,
    val status: RequestStatus,
    val assignedToName: String?,
    val createdAt: String
)
