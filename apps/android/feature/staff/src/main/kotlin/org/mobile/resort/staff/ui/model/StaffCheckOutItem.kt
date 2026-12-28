package org.mobile.resort.staff.ui.model

data class StaffCheckOutItem(
    val bookingId: String,
    val bookingCode: String,
    val guestName: String,
    val guestPhone: String,
    val roomNumber: String,
    val roomType: String,
    val checkInDate: String,
    val checkOutDate: String,
    val totalVnd: Long,
    val paidVnd: Long,
    val pendingServicesCount: Int = 0,
) {
    val balanceVnd: Long
        get() = (totalVnd - paidVnd).coerceAtLeast(0L)

    val isPaidInFull: Boolean
        get() = balanceVnd == 0L
}

val dummyReadyCheckOut =
    StaffCheckOutItem(
        bookingId = "b-001",
        bookingCode = "BK-0001",
        guestName = "Trần Văn An",
        guestPhone = "0901234567",
        roomNumber = "101",
        roomType = "Deluxe Ocean View",
        checkInDate = "01/11/2026",
        checkOutDate = "03/11/2026",
        totalVnd = 2400000L,
        paidVnd = 2400000L,
        pendingServicesCount = 0,
    )

val dummyUnpaidCheckOut =
    StaffCheckOutItem(
        bookingId = "b-002",
        bookingCode = "BK-0002",
        guestName = "Lê Thị Bích",
        guestPhone = "0912345678",
        roomNumber = "203",
        roomType = "Bungalow Garden",
        checkInDate = "02/11/2026",
        checkOutDate = "04/11/2026",
        totalVnd = 3200000L,
        paidVnd = 2000000L,
        pendingServicesCount = 0,
    )
