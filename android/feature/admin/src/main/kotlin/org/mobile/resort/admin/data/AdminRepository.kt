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
    suspend fun liveRoomTypes(): List<RoomTypeDto> = roomTypes()
    suspend fun liveSaveRoomType(id: String?, input: RoomTypeInputDto): RoomTypeDto = saveRoomType(id, input)
    suspend fun liveRooms(): List<AdminRoomDto> = rooms()
    suspend fun liveSaveRoom(id: String?, input: RoomInputDto): AdminRoomDto = saveRoom(id, input)
    fun roomTypes(): List<RoomTypeDto>
    fun saveRoomType(id: String?, input: RoomTypeInputDto): RoomTypeDto

    fun rooms(): List<AdminRoomDto>
    fun saveRoom(id: String?, input: RoomInputDto): AdminRoomDto

    fun services(): List<AdminServiceDto>
    fun saveService(id: String?, input: ServiceInputDto): AdminServiceDto

    fun serviceSlots(): List<AdminServiceSlotDto>
    fun saveServiceSlot(id: String?, input: ServiceSlotInputDto): AdminServiceSlotDto

    fun staff(): List<StaffAccountDto>
    fun createStaff(input: CreateStaffAccountDto): StaffAccountDto
    fun updateStaff(id: String, input: UpdateStaffAccountDto): StaffAccountDto
}
