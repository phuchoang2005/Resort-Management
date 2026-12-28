package org.mobile.resort.staff.ui.model

import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus

data class StaffRequestItem(
    val id: String,
    val title: String,
    val guestName: String,
    val roomNumber: String,
    val createdAt: String,
    val note: String,
    val assignedStaff: String? = null,
    val status: RequestStatus,
    val assignedStaffId: String? = null,
    val source: RequestSource = RequestSource.GUEST,
    val resolutionNote: String? = null,
)

val dummyStaffRequestItem =
    StaffRequestItem(
        id = "req-001",
        title = "Thêm 2 khăn tắm lớn",
        guestName = "Trần Văn An",
        roomNumber = "101",
        createdAt = "09:30 - 26/10/2026",
        note = "Khách cần khăn sạch cho trẻ em sau khi bơi",
        status = RequestStatus.NEW,
    )

val dummyStaffRequestsList =
    listOf(
        StaffRequestItem(
            id = "req-001",
            title = "Thêm 2 khăn tắm lớn",
            guestName = "Trần Văn An",
            roomNumber = "101",
            createdAt = "09:30 - 26/10/2026",
            note = "Khách cần khăn sạch cho trẻ em sau khi bơi",
            status = RequestStatus.NEW,
        ),
        StaffRequestItem(
            id = "req-002",
            title = "Mượn nôi em bé bằng gỗ",
            guestName = "Lê Thị Bình",
            roomNumber = "201",
            createdAt = "10:15 - 26/10/2026",
            note = "Gia đình có bé 6 tháng tuổi",
            status = RequestStatus.NEW,
        ),
        StaffRequestItem(
            id = "req-003",
            title = "Kiểm tra điều hòa không mát",
            guestName = "Hoàng Thị Mai",
            roomNumber = "102",
            createdAt = "08:45 - 26/10/2026",
            note = "Điều hòa phòng khách kêu to và phả gió ấm",
            assignedStaff = "Nguyễn Văn B (Kỹ thuật)",
            status = RequestStatus.IN_PROGRESS,
        ),
        StaffRequestItem(
            id = "req-004",
            title = "Thêm 1 bộ gối lông vũ",
            guestName = "Phạm Minh Cường",
            roomNumber = "301",
            createdAt = "07:20 - 26/10/2026",
            note = "Đã giao tận phòng cho khách",
            assignedStaff = "Lê Văn C (Buồng phòng)",
            status = RequestStatus.DONE,
        ),
        StaffRequestItem(
            id = "req-005",
            title = "Mượn bàn ủi và cầu là",
            guestName = "Nguyễn Hữu Đạt",
            roomNumber = "202",
            createdAt = "08:00 - 26/10/2026",
            note = "Khách tự hủy do đã sử dụng dịch vụ giặt ủi",
            status = RequestStatus.CANCELLED,
        ),
    )
