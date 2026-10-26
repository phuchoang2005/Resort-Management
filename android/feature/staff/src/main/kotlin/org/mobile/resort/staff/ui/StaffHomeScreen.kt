package org.mobile.resort.staff.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.RoomService
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
            Column {
                HorizontalDivider(thickness = 1.dp, color = ResortColors.BorderSubtle)
                NavigationBar(
                    containerColor = ResortColors.SurfaceVariant,
                    tonalElevation = 0.dp
                ) {
                    val navColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ResortColors.PrimaryMoss,
                        selectedTextColor = ResortColors.PrimaryMoss,
                        indicatorColor = ResortColors.PrimaryMossBg,
                        unselectedIconColor = ResortColors.TextMuted,
                        unselectedTextColor = ResortColors.TextMuted
                    )

                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Outlined.ConfirmationNumber, contentDescription = "Đặt phòng") },
                        label = {
                            Text(
                                "Đặt phòng",
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == 0) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Outlined.MeetingRoom, contentDescription = "Buồng phòng") },
                        label = {
                            Text(
                                "Buồng phòng",
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == 1) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Outlined.RoomService, contentDescription = "Dịch vụ") },
                        label = {
                            Text(
                                "Dịch vụ",
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == 2) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = navColors
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Outlined.CleaningServices, contentDescription = "Yêu cầu") },
                        label = {
                            Text(
                                "Yêu cầu",
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == 3) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = navColors
                    )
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
