package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.RoomInputDto

class RoomsViewModel(private val repository: AdminRepository) : AdminCatalogViewModel<org.mobile.resort.core.network.dto.AdminRoomDto>(repository::rooms) {
    fun save(id: String?, input: RoomInputDto) = save { repository.saveRoom(id, input) }
}
