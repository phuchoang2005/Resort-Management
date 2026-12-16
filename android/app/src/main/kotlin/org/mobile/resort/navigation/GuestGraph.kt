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
import org.mobile.resort.services.ui.ServiceCatalogRoute
import org.mobile.resort.booking.ui.BookingDetailRoute
import org.mobile.resort.booking.ui.BookingDetailViewModel
import org.mobile.resort.booking.ui.InvoiceRoute
import org.mobile.resort.booking.ui.InvoiceViewModel
import org.mobile.resort.booking.ui.MyBookingsRoute
import org.mobile.resort.booking.ui.MyBookingsViewModel
import org.mobile.resort.booking.ui.SearchRoomsRoute
import org.mobile.resort.booking.ui.SearchRoomsViewModel
import org.mobile.resort.requests.ui.CreateRequestRoute
import org.mobile.resort.requests.ui.CreateRequestViewModel
import org.mobile.resort.requests.ui.MyRequestsRoute
import org.mobile.resort.requests.ui.MyRequestsViewModel
import org.mobile.resort.requests.ui.RequestDetailRoute
import org.mobile.resort.requests.ui.RequestDetailViewModel

fun NavGraphBuilder.guestGraph(
    navController: NavController,
    container: AppContainer,
) {
    navigation(startDestination = GUEST_EXPLORE, route = GUEST) {
        composable(GUEST_EXPLORE) { ComingSoon() }
        composable(GUEST_STAYS) {
            val vm: MyBookingsViewModel = viewModel(factory = viewModelFactory {
                initializer { MyBookingsViewModel(container.bookingFeatureFactory.repository) }
            })
            MyBookingsRoute(
                viewModel = vm,
                onSearchRooms = { navController.navigate(GUEST_STAY_SEARCH) },
                onOpenBooking = { id -> navController.navigate(stayDetail(id)) },
            )
        }
        composable(GUEST_STAY_SEARCH) {
            val vm: SearchRoomsViewModel = viewModel(factory = viewModelFactory {
                initializer { SearchRoomsViewModel(container.bookingFeatureFactory.repository) }
            })
            SearchRoomsRoute(vm)
        }
        composable(GUEST_STAY_DETAIL, arguments = listOf(navArgument("bookingId") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("bookingId").orEmpty()
            val vm: BookingDetailViewModel = viewModel(key = "stay-$id", factory = viewModelFactory {
                initializer { BookingDetailViewModel(id, container.bookingFeatureFactory.repository) }
            })
            BookingDetailRoute(vm, onOpenInvoice = { navController.navigate(stayInvoice(id)) })
        }
        composable(GUEST_STAY_INVOICE, arguments = listOf(navArgument("bookingId") { type = NavType.StringType })) { entry ->
            val id = entry.arguments?.getString("bookingId").orEmpty()
            val vm: InvoiceViewModel = viewModel(key = "invoice-$id", factory = viewModelFactory {
                initializer { InvoiceViewModel(id, container.bookingFeatureFactory.repository) }
            })
            InvoiceRoute(vm)
        }
        composable(GUEST_SERVICES) { ServiceCatalogRoute() }
        composable(GUEST_REQUESTS) {
            val vm: MyRequestsViewModel = viewModel(factory = viewModelFactory {
                initializer { MyRequestsViewModel(container.requestFeatureFactory.repository) }
            })
            MyRequestsRoute(
                viewModel = vm,
                onCreateRequest = { navController.navigate(GUEST_REQUEST_CREATE) },
                onOpenRequest = { id -> navController.navigate(guestRequest(id)) },
            )
        }
        composable(GUEST_REQUEST_CREATE) {
            val vm: CreateRequestViewModel = viewModel(factory = viewModelFactory {
                initializer { CreateRequestViewModel(container.requestFeatureFactory.repository) }
            })
            CreateRequestRoute(vm) { id ->
                navController.navigate(guestRequest(id)) {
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
}
