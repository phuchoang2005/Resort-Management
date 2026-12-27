package org.mobile.resort.services.data

data class CustomServiceOfferModel(
    val description: String,
    val startsAt: String,
    val priceVnd: Long,
    val expiresAt: String,
)

data class CustomServiceRequestModel(
    val id: String,
    val bookingId: String,
    val serviceId: String?,
    val description: String,
    val preferredAt: String,
    val participants: Int,
    val status: String,
    val offer: CustomServiceOfferModel?,
    val declineReason: String?,
    val serviceBookingId: String?,
)
