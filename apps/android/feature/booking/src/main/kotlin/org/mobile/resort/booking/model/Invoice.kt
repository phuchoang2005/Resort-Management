package org.mobile.resort.booking.model

data class Invoice(
    val bookingId: String,
    val items: List<InvoiceItem>,
    val totalVnd: Long,
    val paidVnd: Long,
    val balanceVnd: Long,
)

data class InvoiceItem(
    val id: String,
    val type: InvoiceItemType,
    val referenceId: String,
    val amountVnd: Long,
    val active: Boolean,
)

enum class InvoiceItemType {
    ROOM,
    SERVICE,
}
