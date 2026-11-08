package org.mobile.resort.staff.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.mobile.resort.staff.ui.model.dummyReadyCheckOut

@Composable
fun CheckOutRoute(onBack: () -> Unit, onOpenInvoice: () -> Unit, onFinished: () -> Unit) {
    var state by remember {
        mutableStateOf(
            CheckOutUiState(
                checkOutItem = dummyReadyCheckOut,
                keyCardReturned = true,
                roomInspected = true,
                minibarSettled = true,
            ),
        )
    }
    CheckOutScreen(
        uiState = state,
        onToggleKeyCard = { state = state.copy(keyCardReturned = it) },
        onToggleRoomInspected = { state = state.copy(roomInspected = it) },
        onToggleMinibar = { state = state.copy(minibarSettled = it) },
        onConfirmCheckOut = { state = state.copy(isSuccess = true) },
        onNavigateToInvoice = onOpenInvoice,
        onDismissSuccess = onFinished,
        onBack = onBack,
    )
}
