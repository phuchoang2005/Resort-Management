package org.mobile.resort.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.session.Session
import org.mobile.resort.requests.ui.CreateRequestRoute
import org.mobile.resort.requests.ui.CreateRequestViewModel
import org.mobile.resort.requests.ui.MyRequestsRoute
import org.mobile.resort.requests.ui.MyRequestsViewModel
import org.mobile.resort.requests.ui.RequestDetailRoute
import org.mobile.resort.requests.ui.RequestDetailViewModel

const val LOGIN = "login"
const val GUEST = "guest"
const val STAFF = "staff"
const val ADMIN = "admin"
private const val GUEST_HOME = "guest_home"
private const val GUEST_REQUESTS = "guest_requests"
private const val GUEST_REQUEST_CREATE = "guest_requests/create"
private const val GUEST_REQUEST_DETAIL = "guest_requests/{requestId}"
private const val ADMIN_HOME = "admin_home"
private const val ADMIN_ROOM_TYPES = "admin/room-types"
private const val ADMIN_ROOMS = "admin/rooms"
private const val ADMIN_SERVICES = "admin/services"
private const val ADMIN_SERVICE_SLOTS = "admin/service-slots"
private const val ADMIN_STAFF = "admin/staff"

fun graphFor(session: Session?): String = when (session?.role) {
    null -> LOGIN
    Role.GUEST -> GUEST
    Role.STAFF -> STAFF
    Role.ADMIN -> ADMIN
}

@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()
    val session by container.sessionManager.session.collectAsStateWithLifecycle()
    val start = remember { graphFor(container.sessionManager.session.value) }

    LaunchedEffect(session) {
        navController.navigate(graphFor(session)) {
            popUpTo(navController.graph.id)
            launchSingleTop = true
        }
    }

    val logout = container.sessionManager::logout
    val name = session?.fullName.orEmpty()

    NavHost(navController, startDestination = start) {
        composable(LOGIN) {
            val vm: LoginViewModel = viewModel(factory = viewModelFactory {
                initializer { LoginViewModel(container.authRepository, container.sessionManager) }
            })
            LoginRoute(vm)
        }
        navigation(startDestination = GUEST_HOME, route = GUEST) {
            composable(GUEST_HOME) {
                RoleHome(
                    title = "Trang khách",
                    fullName = name,
                    onLogout = logout,
                    primaryActionLabel = "Yêu cầu hỗ trợ",
                    onPrimaryAction = { navController.navigate(GUEST_REQUESTS) },
                )
            }
            composable(GUEST_REQUESTS) {
                val vm: MyRequestsViewModel = viewModel(factory = viewModelFactory {
                    initializer { MyRequestsViewModel(container.requestFeatureFactory.repository) }
                })
                MyRequestsRoute(
                    viewModel = vm,
                    onCreateRequest = { navController.navigate(GUEST_REQUEST_CREATE) },
                    onOpenRequest = { id -> navController.navigate("guest_requests/$id") },
                )
            }
            composable(GUEST_REQUEST_CREATE) {
                val vm: CreateRequestViewModel = viewModel(factory = viewModelFactory {
                    initializer { CreateRequestViewModel(container.requestFeatureFactory.repository) }
                })
                CreateRequestRoute(vm) { id ->
                    navController.navigate("guest_requests/$id") {
                        popUpTo(GUEST_REQUEST_CREATE) { inclusive = true }
                    }
                }
            }
            composable(
                route = GUEST_REQUEST_DETAIL,
                arguments = listOf(navArgument("requestId") { type = NavType.StringType }),
            ) { entry ->
                val requestId = entry.arguments?.getString("requestId").orEmpty()
                val vm: RequestDetailViewModel = viewModel(key = "request-$requestId", factory = viewModelFactory {
                    initializer { RequestDetailViewModel(requestId, container.requestFeatureFactory.repository) }
                })
                RequestDetailRoute(vm, onBack = navController::popBackStack)
            }
        }
        navigation(startDestination = "staff_home", route = STAFF) {
            composable("staff_home") { RoleHome("Trang nhân viên", name, logout) }
        }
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
    }
}
