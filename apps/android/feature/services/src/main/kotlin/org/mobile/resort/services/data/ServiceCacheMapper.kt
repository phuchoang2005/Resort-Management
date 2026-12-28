package org.mobile.resort.services.data

import org.mobile.resort.core.model.ServiceBookingStatus

class ServiceCacheMapper {
    fun service(dto: ServiceDto) =
        ServiceDemoModel(
            id = dto.id,
            name = dto.name,
            description = dto.description.orEmpty(),
            priceVnd = dto.priceVnd,
            active = dto.active,
            category = ServiceCategory.valueOf(dto.category),
            meetingPlaceId = dto.meetingPlaceId,
            maxParticipants = dto.maxParticipants,
            photo = dto.photo,
        )

    fun slot(dto: ServiceSlotDto) =
        ServiceSlotDemoModel(
            id = dto.id,
            serviceId = dto.serviceId,
            startsAt = dto.startsAt,
            capacity = dto.capacity,
            remaining = dto.remaining,
        )

    fun booking(dto: ServiceBookingDto) =
        ServiceBookingDemoModel(
            id = dto.id,
            bookingId = dto.bookingId,
            serviceId = dto.serviceId ?: dto.service?.id,
            serviceName = dto.serviceName ?: dto.service?.name ?: "Dịch vụ",
            slotId = dto.slotId,
            startsAt = dto.startsAt,
            status = ServiceBookingStatus.valueOf(dto.status),
            priceSnapshotVnd = dto.priceSnapshotVnd,
            participants = dto.participants,
            specialInstructions = dto.specialInstructions,
            cancelReason = dto.cancelReason,
        )
}
