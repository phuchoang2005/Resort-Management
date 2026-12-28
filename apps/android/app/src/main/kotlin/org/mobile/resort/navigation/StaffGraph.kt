package org.mobile.resort.navigation

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import org.mobile.resort.AppContainer
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.staff.ui.CheckInRoute
import org.mobile.resort.staff.ui.CheckInViewModel
import org.mobile.resort.staff.ui.CheckOutRoute
import org.mobile.resort.staff.ui.CheckOutViewModel
import org.mobile.resort.staff.ui.InvoiceRoute
import org.mobile.resort.staff.ui.InvoiceViewModel
import org.mobile.resort.staff.ui.RoomStatusRoute
import org.mobile.resort.staff.ui.RoomStatusViewModel
import org.mobile.resort.staff.ui.StaffBookingsRoute
import org.mobile.resort.staff.ui.StaffBookingsViewModel
import org.mobile.resort.staff.ui.StaffCustomServicesRoute
import org.mobile.resort.staff.ui.StaffCustomServicesViewModel
import org.mobile.resort.staff.ui.StaffRequestsRoute
import org.mobile.resort.staff.ui.StaffRequestsViewModel
import org.mobile.resort.staff.ui.StaffServicesRoute
import org.mobile.resort.staff.ui.StaffServicesViewModel

fun NavGraphBuilder.staffGraph(
    navController: NavController,
    container: AppContainer,
    name: String,
    userId: String?,
    logout: () -> Unit,
) {
    navigation(startDestination = STAFF_HOME, route = STAFF) {
        composable(STAFF_HOME) {
            StaffHome(
                fullName = name,
                repository = container.staffFeatureFactory.repository,
                onBookings = { navController.navigate(STAFF_BOOKINGS) },
                onServices = { navController.navigate(STAFF_SERVICES) },
                onCustomServices = { navController.navigate(STAFF_CUSTOM_SERVICES) },
                onRequests = { navController.navigate(STAFF_REQUESTS) },
                onRooms = { navController.navigate(STAFF_ROOMS) },
                onMessaging = { navController.navigate(MESSAGING_INBOX) },
                onLogout = logout,
            )
        }
        composable(STAFF_BOOKINGS) {
            val vm: StaffBookingsViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { StaffBookingsViewModel(container.staffFeatureFactory.repository) }
                        }
                )
            StaffBookingsRoute(
                viewModel = vm,
                onCheckInClick = { id -> navController.navigate(staffCheckIn(id)) },
                onBack = { navController.popBackStack() },
                onBookingClick = { booking ->
                    val route =
                        if (booking.status == BookingStatus.CONFIRMED) {
                            staffCheckIn(booking.id)
                        } else {
                            staffInvoice(booking.id)
                        }
                    navController.navigate(route)
                },
            )
        }
        composable(STAFF_SERVICES) {
            val vm: StaffServicesViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { StaffServicesViewModel(container.staffFeatureFactory.repository) }
                        }
                )
            StaffServicesRoute(vm, onBack = { navController.popBackStack() })
        }
        composable(STAFF_CUSTOM_SERVICES) {
            val vm: StaffCustomServicesViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { StaffCustomServicesViewModel(container.staffFeatureFactory.repository) }
                        }
                )
            StaffCustomServicesRoute(vm, onBack = { navController.popBackStack() })
        }
        composable(STAFF_REQUESTS) {
            val vm: StaffRequestsViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer {
                                StaffRequestsViewModel(container.staffFeatureFactory.repository, name, userId)
                            }
                        }
                )
            StaffRequestsRoute(vm, onBack = { navController.popBackStack() })
        }
        composable(STAFF_ROOMS) {
            val vm: RoomStatusViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { RoomStatusViewModel(container.staffFeatureFactory.repository) }
                        }
                )
            RoomStatusRoute(
                viewModel = vm,
                onOpenCleaningRequests = { navController.navigate(STAFF_REQUESTS) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(STAFF_CHECK_IN, arguments = listOf(navArgument("bookingId") { type = NavType.StringType })) { entry
            ->
            val id = entry.arguments?.getString("bookingId").orEmpty()
            val vm: CheckInViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { CheckInViewModel(id, container.staffFeatureFactory.repository) }
                        }
                )
            CheckInRoute(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onNavigateToInvoice = { navController.navigate(staffInvoice(id)) },
            )
        }
        composable(STAFF_INVOICE, arguments = listOf(navArgument("bookingId") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("bookingId").orEmpty()
            val vm: InvoiceViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { InvoiceViewModel(id, container.staffFeatureFactory.repository) }
                        }
                )
            InvoiceRoute(
                viewModel = vm,
                onCheckOut = { navController.navigate(staffCheckOut(id)) },
                onBack = { navController.popBackStack() },
            )
        }
        composable(STAFF_CHECK_OUT, arguments = listOf(navArgument("bookingId") { type = NavType.StringType })) { entry
            ->
            val id = entry.arguments?.getString("bookingId").orEmpty()
            val vm: CheckOutViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { CheckOutViewModel(id, container.staffFeatureFactory.repository) }
                        }
                )
            CheckOutRoute(
                viewModel = vm,
                onNavigateToInvoice = { navController.popBackStack() },
                onBack = { navController.popBackStack() },
            )
        }
    }
}
