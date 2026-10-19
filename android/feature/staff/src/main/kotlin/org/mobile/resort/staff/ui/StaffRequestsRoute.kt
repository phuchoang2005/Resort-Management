package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

@Composable
fun StaffRequestsRoute(
    viewModel: StaffRequestsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    StaffRequestsScreen(
        uiState = uiState,
        onFilterSelected = { viewModel.setFilter(it) },
        onClaimRequest = { viewModel.claimRequest(it) },
        onCompleteRequest = { viewModel.completeRequest(it) },
        onRefresh = { viewModel.loadRequests() },
        modifier = modifier
    )
}
