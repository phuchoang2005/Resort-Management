package org.mobile.resort.core.network.dto

import org.mobile.resort.core.model.RoomStatus

@kotlinx.serialization.Serializable
data class AdminListDto<T>(
    val items: List<T>,
)

@kotlinx.serialization.Serializable
data class RoomTypeDto(
    val id: String,
    val name: String,
    val description: String?,
    val capacity: Int,
    val nightlyPriceVnd: Long,
    val active: Boolean,
    val photo: String? = null,
)

@kotlinx.serialization.Serializable
data class RoomTypeInputDto(
    val name: String,
    val description: String?,
    val capacity: Int,
    val nightlyPriceVnd: Long,
    val active: Boolean,
)

@kotlinx.serialization.Serializable
data class AdminRoomDto(
    val id: String,
    val number: String,
    val roomTypeId: String,
    val status: RoomStatus,
    val active: Boolean,
)

@kotlinx.serialization.Serializable
data class RoomInputDto(
    val number: String,
    val roomTypeId: String,
    val status: RoomStatus,
    val active: Boolean,
)

@kotlinx.serialization.Serializable
data class AdminServiceDto(
    val id: String,
    val name: String,
    val description: String?,
    val priceVnd: Long,
    val active: Boolean,
    val category: String = "STANDARD",
    val meetingPlaceId: String? = null,
    val maxParticipants: Int = 1,
    val photo: String? = null,
)

@kotlinx.serialization.Serializable
data class ServiceInputDto(
    val name: String,
    val description: String?,
    val priceVnd: Long,
    val active: Boolean,
    val category: String = "STANDARD",
    val meetingPlaceId: String? = null,
    val maxParticipants: Int = 1,
)

@kotlinx.serialization.Serializable
data class AdminServiceSlotDto(
    val id: String,
    val serviceId: String,
    val startsAt: String,
    val capacity: Int,
    val remaining: Int,
    val active: Boolean,
)

@kotlinx.serialization.Serializable
data class ServiceSlotInputDto(
    val serviceId: String,
    val startsAt: String,
    val capacity: Int,
    val active: Boolean,
)

@kotlinx.serialization.Serializable
data class StaffAccountDto(
    val id: String,
    val fullName: String,
    val email: String,
    val active: Boolean,
)

@kotlinx.serialization.Serializable
data class CreateStaffAccountDto(
    val fullName: String,
    val email: String,
    val initialPassword: String,
    val active: Boolean,
)

@kotlinx.serialization.Serializable
data class UpdateStaffAccountDto(
    val fullName: String,
    val active: Boolean,
)

@kotlinx.serialization.Serializable
data class AdminPlaceDto(val id: String, val name: String)
