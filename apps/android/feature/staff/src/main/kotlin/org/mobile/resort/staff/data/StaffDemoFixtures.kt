package org.mobile.resort.staff.data

import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.staff.ui.model.StaffBookingItem
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem
import org.mobile.resort.staff.ui.model.StaffInvoiceItem
import org.mobile.resort.staff.ui.model.StaffInvoiceLineItem
import org.mobile.resort.staff.ui.model.StaffRequestItem
import org.mobile.resort.staff.ui.model.StaffRoomItem
import org.mobile.resort.staff.ui.model.StaffServiceItem
import org.mobile.resort.staff.ui.model.dummyStaffCustomServicesList

/** Dữ liệu demo đồng bộ giữa các màn nhân viên trước khi nối API thật. */
internal object StaffDemoFixtures {
    fun initialRooms(): List<StaffRoomItem> =
        listOf(
            StaffRoomItem("r-101", "101", "Deluxe Ocean View", 2, RoomStatus.AVAILABLE),
            StaffRoomItem("r-102", "102", "Deluxe Ocean View", 2, RoomStatus.OCCUPIED),
            StaffRoomItem("r-201", "201", "Family Suite", 4, RoomStatus.OCCUPIED),
            StaffRoomItem("r-202", "202", "Family Suite", 4, RoomStatus.MAINTENANCE),
            StaffRoomItem("r-301", "301", "Presidential Villa", 6, RoomStatus.DIRTY),
            StaffRoomItem("r-302", "302", "Presidential Villa", 6, RoomStatus.AVAILABLE),
        )

    fun initialBookings(): List<StaffBookingItem> =
        listOf(
            StaffBookingItem(
                "b-001",
                "BK-0001",
                "Trần Văn An",
                "101",
                "20/10/2026",
                "22/10/2026",
                2,
                BookingStatus.CONFIRMED,
                1800000L,
            ),
            StaffBookingItem(
                "b-002",
                "BK-0002",
                "Lê Thị Bình",
                "102",
                "19/10/2026",
                "21/10/2026",
                2,
                BookingStatus.CHECKED_IN,
                2400000L,
            ),
            StaffBookingItem(
                "b-003",
                "BK-0003",
                "Đặng Thu Hà",
                "201",
                "18/10/2026",
                "20/10/2026",
                4,
                BookingStatus.CHECKED_IN,
                3600000L,
            ),
            StaffBookingItem(
                "b-004",
                "BK-0004",
                "Phạm Minh Cường",
                "301",
                "16/10/2026",
                "19/10/2026",
                4,
                BookingStatus.CHECKED_OUT,
                4500000L,
            ),
        )

    fun initialInvoices(): Map<String, StaffInvoiceItem> =
        mapOf(
            "b-001" to
                StaffInvoiceItem(
                    bookingId = "b-001",
                    bookingCode = "BK-0001",
                    guestName = "Trần Văn An",
                    roomNumber = "101",
                    totalVnd = 1800000L,
                    paidVnd = 0L,
                    balanceVnd = 1800000L,
                    items =
                        listOf(StaffInvoiceLineItem("inv-1", "ROOM", "Tiền phòng Deluxe Ocean View (2 đêm)", 1800000L)),
                ),
            "b-002" to
                StaffInvoiceItem(
                    bookingId = "b-002",
                    bookingCode = "BK-0002",
                    guestName = "Lê Thị Bình",
                    roomNumber = "102",
                    totalVnd = 2400000L,
                    paidVnd = 0L,
                    balanceVnd = 2400000L,
                    items =
                        listOf(
                            StaffInvoiceLineItem("inv-2a", "ROOM", "Tiền phòng Deluxe Ocean View (2 đêm)", 1800000L),
                            StaffInvoiceLineItem("inv-2b", "SERVICE", "Spa Đá Nóng Hoàng Gia", 600000L),
                        ),
                ),
            "b-003" to
                StaffInvoiceItem(
                    bookingId = "b-003",
                    bookingCode = "BK-0003",
                    guestName = "Đặng Thu Hà",
                    roomNumber = "201",
                    totalVnd = 3600000L,
                    paidVnd = 3600000L,
                    balanceVnd = 0L,
                    items = listOf(StaffInvoiceLineItem("inv-3", "ROOM", "Tiền phòng Family Suite (2 đêm)", 3600000L)),
                ),
            "b-004" to
                StaffInvoiceItem(
                    bookingId = "b-004",
                    bookingCode = "BK-0004",
                    guestName = "Phạm Minh Cường",
                    roomNumber = "301",
                    totalVnd = 4500000L,
                    paidVnd = 4500000L,
                    balanceVnd = 0L,
                    items =
                        listOf(
                            StaffInvoiceLineItem("inv-4", "ROOM", "Tiền phòng Presidential Villa (2 đêm)", 4500000L)
                        ),
                ),
        )

    fun initialServices(): List<StaffServiceItem> =
        listOf(
            StaffServiceItem(
                "srv-001",
                "Spa Đá Nóng Hoàng Gia",
                "Lê Thị Bình",
                "102",
                "14:00 - 20/10/2026",
                600000L,
                ServiceBookingStatus.BOOKED,
            ),
            StaffServiceItem(
                "srv-002",
                "Buffet BBQ Hải Sản Tối",
                "Lê Thị Bình",
                "102",
                "18:30 - 20/10/2026",
                1200000L,
                ServiceBookingStatus.BOOKED,
            ),
            StaffServiceItem(
                "srv-003",
                "Tour Lặn Biển San Hô",
                "Đặng Thu Hà",
                "201",
                "08:00 - 20/10/2026",
                850000L,
                ServiceBookingStatus.DONE,
            ),
            StaffServiceItem(
                "srv-004",
                "Trà Chiều Hoàng Hôn",
                "Phạm Minh Cường",
                "301",
                "16:00 - 18/10/2026",
                350000L,
                ServiceBookingStatus.CANCELLED,
            ),
        )

    fun initialRequests(): List<StaffRequestItem> =
        listOf(
            StaffRequestItem(
                "req-001",
                "Dọn phòng 301 sau check-out",
                "Phạm Minh Cường",
                "301",
                "11:00 - 19/10/2026",
                "Kiểm tra minibar và thay ga giường",
                null,
                RequestStatus.NEW,
            ),
            StaffRequestItem(
                "req-002",
                "Thêm 2 khăn tắm lớn",
                "Lê Thị Bình",
                "102",
                "09:30 - 20/10/2026",
                "Khách cần khăn sạch sau khi bơi",
                null,
                RequestStatus.NEW,
            ),
            StaffRequestItem(
                "req-003",
                "Kiểm tra điều hòa không mát",
                "Đặng Thu Hà",
                "201",
                "08:45 - 20/10/2026",
                "Điều hòa phòng khách kêu nhẹ",
                "Nguyễn Văn B (Kỹ thuật)",
                RequestStatus.IN_PROGRESS,
            ),
            StaffRequestItem(
                "req-004",
                "Thêm 1 bộ gối lông vũ",
                "Đặng Thu Hà",
                "201",
                "07:20 - 19/10/2026",
                "Đã giao tận phòng cho khách",
                "Lê Văn C (Buồng phòng)",
                RequestStatus.DONE,
            ),
        )

    fun initialCustomServiceRequests(): List<StaffCustomServiceItem> = dummyStaffCustomServicesList

    fun guestPhoneFor(bookingId: String): String =
        when (bookingId) {
            "b-001" -> "0901234567"
            "b-002" -> "0912345678"
            "b-003" -> "0987654321"
            else -> "0909000111"
        }
}
