package org.mobile.resort.services.data

import java.time.OffsetDateTime

object ServiceBookingRules {
    fun validateCreate(
        service: ServiceDemoModel, slot: ServiceSlotDemoModel,
        context: ServiceGuestDemoContext,
    ) {
        check(context.isCheckedIn) { "Bạn cần có lượt lưu trú đang CHECKED_IN." }
        check(!context.invoiceFullyPaid) { "Hóa đơn đã thanh toán đủ, không thể đặt thêm." }
        check(service.active) { "Dịch vụ hiện không hoạt động." }
        check(service.id == slot.serviceId) { "Khung giờ không thuộc dịch vụ này." }
        check(slot.remaining > 0) { "Khung giờ đã hết chỗ." }
        check(OffsetDateTime.parse(slot.startsAt).isAfter(OffsetDateTime.now())) {
            "Không thể đặt khung giờ đã bắt đầu."
        }
    }

    fun validateCancel(
        booking: ServiceBookingDemoModel, context: ServiceGuestDemoContext,
    ) {
        check(!context.invoiceFullyPaid) { "Hóa đơn đã thanh toán đủ, không thể hủy." }
        check(booking.status == ServiceBookingStatus.BOOKED) {
            "Chỉ lượt đặt đang BOOKED mới được hủy."
        }
        check(OffsetDateTime.parse(booking.startsAt).isAfter(OffsetDateTime.now())) {
            "Không thể hủy dịch vụ đã đến giờ bắt đầu."
        }
    }
}
