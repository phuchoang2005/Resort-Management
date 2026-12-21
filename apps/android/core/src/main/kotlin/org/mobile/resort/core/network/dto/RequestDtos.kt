package org.mobile.resort.core.network.dto

import kotlinx.serialization.Serializable
import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RequestType

@Serializable
data class CreateSupportRequestDto(
    val type: RequestType,
    val description: String,
    val transfer: TransferDto? = null,
)

@Serializable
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
    val transfer: TransferDto? = null,
    val resolutionNote: String? = null,
    val declineReason: String? = null,
)

@Serializable
data class RequestHistoryDto(
    val id: String,
    val fromStatus: RequestStatus?,
    val toStatus: RequestStatus,
    val actorId: String?,
    val changedAt: String,
)

@Serializable
data class TransferDto(
    val fromPlaceId: String,
    val toPlaceId: String,
    val requestedAt: String,
    val passengers: Int,
    val luggageNote: String? = null,
)
