package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.staff.ui.components.CheckInChecklistCard
import org.mobile.resort.staff.ui.components.CheckInGuestCard
import org.mobile.resort.staff.ui.components.CheckInRoomAlert
import org.mobile.resort.staff.ui.components.CheckInRoomCard
import org.mobile.resort.staff.ui.components.CheckInSuccessDialog
import org.mobile.resort.staff.ui.components.StaffTopAppBar
import org.mobile.resort.staff.ui.model.dummyStaffBookings
import org.mobile.resort.staff.ui.model.dummyStaffRoom

@Composable
fun CheckInScreen(
    uiState: CheckInUiState,
    onConfirmCheckIn: () -> Unit,
    onBack: () -> Unit,
    onNavigateToInvoice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = { StaffTopAppBar("Nhận phòng", onBack) },
        modifier = modifier
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                uiState.booking?.let { CheckInGuestCard(booking = it) }
                uiState.room?.let { CheckInRoomCard(room = it) }

                if (uiState.room != null && uiState.room.status != RoomStatus.AVAILABLE) {
                    CheckInRoomAlert(roomStatus = uiState.room.status)
                }

                CheckInChecklistCard()

                if (uiState.errorMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                val isRoomReady = uiState.room?.status == RoomStatus.AVAILABLE
                Button(
                    onClick = onConfirmCheckIn,
                    enabled = isRoomReady && !uiState.isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(text = "Xác nhận nhận phòng")
                }
            }
        }

        if (uiState.isSuccess) {
            CheckInSuccessDialog(
                onDismiss = onBack,
                onNavigateToInvoice = onNavigateToInvoice
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CheckInScreenPreview() {
    MaterialTheme {
        CheckInScreen(
            uiState = CheckInUiState(
                booking = dummyStaffBookings.first(),
                room = dummyStaffRoom
            ),
            onConfirmCheckIn = {},
            onBack = {},
            onNavigateToInvoice = {}
        )
    }
}
