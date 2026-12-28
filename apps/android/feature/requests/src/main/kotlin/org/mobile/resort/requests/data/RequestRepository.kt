package org.mobile.resort.requests.data

import org.mobile.resort.core.network.dto.CreateSupportRequestDto
import org.mobile.resort.core.network.dto.SupportRequestDto

interface RequestRepository {
    suspend fun stayingBookings(): List<StayingBooking>

    suspend fun places(): List<RequestPlace>

    suspend fun requestsFor(bookingId: String): RequestLoad

    suspend fun create(bookingId: String, key: String, body: CreateSupportRequestDto): SupportRequestDto

    suspend fun cancel(bookingId: String, id: String): SupportRequestDto
}
