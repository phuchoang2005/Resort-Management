package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

@Composable
fun StaffServicesRoute(
    viewModel: StaffServicesViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    StaffServicesScreen(
        uiState = uiState,
        onFilterSelected = { viewModel.setFilter(it) },
        onCompleteService = { viewModel.completeService(it) },
        onRefresh = { viewModel.loadServices() },
        modifier = modifier
    )
}
