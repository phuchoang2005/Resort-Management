package org.mobile.resort.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

private val guestTabs = listOf(
    GUEST_EXPLORE to "Khám phá",
    GUEST_STAYS to "Lưu trú",
    GUEST_SERVICES to "Dịch vụ",
    GUEST_SUPPORT to "Hỗ trợ",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppShell(
    navController: NavController,
    logout: () -> Unit,
    content: @Composable (PaddingValues) -> Unit,
) {
    val route = navController.currentBackStackEntryAsState().value?.destination?.route
    val isTab = guestTabs.any { it.first == route }
    val insetsHere = route?.startsWith("guest") == true || route?.startsWith("admin") == true
    Scaffold(
        topBar = {
            if (isTab) TopAppBar(
                title = { Text("Resort") },
                actions = {
                    TextButton(onClick = { navController.navigate(MESSAGING_INBOX) }) { Text("Tin nhắn") }
                    TextButton(onClick = logout) { Text("Đăng xuất") }
                },
            )
        },
        bottomBar = {
            if (isTab) NavigationBar {
                guestTabs.forEach { (tab, label) ->
                    NavigationBarItem(
                        selected = route == tab,
                        onClick = {
                            navController.navigate(tab) {
                                popUpTo(GUEST_EXPLORE) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {},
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
