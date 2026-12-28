package org.mobile.resort.staff.ui.model

data class StaffInvoiceLineItem(
    val id: String,
    val type: String,
    val description: String,
    val amountVnd: Long,
)

data class StaffInvoiceItem(
    val bookingId: String,
    val bookingCode: String,
    val guestName: String,
    val roomNumber: String,
    val totalVnd: Long,
    val paidVnd: Long,
    val balanceVnd: Long,
    val items: List<StaffInvoiceLineItem>,
)

val dummyStaffInvoice =
    StaffInvoiceItem(
        bookingId = "b-001",
        bookingCode = "BK-0001",
        guestName = "Trần Văn An",
        roomNumber = "101",
        totalVnd = 2400000L,
        paidVnd = 0L,
        balanceVnd = 2400000L,
        items =
            listOf(
                StaffInvoiceLineItem(
                    id = "item-1",
                    type = "ROOM",
                    description = "Tiền phòng Deluxe Ocean View (2 đêm)",
                    amountVnd = 1800000L,
                ),
                StaffInvoiceLineItem(
                    id = "item-2",
                    type = "SERVICE",
                    description = "Dịch vụ Spa Thư Giãn Hoàng Gia",
                    amountVnd = 600000L,
                ),
            ),
    )
