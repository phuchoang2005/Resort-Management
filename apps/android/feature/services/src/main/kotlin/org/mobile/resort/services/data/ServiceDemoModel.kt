package org.mobile.resort.services.data

enum class ServiceCategory {
    STANDARD,
    EXPERIENCE,
}

data class ServiceDemoModel(
    val id: String,
    val name: String,
    val description: String,
    val priceVnd: Long,
    val active: Boolean,
    val category: ServiceCategory = ServiceCategory.STANDARD,
    val meetingPlaceId: String? = null,
    val maxParticipants: Int = 1,
    val photo: String? = null,
) {
    init {
        require(priceVnd >= 0)
        require(maxParticipants > 0)
    }
}
