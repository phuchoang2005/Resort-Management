package org.mobile.resort.navigation

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import org.mobile.resort.AppContainer
import org.mobile.resort.admin.ui.AdminHomeScreen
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

fun NavGraphBuilder.adminGraph(
    navController: NavController,
    container: AppContainer,
) {
    navigation(startDestination = ADMIN_HOME, route = ADMIN) {
        composable(ADMIN_HOME) {
            AdminHomeScreen(
                onRoomTypes = { navController.navigate(ADMIN_ROOM_TYPES) },
                onRooms = { navController.navigate(ADMIN_ROOMS) },
                onServices = { navController.navigate(ADMIN_SERVICES) },
                onServiceSlots = { navController.navigate(ADMIN_SERVICE_SLOTS) },
                onStaff = { navController.navigate(ADMIN_STAFF) },
                onMessages = { navController.navigate(MESSAGING_INBOX) },
            )
        }
        composable(ADMIN_ROOM_TYPES) {
            val vm: RoomTypesViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { RoomTypesViewModel(container.adminFeatureFactory.repository) }
                        }
                )
            RoomTypesRoute(vm)
        }
        composable(ADMIN_ROOMS) {
            val vm: RoomsViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { RoomsViewModel(container.adminFeatureFactory.repository) }
                        }
                )
            RoomsRoute(vm)
        }
        composable(ADMIN_SERVICES) {
            val vm: ServicesViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { ServicesViewModel(container.adminFeatureFactory.repository) }
                        }
                )
            ServicesRoute(vm)
        }
        composable(ADMIN_SERVICE_SLOTS) {
            val vm: ServiceSlotsViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { ServiceSlotsViewModel(container.adminFeatureFactory.repository) }
                        }
                )
            ServiceSlotsRoute(vm)
        }
        composable(ADMIN_STAFF) {
            val vm: AdminStaffAccountsViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { AdminStaffAccountsViewModel(container.adminFeatureFactory.repository) }
                        }
                )
            StaffAccountsRoute(vm)
        }
    }
}
