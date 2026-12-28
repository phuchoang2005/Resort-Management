package org.mobile.resort.services.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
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
    customServiceRepository: CustomServiceRepository,
) {
    val vm: ServiceCatalogViewModel =
        viewModel(
            factory =
                viewModelFactory {
                    initializer { ServiceCatalogViewModel(repository) }
                }
        )
    val state by vm.state.collectAsStateWithLifecycle()
    // Staff may check the guest in while this screen is in the background.
    LifecycleResumeEffect(vm) {
        vm.loadGuestContext()
        onPauseOrDispose {}
    }
    var showHistory by remember { mutableStateOf(false) }
    var showCustom by remember { mutableStateOf(false) }
    val closeSubScreen = {
        showCustom = false
        showHistory = false
        vm.retrySlots()
    }
    BackHandler(enabled = showCustom || showHistory, onBack = closeSubScreen)
    when {
        showCustom ->
            CustomServiceRequestsRoute(
                customServiceRepository,
                state.selectedBookingId,
                state.isGuestCheckedIn,
                closeSubScreen,
            )
        showHistory -> ServiceBookingDetailRoute(onBack = closeSubScreen, repository = repository)
        else ->
            ServiceCatalogScreen(
                state,
                {
                    vm.loadServices()
                    vm.loadGuestContext()
                },
                vm::selectService,
                vm::selectDate,
                vm::selectSlot,
                vm::retrySlots,
                vm::createBooking,
                onOpenHistory = { showHistory = true },
                onCategorySelected = vm::selectCategory,
                onParticipantsChanged = vm::selectParticipants,
                onInstructionsChanged = vm::updateSpecialInstructions,
                onOpenCustom = { showCustom = true },
            )
    }
}
