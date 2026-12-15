package org.mobile.resort.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import org.mobile.resort.AppContainer
import org.mobile.resort.auth.ui.LoginRoute
import org.mobile.resort.auth.ui.LoginViewModel
import org.mobile.resort.admin.ui.AdminHomeRoute
import org.mobile.resort.admin.ui.AdminHomeViewModel
import org.mobile.resort.admin.ui.AdminStaffAccountsViewModel
import org.mobile.resort.admin.ui.RoomTypesRoute
import org.mobile.resort.admin.ui.RoomTypesViewModel
import org.mobile.resort.admin.ui.RoomsRoute
import org.mobile.resort.admin.ui.RoomsViewModel
import org.mobile.resort.admin.ui.ServiceSlotsRoute
import org.mobile.resort.admin.ui.ServiceSlotsViewModel
import org.mobile.resort.admin.ui.ServicesRoute
import org.mobile.resort.admin.ui.ServicesViewModel
import org.mobile.resort.admin.ui.StaffAccountsRoute


@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val session by container.sessionManager.session.collectAsStateWithLifecycle()
    val start = remember { graphFor(container.sessionManager.session.value) }

    LaunchedEffect(session) {
        if (session == null) {
            context.cacheDir.listFiles()?.filter { it.name.startsWith("chat-") }?.forEach { it.delete() }
            container.staffFeatureFactory.repository.clear()
        }
        navController.navigate(graphFor(session)) {
            popUpTo(navController.graph.id)
            launchSingleTop = true
        }
    }

    val logout = { container.sessionManager.logout() }
    val name = session?.fullName.orEmpty()
    val messagingApi = remember(container.sessionManager) { MessagingApi(container.sessionManager) }

    NavHost(navController, startDestination = start) {
        composable(LOGIN) {
            val vm: LoginViewModel = viewModel(factory = viewModelFactory {
                initializer { LoginViewModel(container.authRepository, container.sessionManager) }
            })
            LoginRoute(vm)
        }
        guestGraph(navController, container, name, logout)
        staffGraph(navController, container, name, session?.userId, logout)
        navigation(startDestination = ADMIN_HOME, route = ADMIN) {
            composable(ADMIN_HOME) {
                val vm: AdminHomeViewModel = viewModel()
                AdminHomeRoute(
                    viewModel = vm,
                    onRoomTypes = { navController.navigate(ADMIN_ROOM_TYPES) },
                    onRooms = { navController.navigate(ADMIN_ROOMS) },
                    onServices = { navController.navigate(ADMIN_SERVICES) },
                    onServiceSlots = { navController.navigate(ADMIN_SERVICE_SLOTS) },
                    onStaff = { navController.navigate(ADMIN_STAFF) },
                    onMessages = { navController.navigate(MESSAGING_INBOX) },
                    onLogout = logout,
                )
            }
            composable(ADMIN_ROOM_TYPES) {
                val vm: RoomTypesViewModel = viewModel(factory = viewModelFactory {
                    initializer { RoomTypesViewModel(container.adminFeatureFactory.repository) }
                })
                RoomTypesRoute(vm)
            }
            composable(ADMIN_ROOMS) {
                val vm: RoomsViewModel = viewModel(factory = viewModelFactory {
                    initializer { RoomsViewModel(container.adminFeatureFactory.repository) }
                })
                RoomsRoute(vm)
            }
            composable(ADMIN_SERVICES) {
                val vm: ServicesViewModel = viewModel(factory = viewModelFactory {
                    initializer { ServicesViewModel(container.adminFeatureFactory.repository) }
                })
                ServicesRoute(vm)
            }
            composable(ADMIN_SERVICE_SLOTS) {
                val vm: ServiceSlotsViewModel = viewModel(factory = viewModelFactory {
                    initializer { ServiceSlotsViewModel(container.adminFeatureFactory.repository) }
                })
                ServiceSlotsRoute(vm)
            }
            composable(ADMIN_STAFF) {
                val vm: AdminStaffAccountsViewModel = viewModel(factory = viewModelFactory {
                    initializer { AdminStaffAccountsViewModel(container.adminFeatureFactory.repository) }
                })
                StaffAccountsRoute(vm)
            }
        }
        composable(MESSAGING_INBOX) {
            MessagingInbox(
                api = messagingApi,
                userId = session?.userId.orEmpty(),
                role = session?.role,
                onOpenThread = { id -> navController.navigate(messagingThread(id)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(MESSAGING_THREAD, arguments = listOf(navArgument("conversationId") { type = NavType.StringType })) { entry ->
            MessagingThread(
                api = messagingApi,
                conversationId = entry.arguments?.getString("conversationId").orEmpty(),
                userId = session?.userId.orEmpty(),
                onBack = { navController.popBackStack() },
            )
        }
    }
}
