package org.mobile.resort.services.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.mobile.resort.services.data.CustomServiceRepository

@Composable
internal fun CustomServiceRequestsRoute(
    repository: CustomServiceRepository?, bookingId: String?, serviceId: String?,
    checkedIn: Boolean, onBack: () -> Unit,
) {
    if (repository == null) {
        CustomServiceRequestsUnavailableScreen("TV1 cần nối CustomServiceRepository từ AppContainer.", onBack)
        return
    }
    if (bookingId.isNullOrBlank()) {
        CustomServiceRequestsUnavailableScreen("Không tìm thấy kỳ lưu trú để xem yêu cầu.", onBack)
        return
    }
    val vm: CustomServiceRequestsViewModel = viewModel(key = "custom-$bookingId-$checkedIn-${serviceId.orEmpty()}", factory = viewModelFactory {
        initializer { CustomServiceRequestsViewModel(repository, bookingId, serviceId, checkedIn) }
    })
    val state by vm.state.collectAsStateWithLifecycle()
    CustomServiceRequestsScreen(state, checkedIn, onBack, vm::refresh, vm::updateDescription,
        vm::updatePreferredAt, vm::updateParticipants, vm::submit, vm::accept, vm::decline)
}
