package org.mobile.resort.requests.data

import org.mobile.resort.core.database.requests.CachedRequestHistoryEntity
import org.mobile.resort.core.database.requests.CachedRequestSnapshot
import org.mobile.resort.core.database.requests.CachedSupportRequestEntity
import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RequestType
import org.mobile.resort.core.network.dto.RequestHistoryDto
import org.mobile.resort.core.network.dto.SupportRequestDto

internal fun SupportRequestDto.toCache(guestId: String) =
    CachedSupportRequestEntity(
        guestId,
        id,
        bookingId,
        roomId,
        type.name,
        source.name,
        description,
        status.name,
        assignedTo,
        createdAt,
        updatedAt,
        resolutionNote,
        declineReason,
    )

internal fun SupportRequestDto.historyToCache(guestId: String) = history.mapIndexed { index, item ->
    CachedRequestHistoryEntity(
        guestId,
        id,
        item.id,
        item.fromStatus?.name,
        item.toStatus.name,
        item.actorId,
        item.changedAt,
        index,
    )
}

internal fun CachedRequestSnapshot.toDtos(): List<SupportRequestDto> {
    val historyByRequest = history.groupBy { it.requestId }
    return requests.map { row ->
        SupportRequestDto(
            row.id,
            row.bookingId,
            row.roomId,
            RequestType.valueOf(row.type),
            RequestSource.valueOf(row.source),
            row.description,
            RequestStatus.valueOf(row.status),
            row.assignedTo,
            row.createdAt,
            row.updatedAt,
            historyByRequest[row.id].orEmpty().map {
                RequestHistoryDto(
                    it.id,
                    it.fromStatus?.let(RequestStatus::valueOf),
                    RequestStatus.valueOf(it.toStatus),
                    it.actorId,
                    it.changedAt,
                )
            },
            resolutionNote = row.resolutionNote,
            declineReason = row.declineReason,
        )
    }
}
