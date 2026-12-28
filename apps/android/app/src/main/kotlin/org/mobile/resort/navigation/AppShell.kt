package org.mobile.resort.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import org.mobile.resort.R
import org.mobile.resort.core.ui.BackButton

private data class GuestTab(val route: String, val label: String, val icon: Int, val selectedIcon: Int)

private val guestTabs =
    listOf(
        GuestTab(GUEST_EXPLORE, "Khám phá", R.drawable.ic_explore, R.drawable.ic_explore_filled),
        GuestTab(GUEST_STAYS, "Lưu trú", R.drawable.ic_bed, R.drawable.ic_bed_filled),
        GuestTab(GUEST_SERVICES, "Dịch vụ", R.drawable.ic_room_service, R.drawable.ic_room_service_filled),
        GuestTab(GUEST_SUPPORT, "Hỗ trợ", R.drawable.ic_support_agent, R.drawable.ic_support_agent_filled),
    )

private val screenTitles =
    mapOf(
        GUEST_PLACE_DETAIL to "Địa điểm",
        GUEST_STAY_SEARCH to "Tìm phòng",
        GUEST_STAY_DETAIL to "Chi tiết đơn",
        GUEST_STAY_INVOICE to "Hóa đơn",
        GUEST_REQUEST_CREATE to "Tạo yêu cầu hỗ trợ",
        GUEST_REQUEST_DETAIL to "Chi tiết yêu cầu",
        ADMIN_ROOM_TYPES to "Loại phòng",
        ADMIN_ROOMS to "Phòng",
        ADMIN_SERVICES to "Dịch vụ",
        ADMIN_SERVICE_SLOTS to "Khung dịch vụ",
        ADMIN_STAFF to "Nhân viên",
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppShell(
    navController: NavController,
    logout: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    val route = navController.currentBackStackEntryAsState().value?.destination?.route
    val tab = guestTabs.find { it.route == route }
    val isTab = tab != null
    val title =
        when (route) {
            GUEST_EXPLORE -> "Resort"
            ADMIN_HOME -> "Quản lý resort"
            else -> tab?.label ?: screenTitles[route]
        }
    val insetsHere = route?.startsWith("guest") == true || route?.startsWith("admin") == true
    Scaffold(
        topBar = {
            if (title != null)
                TopAppBar(
                    title = { Text(title) },
                    navigationIcon = {
                        if (route in screenTitles) BackButton { navController.navigateUp() }
                    },
                    actions = {
                        if (isTab)
                            IconButton(onClick = { navController.navigate(MESSAGING_INBOX) }) {
                                Icon(painterResource(R.drawable.ic_chat), contentDescription = "Tin nhắn")
                            }
                        if (isTab || route == ADMIN_HOME)
                            IconButton(onClick = logout) {
                                Icon(painterResource(R.drawable.ic_logout), contentDescription = "Đăng xuất")
                            }
                    },
                )
        },
        bottomBar = {
            if (isTab)
                NavigationBar {
                    guestTabs.forEach { (tab, label, icon, selectedIcon) ->
                        NavigationBarItem(
                            selected = route == tab,
                            onClick = {
                                navController.navigate(tab) {
                                    popUpTo(GUEST_EXPLORE) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    painterResource(if (route == tab) selectedIcon else icon),
                                    contentDescription = null,
                                )
                            },
                            label = { Text(label) },
                            alwaysShowLabel = true,
                        )
                    }
                }
        },
        contentWindowInsets = if (insetsHere) ScaffoldDefaults.contentWindowInsets else WindowInsets(0),
        content = content,
    )
}
