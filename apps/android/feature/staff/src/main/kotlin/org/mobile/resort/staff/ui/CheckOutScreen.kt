package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mobile.resort.staff.ui.components.CheckOutActionButton
import org.mobile.resort.staff.ui.components.CheckOutBalanceCard
import org.mobile.resort.staff.ui.components.CheckOutChecklistCard
import org.mobile.resort.staff.ui.components.CheckOutGuestCard
import org.mobile.resort.staff.ui.components.CheckOutRoomAlert
import org.mobile.resort.staff.ui.components.CheckOutSuccessDialog
import org.mobile.resort.staff.ui.components.StaffTopAppBar
import org.mobile.resort.staff.ui.model.dummyReadyCheckOut

@Composable
fun CheckOutScreen(
    uiState: CheckOutUiState,
    onToggleKeyCard: (Boolean) -> Unit,
    onToggleRoomInspected: (Boolean) -> Unit,
    onToggleMinibar: (Boolean) -> Unit,
    onConfirmCheckOut: () -> Unit,
    onNavigateToInvoice: () -> Unit,
    onDismissSuccess: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            StaffTopAppBar("Trả phòng", onBack, "Kiểm tra công nợ và thu hồi thẻ phòng")
        },
        bottomBar = {
            uiState.checkOutItem?.let { item ->
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(modifier = Modifier.padding(16.dp)) {
                        CheckOutActionButton(
                            canCheckOut = uiState.canConfirmCheckOut,
                            isPaidInFull = item.isPaidInFull,
                            hasPendingServices = item.pendingServicesCount > 0,
                            onConfirmCheckOut = onConfirmCheckOut
                        )
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                uiState.checkOutItem != null -> {
                    val item = uiState.checkOutItem
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item { CheckOutGuestCard(item = item) }
                        item {
                            CheckOutBalanceCard(
                                item = item,
                                onNavigateToInvoice = onNavigateToInvoice
                            )
                        }
                        item {
                            CheckOutChecklistCard(
                                keyCardReturned = uiState.keyCardReturned,
                                roomInspected = uiState.roomInspected,
                                minibarSettled = uiState.minibarSettled,
                                onToggleKeyCard = onToggleKeyCard,
                                onToggleRoomInspected = onToggleRoomInspected,
                                onToggleMinibar = onToggleMinibar
                            )
                        }
                        item { CheckOutRoomAlert() }
                    }
                }

                else -> {
                    Text(
                        text = "Không tìm thấy thông tin lượt đặt phòng",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            if (uiState.isSuccess && uiState.checkOutItem != null) {
                CheckOutSuccessDialog(
                    roomNumber = uiState.checkOutItem.roomNumber,
                    guestName = uiState.checkOutItem.guestName,
                    onDismiss = onDismissSuccess
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CheckOutScreenPreview() {
    var state by remember {
        mutableStateOf(
            CheckOutUiState(
                checkOutItem = dummyReadyCheckOut,
                keyCardReturned = true,
                roomInspected = true,
                minibarSettled = true
            )
        )
    }

    MaterialTheme {
        CheckOutScreen(
            uiState = state,
            onToggleKeyCard = { state = state.copy(keyCardReturned = it) },
            onToggleRoomInspected = { state = state.copy(roomInspected = it) },
            onToggleMinibar = { state = state.copy(minibarSettled = it) },
            onConfirmCheckOut = { state = state.copy(isSuccess = true) },
            onNavigateToInvoice = {},
            onDismissSuccess = { state = state.copy(isSuccess = false) },
            onBack = {}
        )
    }
}
