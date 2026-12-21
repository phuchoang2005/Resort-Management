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
    onLogout: () -> Unit,
    onMessages: (() -> Unit)? = null,
) = AdminHomeScreen(viewModel.uiState, onRoomTypes, onRooms, onServices, onServiceSlots, onStaff, onLogout, onMessages)
