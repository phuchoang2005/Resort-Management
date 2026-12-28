package org.mobile.resort.admin.data

import org.mobile.resort.core.network.dto.AdminRoomDto
import org.mobile.resort.core.network.dto.AdminServiceDto
import org.mobile.resort.core.network.dto.AdminServiceSlotDto
import org.mobile.resort.core.network.dto.CreateStaffAccountDto
import org.mobile.resort.core.network.dto.RoomInputDto
import org.mobile.resort.core.network.dto.RoomTypeDto
import org.mobile.resort.core.network.dto.RoomTypeInputDto
import org.mobile.resort.core.network.dto.ServiceInputDto
import org.mobile.resort.core.network.dto.ServiceSlotInputDto
import org.mobile.resort.core.network.dto.StaffAccountDto
import org.mobile.resort.core.network.dto.UpdateStaffAccountDto

interface AdminRepository {
    suspend fun places(): List<org.mobile.resort.core.network.dto.AdminPlaceDto>

    suspend fun roomTypes(): List<RoomTypeDto>

    suspend fun saveRoomType(id: String?, input: RoomTypeInputDto): RoomTypeDto

    suspend fun saveRoomTypePhoto(id: String, jpeg: ByteArray)

    suspend fun rooms(): List<AdminRoomDto>

    suspend fun saveRoom(id: String?, input: RoomInputDto): AdminRoomDto

    suspend fun services(): List<AdminServiceDto>

    suspend fun saveService(id: String?, input: ServiceInputDto): AdminServiceDto

    suspend fun saveServicePhoto(id: String, jpeg: ByteArray)

    suspend fun serviceSlots(): List<AdminServiceSlotDto>

    suspend fun saveServiceSlot(id: String?, input: ServiceSlotInputDto): AdminServiceSlotDto

    suspend fun staff(): List<StaffAccountDto>

    suspend fun createStaff(input: CreateStaffAccountDto): StaffAccountDto

    suspend fun updateStaff(id: String, input: UpdateStaffAccountDto): StaffAccountDto
}
