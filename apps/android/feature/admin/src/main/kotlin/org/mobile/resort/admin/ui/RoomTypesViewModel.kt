package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.RoomTypeDto
import org.mobile.resort.core.network.dto.RoomTypeInputDto

class RoomTypesViewModel(private val repository: AdminRepository) :
    AdminCatalogViewModel<RoomTypeDto>(repository::roomTypes) {
    fun save(id: String?, input: RoomTypeInputDto, photo: ByteArray?) =
        save(uploadPhoto = photo?.let { jpeg -> { saved -> repository.saveRoomTypePhoto(saved.id, jpeg) } }) {
            repository.saveRoomType(id, input)
        }
}
