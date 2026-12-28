package org.mobile.resort.staff.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.ui.model.StaffBookingItem
import org.mobile.resort.staff.ui.model.StaffCheckOutItem
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem
import org.mobile.resort.staff.ui.model.StaffCustomServiceOffer
import org.mobile.resort.staff.ui.model.StaffInvoiceItem
import org.mobile.resort.staff.ui.model.StaffRequestItem
import org.mobile.resort.staff.ui.model.StaffRoomItem
import org.mobile.resort.staff.ui.model.StaffServiceItem

/** Triển khai in-memory cho [StaffRepository] ở Sprint 2 trước khi nối Ktor/Room. */
class DefaultStaffRepository : StaffRepository {
    private val _bookings = MutableStateFlow(StaffDemoFixtures.initialBookings())
    private val _rooms = MutableStateFlow(StaffDemoFixtures.initialRooms())
    private val _serviceBookings = MutableStateFlow(StaffDemoFixtures.initialServices())
    private val _requests = MutableStateFlow(StaffDemoFixtures.initialRequests())
    private val _customServiceRequests = MutableStateFlow(StaffDemoFixtures.initialCustomServiceRequests())
    private val invoices = StaffDemoFixtures.initialInvoices().toMutableMap()

    override val bookings: StateFlow<List<StaffBookingItem>> = _bookings.asStateFlow()
    override val rooms: StateFlow<List<StaffRoomItem>> = _rooms.asStateFlow()
    override val serviceBookings: StateFlow<List<StaffServiceItem>> = _serviceBookings.asStateFlow()
    override val requests: StateFlow<List<StaffRequestItem>> = _requests.asStateFlow()
    override val customServiceRequests: StateFlow<List<StaffCustomServiceItem>> = _customServiceRequests.asStateFlow()

    override suspend fun loadBookings(): Result<List<StaffBookingItem>> = Result.success(_bookings.value)

    override suspend fun loadRooms(): Result<List<StaffRoomItem>> = Result.success(_rooms.value)

    override suspend fun loadServiceBookings(): Result<List<StaffServiceItem>> = Result.success(_serviceBookings.value)

    override suspend fun loadRequests(): Result<List<StaffRequestItem>> = Result.success(_requests.value)

    override suspend fun loadCustomServiceRequests(status: CustomServiceStatus?): Result<List<StaffCustomServiceItem>> =
        Result.success(
            status?.let { target -> _customServiceRequests.value.filter { it.status == target } }
                ?: _customServiceRequests.value
        )

    override suspend fun loadInvoice(bookingId: String): Result<StaffInvoiceItem> = runCatching {
        invoices[bookingId] ?: throw IllegalArgumentException("Không tìm thấy hóa đơn cho booking $bookingId")
    }

    override suspend fun loadCheckOut(bookingId: String): Result<StaffCheckOutItem> = runCatching {
        val booking = findBooking(bookingId) ?: throw IllegalArgumentException("Không tìm thấy booking $bookingId")
        buildCheckOutItem(booking)
    }

    override fun findBooking(bookingId: String): StaffBookingItem? = _bookings.value.firstOrNull { it.id == bookingId }

    override fun findRoomByNumber(roomNumber: String): StaffRoomItem? =
        _rooms.value.firstOrNull { it.number == roomNumber }

    override suspend fun checkIn(bookingId: String): Result<StaffBookingItem> = runCatching {
        val booking = findBooking(bookingId) ?: throw IllegalArgumentException("Không tìm thấy booking $bookingId")
        check(booking.status == BookingStatus.CONFIRMED) { "Chỉ có thể check-in đặt phòng đang CONFIRMED" }
        val room =
            findRoomByNumber(booking.roomNumber)
                ?: throw IllegalStateException("Không tìm thấy phòng ${booking.roomNumber}")
        check(room.status == RoomStatus.AVAILABLE) { "Phòng ${room.number} chưa sẵn sàng (${room.status})" }

        val updatedBooking = booking.copy(status = BookingStatus.CHECKED_IN)
        _bookings.replaceWhere({ it.id == bookingId }) { updatedBooking }
        _rooms.replaceWhere({ it.id == room.id }) { it.copy(status = RoomStatus.OCCUPIED) }
        updatedBooking
    }

    override suspend fun recordPayment(bookingId: String, method: String): Result<StaffInvoiceItem> = runCatching {
        require(method == "CASH" || method == "TRANSFER") { "Phương thức thanh toán không hợp lệ: $method" }
        val invoice =
            invoices[bookingId] ?: throw IllegalArgumentException("Không tìm thấy hóa đơn cho booking $bookingId")
        check(invoice.balanceVnd > 0L) { "Hóa đơn đã được thanh toán đủ trước đó" }

        val paid = invoice.copy(paidVnd = invoice.totalVnd, balanceVnd = 0L)
        invoices[bookingId] = paid
        paid
    }

    override suspend fun checkOut(bookingId: String): Result<StaffCheckOutItem> = runCatching {
        val booking = findBooking(bookingId) ?: throw IllegalArgumentException("Không tìm thấy booking $bookingId")
        check(booking.status == BookingStatus.CHECKED_IN) { "Booking chưa check-in hoặc đã check-out" }
        val invoice = invoices[bookingId] ?: throw IllegalStateException("Không tìm thấy hóa đơn của booking")
        check(invoice.balanceVnd == 0L) { "Khách còn dư nợ ${invoice.balanceVnd} đ chưa thanh toán" }
        val pendingCount = pendingServicesForRoom(booking.roomNumber)
        check(pendingCount == 0) { "Còn $pendingCount dịch vụ chưa hoàn thành" }

        val updatedBooking = booking.copy(status = BookingStatus.CHECKED_OUT)
        _bookings.replaceWhere({ it.id == bookingId }) { updatedBooking }
        _rooms.replaceWhere({ it.number == booking.roomNumber }) { it.copy(status = RoomStatus.DIRTY) }
        ensureSingleCleaningRequest(booking)
        buildCheckOutItem(updatedBooking)
    }

    override suspend fun completeService(serviceBookingId: String): Result<StaffServiceItem> = runCatching {
        val item =
            _serviceBookings.value.firstOrNull { it.id == serviceBookingId }
                ?: throw IllegalArgumentException("Không tìm thấy dịch vụ $serviceBookingId")
        check(item.status == ServiceBookingStatus.BOOKED) { "Chỉ hoàn thành được dịch vụ đang BOOKED" }
        val updated = item.copy(status = ServiceBookingStatus.DONE)
        _serviceBookings.replaceWhere({ it.id == serviceBookingId }) { updated }
        updated
    }

    override suspend fun cancelService(serviceBookingId: String, reason: String): Result<StaffServiceItem> =
        runCatching {
            require(reason.isNotBlank()) { "Cần nhập lý do hủy dịch vụ" }
            val item =
                _serviceBookings.value.firstOrNull { it.id == serviceBookingId }
                    ?: throw IllegalArgumentException("Không tìm thấy dịch vụ $serviceBookingId")
            check(item.status == ServiceBookingStatus.BOOKED) { "Chỉ hủy được dịch vụ đang chờ" }
            val updated = item.copy(status = ServiceBookingStatus.CANCELLED)
            _serviceBookings.replaceWhere({ it.id == serviceBookingId }) { updated }
            updated
        }

    override suspend fun claimRequest(requestId: String, staffName: String): Result<StaffRequestItem> = runCatching {
        require(staffName.isNotBlank()) { "Tên nhân viên tiếp nhận không được trống" }
        val item =
            _requests.value.firstOrNull { it.id == requestId }
                ?: throw IllegalArgumentException("Không tìm thấy yêu cầu $requestId")
        check(item.status == RequestStatus.NEW) { "Yêu cầu đã được tiếp nhận hoặc xử lý" }
        val updated = item.copy(status = RequestStatus.IN_PROGRESS, assignedStaff = staffName)
        _requests.replaceWhere({ it.id == requestId }) { updated }
        updated
    }

    override suspend fun completeRequest(requestId: String, resolutionNote: String?): Result<StaffRequestItem> =
        runCatching {
            val item =
                _requests.value.firstOrNull { it.id == requestId }
                    ?: throw IllegalArgumentException("Không tìm thấy yêu cầu $requestId")
            check(item.status == RequestStatus.IN_PROGRESS) {
                "Yêu cầu phải ở trạng thái IN_PROGRESS trước khi hoàn tất"
            }
            val updated =
                item.copy(
                    status = RequestStatus.DONE,
                    resolutionNote = resolutionNote?.trim()?.takeIf { it.isNotEmpty() },
                )
            _requests.replaceWhere({ it.id == requestId }) { updated }
            if (item.title.startsWith(CLEANING_PREFIX, ignoreCase = true)) {
                _rooms.replaceWhere({ it.number == item.roomNumber && it.status == RoomStatus.DIRTY }) {
                    it.copy(status = RoomStatus.AVAILABLE)
                }
            }
            updated
        }

    override suspend fun declineRequest(requestId: String, reason: String): Result<StaffRequestItem> = runCatching {
        require(reason.isNotBlank()) { "Cần nhập lý do từ chối" }
        val item =
            _requests.value.firstOrNull { it.id == requestId }
                ?: throw IllegalArgumentException("Không tìm thấy yêu cầu $requestId")
        check(item.status == RequestStatus.NEW || item.status == RequestStatus.IN_PROGRESS) {
            "Không thể từ chối yêu cầu đã kết thúc"
        }
        check(!item.title.startsWith(CLEANING_PREFIX, ignoreCase = true)) {
            "Không thể từ chối yêu cầu dọn phòng sau check-out"
        }
        val updated = item.copy(status = RequestStatus.DECLINED)
        _requests.replaceWhere({ it.id == requestId }) { updated }
        updated
    }

    override suspend fun submitCustomServiceOffer(
        requestId: String,
        description: String,
        startsAt: String,
        priceVnd: Long,
        expiresAt: String,
    ): Result<StaffCustomServiceItem> = runCatching {
        val desc = description.trim()
        require(desc.isNotEmpty() && desc.length <= 500) { "Mô tả phương án phải từ 1 đến 500 ký tự" }
        require(priceVnd >= 0L) { "Giá trọn gói không được âm" }
        require(startsAt.isNotBlank()) { "Cần nhập thời gian bắt đầu" }
        require(expiresAt.isNotBlank()) { "Cần nhập hạn phản hồi" }
        val item =
            _customServiceRequests.value.firstOrNull { it.id == requestId }
                ?: throw IllegalArgumentException("Không tìm thấy yêu cầu dịch vụ riêng $requestId")
        check(item.status == CustomServiceStatus.PENDING_REVIEW) {
            "Chỉ gửi được phương án cho yêu cầu đang PENDING_REVIEW"
        }
        val updated =
            item.copy(
                status = CustomServiceStatus.OFFERED,
                offer = StaffCustomServiceOffer(desc, startsAt.trim(), priceVnd, expiresAt.trim()),
            )
        _customServiceRequests.replaceWhere({ it.id == requestId }) { updated }
        updated
    }

    override suspend fun declineCustomServiceRequest(
        requestId: String,
        reason: String,
    ): Result<StaffCustomServiceItem> = runCatching {
        val trimmed = reason.trim()
        require(trimmed.isNotEmpty() && trimmed.length <= 500) { "Lý do từ chối phải từ 1 đến 500 ký tự" }
        val item =
            _customServiceRequests.value.firstOrNull { it.id == requestId }
                ?: throw IllegalArgumentException("Không tìm thấy yêu cầu dịch vụ riêng $requestId")
        check(item.status == CustomServiceStatus.PENDING_REVIEW || item.status == CustomServiceStatus.OFFERED) {
            "Chỉ từ chối được yêu cầu đang PENDING_REVIEW hoặc OFFERED"
        }
        val updated = item.copy(status = CustomServiceStatus.DECLINED, declineReason = trimmed)
        _customServiceRequests.replaceWhere({ it.id == requestId }) { updated }
        updated
    }

    override suspend fun changeRoomStatus(roomId: String, newStatus: RoomStatus): Result<StaffRoomItem> = runCatching {
        val room =
            _rooms.value.firstOrNull { it.id == roomId }
                ?: throw IllegalArgumentException("Không tìm thấy phòng $roomId")
        check(isValidRoomTransition(room.status, newStatus)) {
            "Không thể chuyển trạng thái phòng từ ${room.status} sang $newStatus"
        }
        val updated = room.copy(status = newStatus)
        _rooms.replaceWhere({ it.id == roomId }) { updated }
        updated
    }

    private fun buildCheckOutItem(booking: StaffBookingItem): StaffCheckOutItem {
        val invoice = invoices[booking.id]
        val room = findRoomByNumber(booking.roomNumber)
        return StaffCheckOutItem(
            bookingId = booking.id,
            bookingCode = booking.code,
            guestName = booking.guestName,
            guestPhone = StaffDemoFixtures.guestPhoneFor(booking.id),
            roomNumber = booking.roomNumber,
            roomType = room?.roomTypeName ?: "Phòng tiêu chuẩn",
            checkInDate = booking.checkInDate,
            checkOutDate = booking.checkOutDate,
            totalVnd = invoice?.totalVnd ?: booking.totalAmountVnd,
            paidVnd = invoice?.paidVnd ?: 0L,
            pendingServicesCount = pendingServicesForRoom(booking.roomNumber),
        )
    }

    private fun pendingServicesForRoom(roomNumber: String): Int =
        _serviceBookings.value.count { it.roomNumber == roomNumber && it.status == ServiceBookingStatus.BOOKED }

    private fun ensureSingleCleaningRequest(booking: StaffBookingItem) {
        val hasOpenCleaning =
            _requests.value.any {
                it.roomNumber == booking.roomNumber &&
                    it.title.startsWith(CLEANING_PREFIX, ignoreCase = true) &&
                    (it.status == RequestStatus.NEW || it.status == RequestStatus.IN_PROGRESS)
            }
        if (hasOpenCleaning) return
        val newRequest =
            StaffRequestItem(
                id = "req-clean-${booking.roomNumber}",
                title = "$CLEANING_PREFIX ${booking.roomNumber} sau check-out",
                guestName = booking.guestName,
                roomNumber = booking.roomNumber,
                createdAt = "Vừa xong",
                note = "Tự động tạo khi hoàn tất check-out ${booking.code}",
                assignedStaff = null,
                status = RequestStatus.NEW,
            )
        _requests.update { listOf(newRequest) + it }
    }

    private fun isValidRoomTransition(from: RoomStatus, to: RoomStatus): Boolean =
        when (from) {
            RoomStatus.DIRTY -> false
            RoomStatus.AVAILABLE -> to == RoomStatus.MAINTENANCE
            RoomStatus.MAINTENANCE -> to == RoomStatus.AVAILABLE
            RoomStatus.OCCUPIED -> false
        }

    private inline fun <T> MutableStateFlow<List<T>>.replaceWhere(
        crossinline predicate: (T) -> Boolean,
        crossinline transform: (T) -> T,
    ) {
        update { list -> list.map { if (predicate(it)) transform(it) else it } }
    }

    private companion object {
        const val CLEANING_PREFIX = "Dọn phòng"
    }
}
