package org.mobile.resort.services.data

import kotlinx.serialization.Serializable

@Serializable
data class CustomServiceOfferDto(
    val description: String,
    val startsAt: String,
    val priceVnd: Long,
    val expiresAt: String,
)
