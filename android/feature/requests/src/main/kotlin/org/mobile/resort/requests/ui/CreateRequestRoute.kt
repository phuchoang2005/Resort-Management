package org.mobile.resort.requests.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

@Composable
fun CreateRequestRoute(
    viewModel: CreateRequestViewModel,
    onRequestCreated: (String) -> Unit,
) {
    val createdId = viewModel.uiState.createdRequestId
    LaunchedEffect(createdId) {
        createdId?.let {
            viewModel.consumeCreatedRequest()
            onRequestCreated(it)
        }
    }
    CreateRequestScreen(
        uiState = viewModel.uiState,
        onSelectBooking = viewModel::selectBooking,
        onSelectType = viewModel::selectType,
        onDescriptionChange = viewModel::updateDescription,
        onSubmit = viewModel::submit,
    )
}
