package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.AdminRoomDto
import org.mobile.resort.core.network.dto.RoomInputDto

class RoomsViewModel(private val repository: AdminRepository) :
    AdminCatalogViewModel<AdminRoomDto>(
        repository::rooms,
        { repository.roomTypes().map { AdminOption(it.id, it.name) } },
    ) {
    fun save(id: String?, input: RoomInputDto) = save { repository.saveRoom(id, input) }
}
