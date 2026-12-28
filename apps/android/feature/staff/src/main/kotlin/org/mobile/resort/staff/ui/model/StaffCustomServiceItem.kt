package org.mobile.resort.staff.ui.model

import org.mobile.resort.core.model.CustomServiceStatus

/** Phương án báo giá trọn gói do nhân viên gửi cho yêu cầu dịch vụ riêng. */
data class StaffCustomServiceOffer(
    val description: String,
    val startsAt: String,
    val priceVnd: Long,
    val expiresAt: String,
)

/** Dữ liệu hiển thị một yêu cầu dịch vụ riêng trong hàng đợi nhân viên (PB-27). */
data class StaffCustomServiceItem(
    val id: String,
    val bookingId: String,
    val serviceId: String?,
    val description: String,
    val preferredAt: String,
    val participants: Int,
    val status: CustomServiceStatus,
    val offer: StaffCustomServiceOffer? = null,
    val declineReason: String? = null,
    val serviceBookingId: String? = null,
    val guestName: String? = null,
    val roomNumber: String? = null,
)

val dummyStaffCustomServicesList =
    listOf(
        StaffCustomServiceItem(
            id = "csr-001",
            bookingId = "b-002",
            serviceId = null,
            description = "Tổ chức tiệc BBQ riêng trên bãi biển cho gia đình",
            preferredAt = "2026-10-20T18:30:00+07:00",
            participants = 6,
            status = CustomServiceStatus.PENDING_REVIEW,
            guestName = "Lê Thị Bình",
            roomNumber = "102",
        ),
        StaffCustomServiceItem(
            id = "csr-002",
            bookingId = "b-003",
            serviceId = null,
            description = "Trang trí phòng kỷ niệm ngày cưới với hoa tươi và bánh kem",
            preferredAt = "2026-10-21T15:00:00+07:00",
            participants = 2,
            status = CustomServiceStatus.OFFERED,
            offer =
                StaffCustomServiceOffer(
                    description = "Set hoa hồng + bánh kem vani + nến trang trí",
                    startsAt = "2026-10-21T15:00:00+07:00",
                    priceVnd = 1200000L,
                    expiresAt = "2026-10-21T10:00:00+07:00",
                ),
            guestName = "Đặng Thu Hà",
            roomNumber = "201",
        ),
        StaffCustomServiceItem(
            id = "csr-003",
            bookingId = "b-004",
            serviceId = null,
            description = "Thuê du thuyền riêng ngắm hoàng hôn 2 giờ",
            preferredAt = "2026-10-19T16:30:00+07:00",
            participants = 4,
            status = CustomServiceStatus.ACCEPTED,
            offer =
                StaffCustomServiceOffer(
                    description = "Du thuyền 12 chỗ kèm đồ uống nhẹ",
                    startsAt = "2026-10-19T16:30:00+07:00",
                    priceVnd = 3500000L,
                    expiresAt = "2026-10-19T12:00:00+07:00",
                ),
            serviceBookingId = "sb-custom-001",
            guestName = "Phạm Minh Cường",
            roomNumber = "301",
        ),
    )
