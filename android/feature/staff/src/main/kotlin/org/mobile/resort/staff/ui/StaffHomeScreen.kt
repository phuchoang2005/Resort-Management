package org.mobile.resort.staff.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import org.mobile.resort.staff.data.DefaultStaffRepository
import org.mobile.resort.staff.data.StaffRepository

@Composable
fun StaffHomeScreen(
    repository: StaffRepository,
    onNavigateToCheckIn: (String) -> Unit = {},
    onNavigateToInvoice: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val bookingsViewModel = remember(repository) { StaffBookingsViewModel(repository) }
    val roomStatusViewModel = remember(repository) { RoomStatusViewModel(repository) }
    val servicesViewModel = remember(repository) { StaffServicesViewModel(repository) }
    val requestsViewModel = remember(repository) { StaffRequestsViewModel(repository) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("📋") },
                    label = { Text("Đặt phòng") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Text("🚪") },
                    label = { Text("Buồng phòng") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Text("🛎️") },
                    label = { Text("Dịch vụ") }
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Text("🧹") },
                    label = { Text("Yêu cầu") }
                )
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> StaffBookingsRoute(
                    viewModel = bookingsViewModel,
                    onNavigateToCheckIn = onNavigateToCheckIn,
                    onNavigateToInvoice = onNavigateToInvoice
                )
                1 -> RoomStatusRoute(viewModel = roomStatusViewModel)
                2 -> StaffServicesRoute(viewModel = servicesViewModel)
                3 -> StaffRequestsRoute(viewModel = requestsViewModel)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun StaffHomeScreenPreview() {
    MaterialTheme {
        StaffHomeScreen(repository = DefaultStaffRepository())
    }
}
