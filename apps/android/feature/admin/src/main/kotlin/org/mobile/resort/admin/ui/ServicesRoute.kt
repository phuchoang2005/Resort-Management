package org.mobile.resort.admin.ui

import androidx.compose.runtime.Composable

@Composable
fun ServicesRoute(viewModel: ServicesViewModel) = ServicesScreen(viewModel.uiState, viewModel::load, viewModel::save)
