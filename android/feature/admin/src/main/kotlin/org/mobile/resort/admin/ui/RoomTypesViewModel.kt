package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.RoomTypeInputDto

class RoomTypesViewModel(private val repository: AdminRepository) : AdminCatalogViewModel<org.mobile.resort.core.network.dto.RoomTypeDto>(repository::roomTypes) {
    fun save(id: String?, input: RoomTypeInputDto) = save { repository.saveRoomType(id, input) }
}
