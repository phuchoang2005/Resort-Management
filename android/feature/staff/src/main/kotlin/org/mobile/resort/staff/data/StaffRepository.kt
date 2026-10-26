package org.mobile.resort.staff.data

import kotlinx.coroutines.flow.Flow
import org.mobile.resort.core.model.RoomStatus

interface StaffRepository {
    fun getBookings(): Flow<List<StaffBookingItem>>
    suspend fun checkIn(bookingId: String): Result<Unit>

    suspend fun getInvoice(bookingId: String): Result<StaffInvoiceItem>
    suspend fun recordPayment(bookingId: String, method: String): Result<Unit>
    suspend fun checkOut(bookingId: String): Result<Unit>

    fun getRooms(): Flow<List<StaffRoomItem>>
    suspend fun changeRoomStatus(roomId: String, status: RoomStatus): Result<Unit>

    fun getServiceBookings(): Flow<List<StaffServiceBookingItem>>
    suspend fun completeService(serviceBookingId: String): Result<Unit>

    fun getRequests(): Flow<List<StaffRequestItem>>
    suspend fun claimRequest(requestId: String, staffName: String): Result<Unit>
    suspend fun completeRequest(requestId: String): Result<Unit>

    // Tương thích với Class Diagram trong tài liệu 12-android-class.md
    fun loadBookings(): Flow<List<StaffBookingItem>> = getBookings()
    fun loadRooms(): Flow<List<StaffRoomItem>> = getRooms()
    fun loadServiceBookings(): Flow<List<StaffServiceBookingItem>> = getServiceBookings()
    fun loadRequests(): Flow<List<StaffRequestItem>> = getRequests()
    suspend fun loadInvoice(bookingId: String): Result<StaffInvoiceItem> = getInvoice(bookingId)
}
