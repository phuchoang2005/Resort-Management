
package org.mobile.resort.services.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.mobile.resort.services.data.FakeServiceCatalogDemoRepository
import org.mobile.resort.services.data.FakeServiceSlotDemoRepository

@Composable
fun ServiceCatalogRoute() {
    val vm: ServiceCatalogViewModel = viewModel(factory = viewModelFactory {
        initializer {
            ServiceCatalogViewModel(
                FakeServiceCatalogDemoRepository(),
                FakeServiceSlotDemoRepository(),
            )
        }
    })
    val state by vm.state.collectAsStateWithLifecycle()
    ServiceCatalogScreen(
        state, vm::loadServices, vm::selectService,
        vm::selectDate, vm::selectSlot, vm::retrySlots,
    )
}
