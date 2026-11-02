package org.mobile.resort.admin.ui

import androidx.compose.runtime.Composable

@Composable
fun AdminHomeRoute(
    viewModel: AdminHomeViewModel,
    onRoomTypes: () -> Unit,
    onRooms: () -> Unit,
    onServices: () -> Unit,
    onServiceSlots: () -> Unit,
    onStaff: () -> Unit,
) = AdminHomeScreen(viewModel.uiState, onRoomTypes, onRooms, onServices, onServiceSlots, onStaff)
