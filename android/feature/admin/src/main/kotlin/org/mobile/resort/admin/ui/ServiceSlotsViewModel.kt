package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.ServiceSlotInputDto
import org.mobile.resort.core.network.dto.AdminServiceSlotDto

class ServiceSlotsViewModel(private val repository: AdminRepository) : AdminCatalogViewModel<AdminServiceSlotDto>(repository::serviceSlots) {
    fun save(id: String?, input: ServiceSlotInputDto) = save { repository.saveServiceSlot(id, input) }
}
