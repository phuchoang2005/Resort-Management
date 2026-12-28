package org.mobile.resort.requests.ui

import androidx.compose.runtime.Composable

@Composable
fun RequestDetailRoute(viewModel: RequestDetailViewModel, onBack: () -> Unit) {
    RequestDetailScreen(
        uiState = viewModel.uiState,
        onBack = onBack,
        onReload = viewModel::load,
        onCancel = viewModel::cancel,
    )
}
