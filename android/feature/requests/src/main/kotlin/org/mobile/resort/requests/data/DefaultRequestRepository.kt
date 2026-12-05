package org.mobile.resort.requests.data

import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RequestType
import org.mobile.resort.core.network.dto.RequestHistoryDto
import org.mobile.resort.core.network.dto.SupportRequestDto

class DefaultRequestRepository : RequestRepository {
    private val lock = Any()
    private val bookings = listOf(
        StayingBooking(
            id = BOOKING_ID,
            code = "BK-0001",
            roomNumber = "A101",
        ),
    )
    private val requests = mutableListOf(
        SupportRequestDto(
            id = "aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa",
            bookingId = BOOKING_ID,
            roomId = ROOM_ID,
            type = RequestType.AMENITY,
            source = RequestSource.GUEST,
            description = "Vui lòng mang thêm khăn tắm.",
            status = RequestStatus.NEW,
            assignedTo = null,
            createdAt = "2026-10-28T08:30:00+07:00",
            updatedAt = "2026-10-28T08:30:00+07:00",
            history = listOf(
                RequestHistoryDto(
                    id = "bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb",
                    fromStatus = null,
                    toStatus = RequestStatus.NEW,
                    actorId = GUEST_ID,
                    changedAt = "2026-10-28T08:30:00+07:00",
                ),
            ),
        ),
    )
    private var nextId = 1

    override fun stayingBookings(): List<StayingBooking> = bookings

    override fun requestsFor(bookingId: String): List<SupportRequestDto> = synchronized(lock) {
        requests.filter { it.bookingId == bookingId }.sortedByDescending { it.createdAt }
    }

    override fun request(id: String): SupportRequestDto? = synchronized(lock) {
        requests.firstOrNull { it.id == id }
    }

    override fun create(bookingId: String, type: RequestType, description: String): SupportRequestDto = synchronized(lock) {
        val cleanDescription = description.trim()
        require(bookings.any { it.id == bookingId }) { "Không tìm thấy booking đang lưu trú." }
        if (cleanDescription.isBlank())
            throw RequestValidationException("Vui lòng nhập mô tả yêu cầu.")
        if (cleanDescription.length > MAX_DESCRIPTION_LENGTH) {
            throw RequestValidationException("Mô tả yêu cầu không vượt quá 500 ký tự.")
        }

        val timestamp = "2026-10-28T09:${nextId.toString().padStart(2, '0')}:00+07:00"
        val request = SupportRequestDto(
            id = "00000000-0000-4000-8000-${nextId++.toString().padStart(12, '0')}",
            bookingId = bookingId,
            roomId = ROOM_ID,
            type = type,
            source = RequestSource.GUEST,
            description = cleanDescription,
            status = RequestStatus.NEW,
            assignedTo = null,
            createdAt = timestamp,
            updatedAt = timestamp,
            history = listOf(
                RequestHistoryDto(
                    id = "request-history-${nextId}",
                    fromStatus = null,
                    toStatus = RequestStatus.NEW,
                    actorId = GUEST_ID,
                    changedAt = timestamp,
                ),
            ),
        )
        requests += request
        request
    }

    override fun cancel(id: String): SupportRequestDto = synchronized(lock) {
        val index = requests.indexOfFirst { it.id == id }
        if (index < 0)
            throw RequestValidationException("Không tìm thấy yêu cầu hỗ trợ.")
        val current = requests[index]
        if (current.status != RequestStatus.NEW) {
            throw RequestValidationException("Chỉ có thể hủy yêu cầu ở trạng thái NEW.")
        }
        val timestamp = "2026-10-28T10:00:00+07:00"
        val cancelled = current.copy(
            status = RequestStatus.CANCELLED,
            updatedAt = timestamp,
            history = current.history + RequestHistoryDto(
                id = "cancel-history-${current.id}",
                fromStatus = RequestStatus.NEW,
                toStatus = RequestStatus.CANCELLED,
                actorId = GUEST_ID,
                changedAt = timestamp,
            ),
        )
        requests[index] = cancelled
        cancelled
    }

    private companion object {
        const val MAX_DESCRIPTION_LENGTH = 500
        const val BOOKING_ID = "88888888-8888-4888-8888-888888888888"
        const val ROOM_ID = "55555555-5555-4555-8555-555555555555"
        const val GUEST_ID = "11111111-1111-4111-8111-111111111111"
    }
}
