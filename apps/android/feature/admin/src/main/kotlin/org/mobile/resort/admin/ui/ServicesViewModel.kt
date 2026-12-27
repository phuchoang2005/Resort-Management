package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.ServiceInputDto
import org.mobile.resort.core.network.dto.AdminServiceDto

class ServicesViewModel(private val repository: AdminRepository) : AdminCatalogViewModel<AdminServiceDto>(repository::services, { repository.places().map { AdminOption(it.id, it.name) } }) {
    fun save(id: String?, input: ServiceInputDto, photo: ByteArray?) = save(
        uploadPhoto = photo?.let { jpeg -> { saved -> repository.saveServicePhoto(saved.id, jpeg) } },
    ) { repository.saveService(id, input) }
}
