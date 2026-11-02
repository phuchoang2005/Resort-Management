package org.mobile.resort.admin.ui

import androidx.compose.runtime.Composable

@Composable
fun RoomsRoute(viewModel: RoomsViewModel) = RoomsScreen(viewModel.uiState, viewModel::load, viewModel::save)
