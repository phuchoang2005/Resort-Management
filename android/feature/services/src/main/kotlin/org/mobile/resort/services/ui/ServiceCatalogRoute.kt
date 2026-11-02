package org.mobile.resort.services.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.mobile.resort.services.data.FakeServiceCatalogDemoRepository

@Composable
fun ServiceCatalogRoute() {
    val viewModel: ServiceCatalogViewModel = viewModel(factory = viewModelFactory {
        initializer { ServiceCatalogViewModel(FakeServiceCatalogDemoRepository()) }
    })
    val state by viewModel.state.collectAsStateWithLifecycle()
    ServiceCatalogScreen(state, viewModel::loadServices)
}
