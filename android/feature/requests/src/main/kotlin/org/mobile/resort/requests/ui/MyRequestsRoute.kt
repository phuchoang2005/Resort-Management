package org.mobile.resort.requests.ui

import androidx.compose.runtime.Composable

@Composable
fun MyRequestsRoute(
    viewModel: MyRequestsViewModel,
    onCreateRequest: () -> Unit,
    onOpenRequest: (String) -> Unit,
) {
    MyRequestsScreen(
        uiState = viewModel.uiState,
        onRefresh = viewModel::load,
        onCreateRequest = onCreateRequest,
        onOpenRequest = onOpenRequest,
    )
}
