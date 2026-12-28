package org.mobile.resort.admin.ui

import androidx.compose.runtime.Composable

@Composable
fun StaffAccountsRoute(viewModel: AdminStaffAccountsViewModel) =
    StaffAccountsScreen(viewModel.uiState, viewModel::load, viewModel::create, viewModel::update)
