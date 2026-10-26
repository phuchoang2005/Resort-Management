package org.mobile.resort.staff.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.RoomService
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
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
        containerColor = ResortColors.Background,
        bottomBar = {
            NavigationBar(
                containerColor = ResortColors.Surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.ConfirmationNumber, contentDescription = "Đặt phòng") },
                    label = { Text("Đặt phòng", fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ResortColors.PrimaryTeal,
                        selectedTextColor = ResortColors.PrimaryTeal,
                        indicatorColor = ResortColors.PrimaryContainer,
                        unselectedIconColor = ResortColors.TextSecondary,
                        unselectedTextColor = ResortColors.TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.MeetingRoom, contentDescription = "Buồng phòng") },
                    label = { Text("Buồng phòng", fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ResortColors.PrimaryTeal,
                        selectedTextColor = ResortColors.PrimaryTeal,
                        indicatorColor = ResortColors.PrimaryContainer,
                        unselectedIconColor = ResortColors.TextSecondary,
                        unselectedTextColor = ResortColors.TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.RoomService, contentDescription = "Dịch vụ") },
                    label = { Text("Dịch vụ", fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ResortColors.PrimaryTeal,
                        selectedTextColor = ResortColors.PrimaryTeal,
                        indicatorColor = ResortColors.PrimaryContainer,
                        unselectedIconColor = ResortColors.TextSecondary,
                        unselectedTextColor = ResortColors.TextSecondary
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.CleaningServices, contentDescription = "Yêu cầu") },
                    label = { Text("Yêu cầu", fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ResortColors.PrimaryTeal,
                        selectedTextColor = ResortColors.PrimaryTeal,
                        indicatorColor = ResortColors.PrimaryContainer,
                        unselectedIconColor = ResortColors.TextSecondary,
                        unselectedTextColor = ResortColors.TextSecondary
                    )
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
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "StaffTabTransition"
            ) { tabIndex ->
                when (tabIndex) {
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
}

@Preview(showBackground = true)
@Composable
fun StaffHomeScreenPreview() {
    MaterialTheme {
        StaffHomeScreen(repository = DefaultStaffRepository())
    }
}
