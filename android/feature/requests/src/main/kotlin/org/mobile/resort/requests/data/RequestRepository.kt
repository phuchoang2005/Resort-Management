package org.mobile.resort.requests.data

import org.mobile.resort.core.model.RequestType
import org.mobile.resort.core.network.dto.SupportRequestDto

interface RequestRepository {
    fun stayingBookings(): List<StayingBooking>

    fun requestsFor(bookingId: String): List<SupportRequestDto>

    fun request(id: String): SupportRequestDto?

    fun create(bookingId: String, type: RequestType, description: String): SupportRequestDto

    fun cancel(id: String): SupportRequestDto
}
