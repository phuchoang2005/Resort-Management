package org.mobile.resort.admin.ui

import androidx.compose.runtime.Composable

@Composable
fun ServiceSlotsRoute(viewModel: ServiceSlotsViewModel) =
    ServiceSlotsScreen(viewModel.uiState, viewModel::load, viewModel::save)
