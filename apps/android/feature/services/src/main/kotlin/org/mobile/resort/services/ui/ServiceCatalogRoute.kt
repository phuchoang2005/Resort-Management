package org.mobile.resort.services.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.mobile.resort.services.data.FakeServiceCatalogDemoRepository
import org.mobile.resort.services.data.ServiceWorkflowDemoRepositoryProvider

@Composable
fun ServiceCatalogRoute() {
    val workflow = remember { ServiceWorkflowDemoRepositoryProvider.instance }
    val vm: ServiceCatalogViewModel = viewModel(factory = viewModelFactory {
        initializer { ServiceCatalogViewModel(FakeServiceCatalogDemoRepository(), workflow, workflow) }
    })
    val state by vm.state.collectAsStateWithLifecycle()
    var showHistory by remember { mutableStateOf(false) }
    if (showHistory) {
        ServiceBookingDetailRoute(
            onBack = { showHistory = false; vm.retrySlots() }, repository = workflow,
        )
    } else {
        ServiceCatalogScreen(
            state, vm::loadServices, vm::selectService, vm::selectDate,
            vm::selectSlot, vm::retrySlots, vm::createBooking,
            onOpenHistory = { showHistory = true },
            onCategorySelected = vm::selectCategory,
            onParticipantsChanged = vm::selectParticipants,
            onInstructionsChanged = vm::updateSpecialInstructions,
        )
    }
}
