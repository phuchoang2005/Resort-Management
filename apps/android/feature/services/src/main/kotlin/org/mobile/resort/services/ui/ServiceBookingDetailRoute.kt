package org.mobile.resort.services.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.mobile.resort.services.data.ServiceRepository
import org.mobile.resort.services.data.ServiceWorkflowDemoRepositoryProvider

@Composable
fun ServiceBookingDetailRoute(
    onBack: () -> Unit,
    repository: ServiceRepository = ServiceWorkflowDemoRepositoryProvider.instance,
) {
    val vm: ServiceBookingDetailViewModel =
        viewModel(
            factory =
                viewModelFactory {
                    initializer { ServiceBookingDetailViewModel(repository) }
                }
        )
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.refresh() }
    ServiceBookingDetailScreen(state, onBack, vm::refresh, vm::cancelBooking)
}
