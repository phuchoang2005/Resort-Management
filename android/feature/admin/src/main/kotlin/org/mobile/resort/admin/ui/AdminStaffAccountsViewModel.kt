package org.mobile.resort.admin.ui

import org.mobile.resort.admin.data.AdminRepository
import org.mobile.resort.core.network.dto.CreateStaffAccountDto
import org.mobile.resort.core.network.dto.UpdateStaffAccountDto
import org.mobile.resort.core.network.dto.StaffAccountDto

class AdminStaffAccountsViewModel(private val repository: AdminRepository) : AdminCatalogViewModel<StaffAccountDto>(repository::staff) {
    fun create(input: CreateStaffAccountDto) = save { repository.createStaff(input) }
    fun update(id: String, input: UpdateStaffAccountDto) = save { repository.updateStaff(id, input) }
}
