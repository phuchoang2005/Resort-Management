package org.mobile.resort.services.data

import kotlinx.serialization.Serializable

@Serializable
data class CreateCustomServiceRequestDto(
    val description: String,
    val preferredAt: String,
    val participants: Int,
    val serviceId: String? = null,
)
