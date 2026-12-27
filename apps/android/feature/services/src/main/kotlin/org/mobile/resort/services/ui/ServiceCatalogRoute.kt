package org.mobile.resort.services.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.mobile.resort.services.data.CustomServiceRepository
import org.mobile.resort.services.data.ServiceRepository
import org.mobile.resort.services.data.ServiceWorkflowDemoRepositoryProvider

@Composable
fun ServiceCatalogRoute(
    repository: ServiceRepository = ServiceWorkflowDemoRepositoryProvider.instance,
    customServiceRepository: CustomServiceRepository? = null,
) {
    val vm: ServiceCatalogViewModel = viewModel(factory = viewModelFactory {
        initializer { ServiceCatalogViewModel(repository) }
    })
    val state by vm.state.collectAsStateWithLifecycle()
    var showHistory by remember { mutableStateOf(false) }
    var showCustom by remember { mutableStateOf(false) }
    when {
        showCustom -> CustomServiceRequestsRoute(customServiceRepository, state.selectedBookingId,
            state.selectedServiceId, state.isGuestCheckedIn, { showCustom = false; vm.retrySlots() })
        showHistory -> ServiceBookingDetailRoute(
            onBack = { showHistory = false; vm.retrySlots() }, repository = repository,
        )
        else -> Box(Modifier.fillMaxSize()) {
            ServiceCatalogScreen(state, { vm.loadServices(); vm.loadGuestContext() }, vm::selectService,
                vm::selectDate, vm::selectSlot, vm::retrySlots, vm::createBooking,
                onOpenHistory = { showHistory = true }, onCategorySelected = vm::selectCategory,
                onParticipantsChanged = vm::selectParticipants, onInstructionsChanged = vm::updateSpecialInstructions)
            Button(onClick = { showCustom = true },
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) { Text("Yêu cầu riêng") }
        }
    }
}
