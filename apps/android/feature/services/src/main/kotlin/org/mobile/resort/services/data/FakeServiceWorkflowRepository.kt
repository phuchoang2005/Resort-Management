package org.mobile.resort.services.data

import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId
import java.util.UUID
import org.mobile.resort.core.model.ServiceBookingStatus

class FakeServiceWorkflowRepository(private val context: ServiceGuestDemoContext = ServiceGuestDemoContext()) :
    ServiceSlotDemoRepository, ServiceBookingDemoRepository, ServiceRepository {
    private val zone = ZoneId.of("Asia/Ho_Chi_Minh")
    private val slots = ServiceSlotDemoData.slots.toMutableList()
    private val bookings = ServiceBookingDemoData.initialBookings().toMutableList()

    override fun getSlots(serviceId: String, date: LocalDate) =
        slots
            .filter {
                it.serviceId == serviceId &&
                    OffsetDateTime.parse(it.startsAt).atZoneSameInstant(zone).toLocalDate() == date
            }
            .sortedBy { OffsetDateTime.parse(it.startsAt).toInstant() }

    override fun getBookings() = bookings.sortedByDescending {
        OffsetDateTime.parse(it.startsAt).toInstant()
    }

    override fun createBooking(
        serviceId: String,
        slotId: String,
        participants: Int,
        specialInstructions: String?,
    ): ServiceBookingDemoModel {
        val service = ServiceDemoData.services.firstOrNull { it.id == serviceId } ?: error("Không tìm thấy dịch vụ.")
        val slot = slots.firstOrNull { it.id == slotId } ?: error("Không tìm thấy khung giờ.")
        ServiceBookingRules.validateCreate(service, slot, context, participants, specialInstructions)
        val booking =
            ServiceBookingDemoModel(
                UUID.randomUUID().toString(),
                context.bookingId,
                service.id,
                service.name,
                slot.id,
                slot.startsAt,
                ServiceBookingStatus.BOOKED,
                service.priceVnd,
                participants,
                specialInstructions?.trim()?.takeIf { it.isNotEmpty() },
            )
        bookings.add(booking)
        updateSlot(slot.copy(remaining = slot.remaining - participants))
        return booking
    }

    override fun cancelBooking(bookingId: String): ServiceBookingDemoModel {
        val index = bookings.indexOfFirst { it.id == bookingId }
        check(index >= 0) { "Không tìm thấy lượt đặt." }
        val booking = bookings[index]
        ServiceBookingRules.validateCancel(booking, context)
        val slot = booking.slotId?.let { id -> slots.firstOrNull { it.id == id } }
        slot?.let { check(it.remaining + booking.participants <= it.capacity) { "Sức chứa khung giờ không hợp lệ." } }
        val cancelled = booking.copy(status = ServiceBookingStatus.CANCELLED)
        bookings[index] = cancelled
        slot?.let { updateSlot(it.copy(remaining = it.remaining + booking.participants)) }
        return cancelled
    }

    override suspend fun loadGuestContext() = Result.success(context)

    override suspend fun loadServices() = runCatching { ServiceDemoData.services.filter { it.active } }

    override suspend fun loadSlots(serviceId: String, date: LocalDate) = runCatching { getSlots(serviceId, date) }

    override suspend fun loadBookings(bookingId: String) = runCatching {
        require(bookingId == context.bookingId) { "Không tìm thấy lượt lưu trú đang hoạt động." }
        getBookings()
    }

    override suspend fun submitBooking(
        bookingId: String,
        serviceId: String,
        slotId: String,
        participants: Int,
        specialInstructions: String?,
    ) = runCatching {
        require(bookingId == context.bookingId) { "Không tìm thấy lượt lưu trú đang hoạt động." }
        createBooking(serviceId, slotId, participants, specialInstructions)
    }

    override suspend fun cancelServiceBooking(bookingId: String, serviceBookingId: String) = runCatching {
        require(bookingId == context.bookingId) { "Không tìm thấy lượt lưu trú đang hoạt động." }
        cancelBooking(serviceBookingId)
    }

    private fun updateSlot(slot: ServiceSlotDemoModel) {
        val index = slots.indexOfFirst { it.id == slot.id }
        if (index >= 0) slots[index] = slot
    }
}

object ServiceWorkflowDemoRepositoryProvider {
    val instance: FakeServiceWorkflowRepository by lazy { FakeServiceWorkflowRepository() }
}
