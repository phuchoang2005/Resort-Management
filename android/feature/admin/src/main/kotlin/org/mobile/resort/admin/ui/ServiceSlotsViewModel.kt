package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.ServiceSlotInputDto

class ServiceSlotsViewModel(private val repository: AdminRepository) : AdminCatalogViewModel<org.mobile.resort.core.network.dto.AdminServiceSlotDto>(repository::serviceSlots) {
    fun save(id: String?, input: ServiceSlotInputDto) = save { repository.saveServiceSlot(id, input) }
}
