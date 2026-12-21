package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.RoomInputDto
import org.mobile.resort.core.network.dto.AdminRoomDto

class RoomsViewModel(private val repository: AdminRepository) : AdminCatalogViewModel<AdminRoomDto>(repository::liveRooms) {
    fun save(id: String?, input: RoomInputDto) = save { repository.liveSaveRoom(id, input) }
}
