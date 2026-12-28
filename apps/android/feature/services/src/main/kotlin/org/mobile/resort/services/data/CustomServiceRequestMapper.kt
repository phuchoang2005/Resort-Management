package org.mobile.resort.services.data

internal fun CustomServiceRequestDto.toModel() =
    CustomServiceRequestModel(
        id,
        bookingId,
        serviceId,
        description,
        preferredAt,
        participants,
        status,
        offer?.toModel(),
        declineReason,
        serviceBookingId,
    )

private fun CustomServiceOfferDto.toModel() =
    CustomServiceOfferModel(
        description,
        startsAt,
        priceVnd,
        expiresAt,
    )
