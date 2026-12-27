package org.mobile.resort.services.data

import kotlinx.serialization.Serializable

@Serializable
data class CustomServiceRequestDto(
    val id: String,
    val bookingId: String,
    val serviceId: String?,
    val description: String,
    val preferredAt: String,
    val participants: Int,
    val status: String,
    val offer: CustomServiceOfferDto?,
    val declineReason: String?,
    val serviceBookingId: String?,
)

@Serializable
data class CustomServiceRequestListDto(
    val items: List<CustomServiceRequestDto>,
)
