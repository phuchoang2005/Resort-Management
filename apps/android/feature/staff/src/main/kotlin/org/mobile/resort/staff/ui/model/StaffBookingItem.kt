package org.mobile.resort.staff.ui.model

import org.mobile.resort.core.model.BookingStatus

data class StaffBookingItem(
    val id: String,
    val code: String,
    val guestName: String,
    val roomNumber: String,
    val checkInDate: String,
    val checkOutDate: String,
    val guests: Int,
    val status: BookingStatus,
    val totalAmountVnd: Long,
)

val dummyStaffBookings =
    listOf(
        StaffBookingItem(
            id = "b-001",
            code = "BK-0001",
            guestName = "Trần Văn An",
            roomNumber = "101",
            checkInDate = "20/10/2026",
            checkOutDate = "22/10/2026",
            guests = 2,
            status = BookingStatus.CONFIRMED,
            totalAmountVnd = 1800000L,
        ),
        StaffBookingItem(
            id = "b-002",
            code = "BK-0002",
            guestName = "Lê Thị Bình",
            roomNumber = "201",
            checkInDate = "18/10/2026",
            checkOutDate = "20/10/2026",
            guests = 4,
            status = BookingStatus.CHECKED_IN,
            totalAmountVnd = 3600000L,
        ),
        StaffBookingItem(
            id = "b-003",
            code = "BK-0003",
            guestName = "Đặng Thu Hà",
            roomNumber = "202",
            checkInDate = "16/10/2026",
            checkOutDate = "19/10/2026",
            guests = 3,
            status = BookingStatus.CHECKED_OUT,
            totalAmountVnd = 2400000L,
        ),
    )
