package org.mobile.resort.services.data

import java.time.OffsetDateTime
import org.mobile.resort.core.model.ServiceBookingStatus

object ServiceBookingRules {
    fun validateCreate(
        service: ServiceDemoModel,
        slot: ServiceSlotDemoModel,
        context: ServiceGuestDemoContext,
        participants: Int = 1,
        specialInstructions: String? = null,
    ) {
        check(context.isCheckedIn) { "Bạn cần nhận phòng trước khi đặt dịch vụ." }
        check(!context.invoiceFullyPaid) { "Hóa đơn đã thanh toán đủ, không thể đặt thêm." }
        check(service.active) { "Dịch vụ hiện không hoạt động." }
        check(service.id == slot.serviceId) { "Khung giờ không thuộc dịch vụ này." }
        check(participants > 0) { "Số người tham gia phải lớn hơn 0." }
        check(participants <= service.maxParticipants) { "Vượt số người tối đa của dịch vụ." }
        check(participants <= context.bookingGuests) { "Vượt số khách trong lượt lưu trú." }
        check(slot.remaining >= participants) { "Khung giờ không đủ chỗ cho số người đã chọn." }
        check((specialInstructions?.length ?: 0) <= 500) {
            "Ghi chú không được vượt quá 500 ký tự."
        }
        check(OffsetDateTime.parse(slot.startsAt).isAfter(OffsetDateTime.now())) {
            "Không thể đặt khung giờ đã bắt đầu."
        }
    }

    fun validateCancel(
        booking: ServiceBookingDemoModel,
        context: ServiceGuestDemoContext,
    ) {
        check(!context.invoiceFullyPaid) { "Hóa đơn đã thanh toán đủ, không thể hủy." }
        check(booking.status == ServiceBookingStatus.BOOKED) {
            "Chỉ lượt đang ở trạng thái đã đặt mới được hủy."
        }
        check(OffsetDateTime.parse(booking.startsAt).isAfter(OffsetDateTime.now())) {
            "Không thể hủy dịch vụ đã đến giờ bắt đầu."
        }
    }
}
