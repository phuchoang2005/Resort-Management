package org.mobile.resort.services.data

import kotlinx.serialization.Serializable

@Serializable
data class ServiceListDto(val items: List<ServiceDto>)

@Serializable
data class GuestBookingListDto(val items: List<GuestBookingDto>)

@Serializable
data class GuestBookingDto(val id: String, val guests: Int, val status: String)

@Serializable
data class ServiceDto(
    val id: String,
    val name: String,
    val description: String? = null,
    val priceVnd: Long,
    val active: Boolean,
    val category: String,
    val meetingPlaceId: String? = null,
    val maxParticipants: Int,
    val photo: String? = null,
)

@Serializable
data class ServiceSlotListDto(val items: List<ServiceSlotDto>)

@Serializable
data class ServiceSlotDto(
    val id: String,
    val serviceId: String,
    val startsAt: String,
    val capacity: Int,
    val remaining: Int,
    val active: Boolean = true,
)

@Serializable
data class CreateServiceBookingDto(
    val slotId: String,
    val participants: Int = 1,
    val specialInstructions: String? = null,
)

@Serializable
data class ServiceBookingListDto(val items: List<ServiceBookingDto>)

@Serializable
data class ServiceBriefDto(val id: String, val name: String)

@Serializable
data class ServiceBookingDto(
    val id: String,
    val bookingId: String,
    val slotId: String? = null,
    val startsAt: String,
    val status: String,
    val priceSnapshotVnd: Long,
    val participants: Int = 1,
    val specialInstructions: String? = null,
    val cancelReason: String? = null,
    val serviceId: String? = null,
    val serviceName: String? = null,
    val service: ServiceBriefDto? = null,
)
