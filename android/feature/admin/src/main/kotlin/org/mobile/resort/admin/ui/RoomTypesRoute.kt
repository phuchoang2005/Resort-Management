package org.mobile.resort.admin.ui

import androidx.compose.runtime.Composable

@Composable
fun RoomTypesRoute(viewModel: RoomTypesViewModel) = RoomTypesScreen(viewModel.uiState, viewModel::load, viewModel::save)
