package org.mobile.resort.staff.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.core.model.ServiceBookingStatus

class DefaultStaffRepository : StaffRepository {

    private val roomsState = MutableStateFlow(
        listOf(
            StaffRoomItem(id = "r-101", number = "101", roomTypeName = "Deluxe Ocean View", capacity = 2, status = RoomStatus.AVAILABLE),
            StaffRoomItem(id = "r-102", number = "102", roomTypeName = "Deluxe Ocean View", capacity = 2, status = RoomStatus.AVAILABLE),
            StaffRoomItem(id = "r-201", number = "201", roomTypeName = "Family Suite", capacity = 4, status = RoomStatus.OCCUPIED),
            StaffRoomItem(id = "r-202", number = "202", roomTypeName = "Family Suite", capacity = 4, status = RoomStatus.DIRTY),
            StaffRoomItem(id = "r-301", number = "301", roomTypeName = "Presidential Villa", capacity = 6, status = RoomStatus.MAINTENANCE)
        )
    )

    private val bookingsState = MutableStateFlow(
        listOf(
            StaffBookingItem(
                id = "b-001",
                code = "BK-0001",
                guestName = "Trần Văn An",
                roomNumber = "101",
                checkInDate = "2026-10-20",
                checkOutDate = "2026-10-22",
                guests = 2,
                status = BookingStatus.CONFIRMED,
                totalAmountVnd = 1800000L
            ),
            StaffBookingItem(
                id = "b-002",
                code = "BK-0002",
                guestName = "Lê Thị Bình",
                roomNumber = "201",
                checkInDate = "2026-10-18",
                checkOutDate = "2026-10-20",
                guests = 4,
                status = BookingStatus.CHECKED_IN,
                totalAmountVnd = 3600000L
            ),
            StaffBookingItem(
                id = "b-003",
                code = "BK-0003",
                guestName = "Phạm Hoàng Cường",
                roomNumber = "102",
                checkInDate = "2026-10-20",
                checkOutDate = "2026-10-23",
                guests = 2,
                status = BookingStatus.CONFIRMED,
                totalAmountVnd = 2700000L
            ),
            StaffBookingItem(
                id = "b-004",
                code = "BK-0004",
                guestName = "Đặng Thu Hà",
                roomNumber = "202",
                checkInDate = "2026-10-16",
                checkOutDate = "2026-10-19",
                guests = 3,
                status = BookingStatus.CHECKED_OUT,
                totalAmountVnd = 2400000L
            )
        )
    )

    private val invoicesState = MutableStateFlow(
        mutableMapOf(
            "b-002" to StaffInvoiceItem(
                bookingId = "b-002",
                bookingCode = "BK-0002",
                guestName = "Lê Thị Bình",
                roomNumber = "201",
                totalVnd = 4200000L,
                paidVnd = 0L,
                balanceVnd = 4200000L,
                items = listOf(
                    StaffInvoiceLineItem(id = "inv-1", type = "ROOM", description = "Tiền phòng Family Suite (2 đêm)", amountVnd = 3600000L),
                    StaffInvoiceLineItem(id = "inv-2", type = "SERVICE", description = "Spa Đá Nóng Hoàng Gia", amountVnd = 600000L)
                )
            )
        )
    )

    private val serviceBookingsState = MutableStateFlow(
        listOf(
            StaffServiceBookingItem(
                id = "sb-001",
                serviceName = "Spa Đá Nóng Hoàng Gia",
                guestName = "Lê Thị Bình",
                roomNumber = "201",
                startsAt = "14:00 - 2026-10-19",
                priceVnd = 600000L,
                status = ServiceBookingStatus.BOOKED
            ),
            StaffServiceBookingItem(
                id = "sb-002",
                serviceName = "Buffet BBQ Hải Sản Tối",
                guestName = "Lê Thị Bình",
                roomNumber = "201",
                startsAt = "18:30 - 2026-10-19",
                priceVnd = 1200000L,
                status = ServiceBookingStatus.BOOKED
            ),
            StaffServiceBookingItem(
                id = "sb-003",
                serviceName = "Tour Lặn Biển San Hô",
                guestName = "Đặng Thu Hà",
                roomNumber = "202",
                startsAt = "09:00 - 2026-10-18",
                priceVnd = 800000L,
                status = ServiceBookingStatus.DONE
            )
        )
    )

    private val requestsState = MutableStateFlow(
        listOf(
            StaffRequestItem(
                id = "req-001",
                bookingId = "b-002",
                roomNumber = "201",
                type = "AMENITY",
                source = "GUEST",
                description = "Xin thêm 2 khăn tắm lớn và 1 bộ bàn chải đánh răng",
                status = RequestStatus.NEW,
                assignedToName = null,
                createdAt = "10:15 - 2026-10-19"
            ),
            StaffRequestItem(
                id = "req-002",
                bookingId = "b-001",
                roomNumber = "101",
                type = "MAINTENANCE",
                source = "GUEST",
                description = "Điều hòa phòng ngủ kêu hơi to khi bật quạt gió mạnh",
                status = RequestStatus.IN_PROGRESS,
                assignedToName = "Trung (Staff)",
                createdAt = "08:30 - 2026-10-19"
            ),
            StaffRequestItem(
                id = "req-003",
                bookingId = "b-004",
                roomNumber = "202",
                type = "HOUSEKEEPING",
                source = "CHECKOUT",
                description = "Dọn dẹp và thay ga giường sau check-out phòng 202",
                status = RequestStatus.NEW,
                assignedToName = null,
                createdAt = "11:00 - 2026-10-19"
            )
        )
    )

    override fun getBookings(): Flow<List<StaffBookingItem>> = bookingsState.asStateFlow()

    override suspend fun checkIn(bookingId: String): Result<Unit> {
        val booking = bookingsState.value.find { it.id == bookingId }
            ?: return Result.failure(Exception("Không tìm thấy đặt phòng"))

        if (booking.status != BookingStatus.CONFIRMED) {
            return Result.failure(Exception("Chỉ có thể check-in đặt phòng đã xác nhận"))
        }

        val room = roomsState.value.find { it.number == booking.roomNumber }
        if (room != null && room.status != RoomStatus.AVAILABLE) {
            return Result.failure(Exception("Phòng ${room.number} hiện không khả dụng (${room.status})"))
        }

        // Cập nhật trạng thái đặt phòng sang CHECKED_IN
        bookingsState.update { list ->
            list.map { if (it.id == bookingId) it.copy(status = BookingStatus.CHECKED_IN) else it }
        }

        // Cập nhật trạng thái phòng sang OCCUPIED
        roomsState.update { list ->
            list.map { if (it.number == booking.roomNumber) it.copy(status = RoomStatus.OCCUPIED) else it }
        }

        // Tạo hóa đơn nếu chưa có
        if (!invoicesState.value.containsKey(bookingId)) {
            val newInvoice = StaffInvoiceItem(
                bookingId = bookingId,
                bookingCode = booking.code,
                guestName = booking.guestName,
                roomNumber = booking.roomNumber,
                totalVnd = booking.totalAmountVnd,
                paidVnd = 0L,
                balanceVnd = booking.totalAmountVnd,
                items = listOf(
                    StaffInvoiceLineItem(
                        id = "inv-${System.currentTimeMillis()}",
                        type = "ROOM",
                        description = "Tiền phòng ${booking.roomNumber} (${booking.checkInDate} -> ${booking.checkOutDate})",
                        amountVnd = booking.totalAmountVnd
                    )
                )
            )
            invoicesState.update { map ->
                val newMap = map.toMutableMap()
                newMap[bookingId] = newInvoice
                newMap
            }
        }

        return Result.success(Unit)
    }

    override suspend fun getInvoice(bookingId: String): Result<StaffInvoiceItem> {
        val invoice = invoicesState.value[bookingId]
        if (invoice != null) {
            return Result.success(invoice)
        }
        val booking = bookingsState.value.find { it.id == bookingId }
            ?: return Result.failure(Exception("Không tìm thấy đặt phòng"))

        val newInvoice = StaffInvoiceItem(
            bookingId = bookingId,
            bookingCode = booking.code,
            guestName = booking.guestName,
            roomNumber = booking.roomNumber,
            totalVnd = booking.totalAmountVnd,
            paidVnd = 0L,
            balanceVnd = booking.totalAmountVnd,
            items = listOf(
                StaffInvoiceLineItem(
                    id = "inv-${System.currentTimeMillis()}",
                    type = "ROOM",
                    description = "Tiền phòng ${booking.roomNumber}",
                    amountVnd = booking.totalAmountVnd
                )
            )
        )
        invoicesState.update { map ->
            val newMap = map.toMutableMap()
            newMap[bookingId] = newInvoice
            newMap
        }
        return Result.success(newInvoice)
    }

    override suspend fun recordPayment(bookingId: String, method: String): Result<Unit> {
        val invoice = invoicesState.value[bookingId]
            ?: return Result.failure(Exception("Không tìm thấy hóa đơn"))

        if (invoice.balanceVnd <= 0) {
            return Result.failure(Exception("Hóa đơn đã được thanh toán đủ"))
        }

        // Cập nhật đã thanh toán toàn bộ balance
        invoicesState.update { map ->
            val newMap = map.toMutableMap()
            newMap[bookingId] = invoice.copy(
                paidVnd = invoice.totalVnd,
                balanceVnd = 0L
            )
            newMap
        }
        return Result.success(Unit)
    }

    override suspend fun checkOut(bookingId: String): Result<Unit> {
        val booking = bookingsState.value.find { it.id == bookingId }
            ?: return Result.failure(Exception("Không tìm thấy đặt phòng"))

        val invoice = invoicesState.value[bookingId]
        if (invoice != null && invoice.balanceVnd > 0) {
            return Result.failure(Exception("Còn nợ ${invoice.balanceVnd} VND! Vui lòng thanh toán tại quầy trước khi check-out"))
        }

        // Kiểm tra dịch vụ chưa hoàn tất
        val hasPendingService = serviceBookingsState.value.any {
            it.roomNumber == booking.roomNumber && it.status == ServiceBookingStatus.BOOKED
        }
        if (hasPendingService) {
            return Result.failure(Exception("Vẫn còn dịch vụ chưa hoàn thành!"))
        }

        // Đổi trạng thái booking -> CHECKED_OUT
        bookingsState.update { list ->
            list.map { if (it.id == bookingId) it.copy(status = BookingStatus.CHECKED_OUT) else it }
        }

        // Đổi trạng thái room -> DIRTY
        roomsState.update { list ->
            list.map { if (it.number == booking.roomNumber) it.copy(status = RoomStatus.DIRTY) else it }
        }

        // Tự động sinh yêu cầu dọn phòng
        val newHousekeeping = StaffRequestItem(
            id = "req-${System.currentTimeMillis()}",
            bookingId = bookingId,
            roomNumber = booking.roomNumber,
            type = "HOUSEKEEPING",
            source = "CHECKOUT",
            description = "Dọn phòng sau check-out của khách ${booking.guestName}",
            status = RequestStatus.NEW,
            assignedToName = null,
            createdAt = "Vừa xong"
        )
        requestsState.update { listOf(newHousekeeping) + it }

        return Result.success(Unit)
    }

    override fun getRooms(): Flow<List<StaffRoomItem>> = roomsState.asStateFlow()

    override suspend fun changeRoomStatus(roomId: String, status: RoomStatus): Result<Unit> {
        val room = roomsState.value.find { it.id == roomId }
            ?: return Result.failure(Exception("Không tìm thấy phòng"))

        if (room.status == RoomStatus.DIRTY && status != RoomStatus.AVAILABLE) {
            return Result.failure(Exception("Phòng DIRTY phải thông qua hoàn tất dọn phòng"))
        }

        roomsState.update { list ->
            list.map { if (it.id == roomId) it.copy(status = status) else it }
        }
        return Result.success(Unit)
    }

    override fun getServiceBookings(): Flow<List<StaffServiceBookingItem>> = serviceBookingsState.asStateFlow()

    override suspend fun completeService(serviceBookingId: String): Result<Unit> {
        serviceBookingsState.update { list ->
            list.map { if (it.id == serviceBookingId) it.copy(status = ServiceBookingStatus.DONE) else it }
        }
        return Result.success(Unit)
    }

    override fun getRequests(): Flow<List<StaffRequestItem>> = requestsState.asStateFlow()

    override suspend fun claimRequest(requestId: String, staffName: String): Result<Unit> {
        val request = requestsState.value.find { it.id == requestId }
            ?: return Result.failure(Exception("Không tìm thấy yêu cầu"))

        if (request.status != RequestStatus.NEW) {
            return Result.failure(Exception("Yêu cầu này đã được tiếp nhận"))
        }

        requestsState.update { list ->
            list.map {
                if (it.id == requestId) it.copy(
                    status = RequestStatus.IN_PROGRESS,
                    assignedToName = staffName
                ) else it
            }
        }
        return Result.success(Unit)
    }

    override suspend fun completeRequest(requestId: String): Result<Unit> {
        val request = requestsState.value.find { it.id == requestId }
            ?: return Result.failure(Exception("Không tìm thấy yêu cầu"))

        requestsState.update { list ->
            list.map { if (it.id == requestId) it.copy(status = RequestStatus.DONE) else it }
        }

        // Nếu là yêu cầu dọn phòng sinh ra từ CHECKOUT -> chuyển phòng DIRTY sang AVAILABLE
        if (request.type == "HOUSEKEEPING" && request.source == "CHECKOUT") {
            roomsState.update { list ->
                list.map {
                    if (it.number == request.roomNumber && it.status == RoomStatus.DIRTY) {
                        it.copy(status = RoomStatus.AVAILABLE)
                    } else it
                }
            }
        }

        return Result.success(Unit)
    }
}
