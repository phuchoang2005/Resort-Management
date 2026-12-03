package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.RoomTypeInputDto
import org.mobile.resort.core.network.dto.RoomTypeDto

class RoomTypesViewModel(private val repository: AdminRepository) : AdminCatalogViewModel<RoomTypeDto>(repository::liveRoomTypes) {
    fun save(id: String?, input: RoomTypeInputDto) = save { repository.liveSaveRoomType(id, input) }
}
