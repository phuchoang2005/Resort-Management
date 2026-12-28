package org.mobile.resort.staff.data

import kotlinx.coroutines.flow.StateFlow
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.ui.model.StaffBookingItem
import org.mobile.resort.staff.ui.model.StaffCheckOutItem
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem
import org.mobile.resort.staff.ui.model.StaffInvoiceItem
import org.mobile.resort.staff.ui.model.StaffRequestItem
import org.mobile.resort.staff.ui.model.StaffRoomItem
import org.mobile.resort.staff.ui.model.StaffServiceItem

/** Hợp đồng dữ liệu cho các luồng vận hành của nhân viên resort. */
interface StaffRepository {
    fun clear() {}

    val bookings: StateFlow<List<StaffBookingItem>>
    val rooms: StateFlow<List<StaffRoomItem>>
    val serviceBookings: StateFlow<List<StaffServiceItem>>
    val requests: StateFlow<List<StaffRequestItem>>
    val customServiceRequests: StateFlow<List<StaffCustomServiceItem>>

    suspend fun loadBookings(): Result<List<StaffBookingItem>>

    suspend fun loadRooms(): Result<List<StaffRoomItem>>

    suspend fun loadServiceBookings(): Result<List<StaffServiceItem>>

    suspend fun loadRequests(): Result<List<StaffRequestItem>>

    suspend fun loadCustomServiceRequests(status: CustomServiceStatus? = null): Result<List<StaffCustomServiceItem>>

    suspend fun loadInvoice(bookingId: String): Result<StaffInvoiceItem>

    suspend fun loadCheckOut(bookingId: String): Result<StaffCheckOutItem>

    fun findBooking(bookingId: String): StaffBookingItem?

    fun findRoomByNumber(roomNumber: String): StaffRoomItem?

    suspend fun checkIn(bookingId: String): Result<StaffBookingItem>

    suspend fun recordPayment(bookingId: String, method: String): Result<StaffInvoiceItem>

    suspend fun checkOut(bookingId: String): Result<StaffCheckOutItem>

    suspend fun completeService(serviceBookingId: String): Result<StaffServiceItem>

    suspend fun cancelService(serviceBookingId: String, reason: String): Result<StaffServiceItem>

    suspend fun claimRequest(requestId: String, staffName: String): Result<StaffRequestItem>

    suspend fun completeRequest(requestId: String, resolutionNote: String? = null): Result<StaffRequestItem>

    suspend fun declineRequest(requestId: String, reason: String): Result<StaffRequestItem>

    suspend fun submitCustomServiceOffer(
        requestId: String,
        description: String,
        startsAt: String,
        priceVnd: Long,
        expiresAt: String,
    ): Result<StaffCustomServiceItem>

    suspend fun declineCustomServiceRequest(requestId: String, reason: String): Result<StaffCustomServiceItem>

    suspend fun changeRoomStatus(roomId: String, newStatus: RoomStatus): Result<StaffRoomItem>
}
