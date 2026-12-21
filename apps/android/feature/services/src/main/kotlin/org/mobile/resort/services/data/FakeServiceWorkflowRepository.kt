package org.mobile.resort.services.data

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.UUID

class FakeServiceWorkflowRepository(
    private val context: ServiceGuestDemoContext = ServiceGuestDemoContext(),
) : ServiceSlotDemoRepository, ServiceBookingDemoRepository {
    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")
    private val slots = ServiceSlotDemoData.slots.toMutableList()
    private val bookings = ServiceBookingDemoData.initialBookings().toMutableList()

    override fun getSlots(serviceId: String, date: LocalDate) = slots.filter {
        it.serviceId == serviceId && OffsetDateTime.parse(it.startsAt)
            .atZoneSameInstant(zone).toLocalDate() == date
    }.sortedBy { OffsetDateTime.parse(it.startsAt).toInstant() }

    override fun getBookings() = bookings.sortedByDescending {
        OffsetDateTime.parse(it.startsAt).toInstant()
    }

    override fun createBooking(serviceId: String, slotId: String): ServiceBookingDemoModel {
        val service = ServiceDemoData.services.firstOrNull { it.id == serviceId }
            ?: error("Không tìm thấy dịch vụ.")
        val slot = slots.firstOrNull { it.id == slotId } ?: error("Không tìm thấy khung giờ.")
        ServiceBookingRules.validateCreate(service, slot, context)
        val booking = ServiceBookingDemoModel(
            UUID.randomUUID().toString(), "30000000-0000-4000-8000-000000000001",
            service.id, service.name, slot.id, slot.startsAt,
            ServiceBookingStatus.BOOKED, service.priceVnd,
        )
        bookings.add(booking)
        updateSlot(slot.copy(remaining = slot.remaining - 1))
        return booking
    }

    override fun cancelBooking(bookingId: String): ServiceBookingDemoModel {
        val index = bookings.indexOfFirst { it.id == bookingId }
        check(index >= 0) { "Không tìm thấy lượt đặt." }
        val booking = bookings[index]
        ServiceBookingRules.validateCancel(booking, context)
        bookings[index] = booking.copy(status = ServiceBookingStatus.CANCELLED)
        slots.firstOrNull { it.id == booking.slotId }?.let { slot ->
            check(slot.remaining < slot.capacity) { "Sức chứa khung giờ không hợp lệ." }
            updateSlot(slot.copy(remaining = slot.remaining + 1))
        }
        return bookings[index]
    }

    private fun updateSlot(slot: ServiceSlotDemoModel) {
        val index = slots.indexOfFirst { it.id == slot.id }
        if (index >= 0) slots[index] = slot
    }
}

object ServiceWorkflowDemoRepositoryProvider {
    val instance: FakeServiceWorkflowRepository by lazy { FakeServiceWorkflowRepository() }
}
