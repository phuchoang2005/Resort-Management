package org.mobile.resort.core.network.dto

import org.mobile.resort.core.model.RoomStatus

data class AdminListDto<T>(
    val items: List<T>,
)

data class RoomTypeDto(
    val id: String,
    val name: String,
    val description: String?,
    val capacity: Int,
    val nightlyPriceVnd: Long,
    val active: Boolean,
)

data class RoomTypeInputDto(
    val name: String,
    val description: String?,
    val capacity: Int,
    val nightlyPriceVnd: Long,
    val active: Boolean,
)

data class AdminRoomDto(
    val id: String,
    val number: String,
    val roomTypeId: String,
    val status: RoomStatus,
    val active: Boolean,
)

data class RoomInputDto(
    val number: String,
    val roomTypeId: String,
    val status: RoomStatus,
    val active: Boolean,
)

data class AdminServiceDto(
    val id: String,
    val name: String,
    val description: String?,
    val priceVnd: Long,
    val active: Boolean,
)

data class ServiceInputDto(
    val name: String,
    val description: String?,
    val priceVnd: Long,
    val active: Boolean,
)

data class AdminServiceSlotDto(
    val id: String,
    val serviceId: String,
    val startsAt: String,
    val capacity: Int,
    val remaining: Int,
    val active: Boolean,
)

data class ServiceSlotInputDto(
    val serviceId: String,
    val startsAt: String,
    val capacity: Int,
    val active: Boolean,
)

data class StaffAccountDto(
    val id: String,
    val fullName: String,
    val email: String,
    val active: Boolean,
)

data class CreateStaffAccountDto(
    val fullName: String,
    val email: String,
    val initialPassword: String,
    val active: Boolean,
)

data class UpdateStaffAccountDto(
    val fullName: String,
    val active: Boolean,
)
