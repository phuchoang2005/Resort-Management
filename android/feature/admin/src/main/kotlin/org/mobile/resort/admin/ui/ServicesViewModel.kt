package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.ServiceInputDto

class ServicesViewModel(private val repository: AdminRepository) : AdminCatalogViewModel<org.mobile.resort.core.network.dto.AdminServiceDto>(repository::services) {
    fun save(id: String?, input: ServiceInputDto) = save { repository.saveService(id, input) }
}
