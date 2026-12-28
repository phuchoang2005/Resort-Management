package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.AdminServiceSlotDto
import org.mobile.resort.core.network.dto.ServiceSlotInputDto

class ServiceSlotsViewModel(private val repository: AdminRepository) :
    AdminCatalogViewModel<AdminServiceSlotDto>(
        repository::serviceSlots,
        { repository.services().map { AdminOption(it.id, it.name) } },
    ) {
    fun save(id: String?, input: ServiceSlotInputDto) = save { repository.saveServiceSlot(id, input) }
}
