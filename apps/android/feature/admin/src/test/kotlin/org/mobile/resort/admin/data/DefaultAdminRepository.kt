package org.mobile.resort.admin.data

import org.mobile.resort.core.model.RoomStatus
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

class DefaultAdminRepository : AdminRepository {
    override suspend fun places() = emptyList<org.mobile.resort.core.network.dto.AdminPlaceDto>()

    private val lock = Any()
    private val roomTypes =
        mutableListOf(RoomTypeDto(ROOM_TYPE_ID, "Deluxe Garden", "Phòng hướng vườn", 2, 900_000, true))
    private val rooms = mutableListOf(AdminRoomDto(ROOM_ID, "A101", ROOM_TYPE_ID, RoomStatus.AVAILABLE, true))
    private val services =
        mutableListOf(AdminServiceDto(SERVICE_ID, "Massage thư giãn", "Liệu trình 60 phút", 500_000, true))
    private val slots = mutableListOf(AdminServiceSlotDto(SLOT_ID, SERVICE_ID, "2026-10-28T14:00:00+07:00", 4, 3, true))
    private val staff = mutableListOf(StaffAccountDto(STAFF_ID, "Trần Bình", "binh.staff@resort.demo", true))
    private var nextId = 1

    override suspend fun roomTypes(): List<RoomTypeDto> = synchronized(lock) { roomTypes.toList() }

    override suspend fun saveRoomType(id: String?, input: RoomTypeInputDto): RoomTypeDto =
        synchronized(lock) {
            validateRoomType(input)
            val result =
                RoomTypeDto(
                    id ?: newId(),
                    input.name.trim(),
                    input.description?.trim()?.ifBlank { null },
                    input.capacity,
                    input.nightlyPriceVnd,
                    input.active,
                )
            roomTypes.replaceOrAdd(id, result)
            result
        }

    override suspend fun saveRoomTypePhoto(id: String, jpeg: ByteArray) = Unit

    override suspend fun rooms(): List<AdminRoomDto> = synchronized(lock) { rooms.toList() }

    override suspend fun saveRoom(id: String?, input: RoomInputDto): AdminRoomDto =
        synchronized(lock) {
            if (input.number.isBlank()) throw AdminValidationException("Số phòng là bắt buộc.")
            if (roomTypes.none { it.id == input.roomTypeId })
                throw AdminValidationException("Chọn một loại phòng hợp lệ.")
            val existing = id?.let { target -> rooms.firstOrNull { it.id == target } }
            if (
                existing?.status in setOf(RoomStatus.OCCUPIED, RoomStatus.DIRTY) &&
                    input.status == RoomStatus.MAINTENANCE
            ) {
                throw AdminValidationException("Không thể chuyển phòng đang có khách hoặc đang bẩn sang bảo trì.")
            }
            val result = AdminRoomDto(id ?: newId(), input.number.trim(), input.roomTypeId, input.status, input.active)
            rooms.replaceOrAdd(id, result)
            result
        }

    override suspend fun services(): List<AdminServiceDto> = synchronized(lock) { services.toList() }

    override suspend fun saveService(id: String?, input: ServiceInputDto): AdminServiceDto =
        synchronized(lock) {
            if (input.name.isBlank()) throw AdminValidationException("Tên dịch vụ là bắt buộc.")
            if (input.priceVnd <= 0) throw AdminValidationException("Giá dịch vụ phải lớn hơn 0 VND.")
            val result =
                AdminServiceDto(
                    id ?: newId(),
                    input.name.trim(),
                    input.description?.trim()?.ifBlank { null },
                    input.priceVnd,
                    input.active,
                )
            services.replaceOrAdd(id, result)
            result
        }

    override suspend fun saveServicePhoto(id: String, jpeg: ByteArray) = Unit

    override suspend fun serviceSlots(): List<AdminServiceSlotDto> = synchronized(lock) { slots.toList() }

    override suspend fun saveServiceSlot(id: String?, input: ServiceSlotInputDto): AdminServiceSlotDto =
        synchronized(lock) {
            if (services.none { it.id == input.serviceId }) throw AdminValidationException("Chọn một dịch vụ hợp lệ.")
            if (!ISO_OFFSET_DATE_TIME.matches(input.startsAt))
                throw AdminValidationException("Khung giờ phải là ISO 8601 có offset.")
            if (input.capacity <= 0) throw AdminValidationException("Sức chứa phải lớn hơn 0.")
            val existing = id?.let { target -> slots.firstOrNull { it.id == target } }
            val remaining = existing?.remaining?.coerceAtMost(input.capacity) ?: input.capacity
            if (existing != null && input.capacity < existing.capacity - existing.remaining) {
                throw AdminValidationException("Sức chứa không thể thấp hơn lượt đã xác nhận.")
            }
            val result =
                AdminServiceSlotDto(
                    id ?: newId(),
                    input.serviceId,
                    input.startsAt,
                    input.capacity,
                    remaining,
                    input.active,
                )
            slots.replaceOrAdd(id, result)
            result
        }

    override suspend fun staff(): List<StaffAccountDto> = synchronized(lock) { staff.toList() }

    override suspend fun createStaff(input: CreateStaffAccountDto): StaffAccountDto =
        synchronized(lock) {
            if (input.fullName.isBlank()) throw AdminValidationException("Tên nhân viên là bắt buộc.")
            if (!EMAIL.matches(input.email)) throw AdminValidationException("Email nhân viên không hợp lệ.")
            if (input.initialPassword.length < 8)
                throw AdminValidationException("Mật khẩu khởi tạo cần ít nhất 8 ký tự.")
            if (staff.any { it.email.equals(input.email.trim(), ignoreCase = true) })
                throw AdminValidationException("Email nhân viên đã tồn tại.")
            StaffAccountDto(newId(), input.fullName.trim(), input.email.trim(), input.active).also(staff::add)
        }

    override suspend fun updateStaff(id: String, input: UpdateStaffAccountDto): StaffAccountDto =
        synchronized(lock) {
            if (input.fullName.isBlank()) throw AdminValidationException("Tên nhân viên là bắt buộc.")
            val index = staff.indexOfFirst { it.id == id }
            if (index < 0) throw AdminValidationException("Không tìm thấy nhân viên.")
            staff[index].copy(fullName = input.fullName.trim(), active = input.active).also { staff[index] = it }
        }

    private fun validateRoomType(input: RoomTypeInputDto) {
        if (input.name.isBlank()) throw AdminValidationException("Tên loại phòng là bắt buộc.")
        if (input.capacity <= 0) throw AdminValidationException("Sức chứa phải lớn hơn 0.")
        if (input.nightlyPriceVnd <= 0) throw AdminValidationException("Giá một đêm phải lớn hơn 0 VND.")
    }

    private fun <T : Any> MutableList<T>.replaceOrAdd(id: String?, value: T) {
        val index = id?.let { target -> indexOfFirst { item -> itemId(item) == target } } ?: -1
        if (index >= 0) this[index] = value else add(value)
    }

    private fun itemId(item: Any): String =
        when (item) {
            is RoomTypeDto -> item.id
            is AdminRoomDto -> item.id
            is AdminServiceDto -> item.id
            is AdminServiceSlotDto -> item.id
            else -> error("Unsupported admin catalog item")
        }

    private fun newId(): String = "00000000-0000-4000-8000-${nextId++.toString().padStart(12, '0')}"

    private companion object {
        const val ROOM_TYPE_ID = "44444444-4444-4444-8444-444444444444"
        const val ROOM_ID = "55555555-5555-4555-8555-555555555555"
        const val SERVICE_ID = "66666666-6666-4666-8666-666666666666"
        const val SLOT_ID = "77777777-7777-4777-8777-777777777777"
        const val STAFF_ID = "22222222-2222-4222-8222-222222222222"
        val EMAIL = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        val ISO_OFFSET_DATE_TIME = Regex("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}[+-]\\d{2}:\\d{2}$")
    }
}
