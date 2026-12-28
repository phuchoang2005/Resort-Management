package org.mobile.resort.staff.ui.model

import org.mobile.resort.core.model.ServiceBookingStatus

data class StaffServiceItem(
    val id: String,
    val serviceName: String,
    val guestName: String,
    val roomNumber: String,
    val startsAt: String,
    val priceVnd: Long,
    val status: ServiceBookingStatus,
    val bookingId: String = "",
    val specialInstructions: String? = null,
)

val dummyStaffServiceItem =
    StaffServiceItem(
        id = "srv-001",
        serviceName = "Spa Đá Nóng Hoàng Gia",
        guestName = "Lê Thị Bình",
        roomNumber = "201",
        startsAt = "14:00 - 26/10/2026",
        priceVnd = 600000L,
        status = ServiceBookingStatus.BOOKED,
    )

val dummyStaffServicesList =
    listOf(
        StaffServiceItem(
            id = "srv-001",
            serviceName = "Spa Đá Nóng Hoàng Gia",
            guestName = "Lê Thị Bình",
            roomNumber = "201",
            startsAt = "14:00 - 26/10/2026",
            priceVnd = 600000L,
            status = ServiceBookingStatus.BOOKED,
        ),
        StaffServiceItem(
            id = "srv-002",
            serviceName = "Buffet BBQ Hải Sản Tối",
            guestName = "Trần Văn An",
            roomNumber = "101",
            startsAt = "18:30 - 26/10/2026",
            priceVnd = 1200000L,
            status = ServiceBookingStatus.BOOKED,
        ),
        StaffServiceItem(
            id = "srv-003",
            serviceName = "Tour Lặn Biển San Hô",
            guestName = "Phạm Minh Cường",
            roomNumber = "301",
            startsAt = "08:00 - 26/10/2026",
            priceVnd = 850000L,
            status = ServiceBookingStatus.DONE,
        ),
        StaffServiceItem(
            id = "srv-004",
            serviceName = "Dịch Vụ Giặt Ủi Cao Cấp",
            guestName = "Hoàng Thị Mai",
            roomNumber = "102",
            startsAt = "10:30 - 26/10/2026",
            priceVnd = 250000L,
            status = ServiceBookingStatus.DONE,
        ),
        StaffServiceItem(
            id = "srv-005",
            serviceName = "Trà Chiều Hoàng Hôn",
            guestName = "Nguyễn Hữu Đạt",
            roomNumber = "202",
            startsAt = "16:00 - 26/10/2026",
            priceVnd = 350000L,
            status = ServiceBookingStatus.CANCELLED,
        ),
    )
