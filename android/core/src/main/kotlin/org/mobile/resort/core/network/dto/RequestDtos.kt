package org.mobile.resort.core.network.dto

import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RequestType

data class CreateSupportRequestDto(
    val type: RequestType,
    val description: String,
)

data class SupportRequestDto(
    val id: String,
    val bookingId: String,
    val roomId: String,
    val type: RequestType,
    val source: RequestSource,
    val description: String,
    val status: RequestStatus,
    val assignedTo: String?,
    val createdAt: String,
    val updatedAt: String,
    val history: List<RequestHistoryDto>,
)

data class RequestHistoryDto(
    val id: String,
    val fromStatus: RequestStatus?,
    val toStatus: RequestStatus,
    val actorId: String?,
    val changedAt: String,
)
