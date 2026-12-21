package org.mobile.resort.requests.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun MyRequestsRoute(
    viewModel: MyRequestsViewModel,
    onCreateRequest: (String, Boolean) -> Unit,
    onOpenRequest: (String, String) -> Unit,
    onMessage: (String?) -> Unit,
) {
    LaunchedEffect(viewModel) { viewModel.load() }
    MyRequestsScreen(
        uiState = viewModel.uiState,
        onRefresh = viewModel::load,
        onSelectBooking = viewModel::selectBooking,
        onCreateRequest = onCreateRequest,
        onOpenRequest = onOpenRequest,
        onMessage = onMessage,
    )
}
