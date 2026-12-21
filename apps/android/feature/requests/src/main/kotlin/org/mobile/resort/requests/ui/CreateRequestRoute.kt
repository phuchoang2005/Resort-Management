package org.mobile.resort.requests.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun CreateRequestRoute(
    viewModel: CreateRequestViewModel,
    onBack: () -> Unit,
    onRequestCreated: (String, String) -> Unit,
) {
    val created = viewModel.uiState.created
    LaunchedEffect(created?.id) {
        created?.let {
            onRequestCreated(it.bookingId, it.id)
            viewModel.consumeCreatedRequest()
        }
    }
    CreateRequestScreen(
        uiState = viewModel.uiState,
        onSelectBooking = viewModel::selectBooking,
        onSelectType = viewModel::selectType,
        onDescriptionChange = viewModel::updateDescription,
        onTransferChange = viewModel::updateTransfer,
        onRetry = viewModel::load,
        onRetryPlaces = viewModel::loadPlaces,
        onBack = onBack,
        onSubmit = viewModel::submit,
    )
}
