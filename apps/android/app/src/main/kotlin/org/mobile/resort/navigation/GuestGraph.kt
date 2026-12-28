package org.mobile.resort.navigation

import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import java.time.LocalDate
import org.mobile.resort.AppContainer
import org.mobile.resort.booking.ui.BookingDetailRoute
import org.mobile.resort.booking.ui.BookingDetailViewModel
import org.mobile.resort.booking.ui.InvoiceRoute
import org.mobile.resort.booking.ui.InvoiceViewModel
import org.mobile.resort.booking.ui.MyBookingsRoute
import org.mobile.resort.booking.ui.MyBookingsViewModel
import org.mobile.resort.booking.ui.SearchRoomsRoute
import org.mobile.resort.booking.ui.SearchRoomsUiState
import org.mobile.resort.booking.ui.SearchRoomsViewModel
import org.mobile.resort.core.model.RequestType
import org.mobile.resort.requests.ui.CreateRequestRoute
import org.mobile.resort.requests.ui.CreateRequestViewModel
import org.mobile.resort.requests.ui.MyRequestsRoute
import org.mobile.resort.requests.ui.MyRequestsViewModel
import org.mobile.resort.requests.ui.RequestDetailRoute
import org.mobile.resort.requests.ui.RequestDetailViewModel
import org.mobile.resort.services.ui.ServiceCatalogRoute

fun NavGraphBuilder.guestGraph(
    navController: NavController,
    container: AppContainer,
) {
    navigation(startDestination = GUEST_EXPLORE, route = GUEST) {
        exploreDestinations(navController, container)
        composable(GUEST_STAYS) {
            val vm: MyBookingsViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer { MyBookingsViewModel(container.bookingFeatureFactory.repository) }
                        }
                )
            MyBookingsRoute(
                viewModel = vm,
                onSearchRooms = { navController.navigate(GUEST_STAY_SEARCH) },
                onOpenBooking = { id -> navController.navigate(stayDetail(id)) },
            )
        }
        composable(GUEST_STAY_SEARCH) {
            val vm: SearchRoomsViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer {
                                val today = LocalDate.now()
                                val initial =
                                    SearchRoomsUiState(checkIn = today, checkOut = today.plusDays(2), guests = 2)
                                SearchRoomsViewModel(container.bookingFeatureFactory.repository, initial).also {
                                    it.search()
                                }
                            }
                        }
                )
            SearchRoomsRoute(
                vm,
                onOpenBooking = { id ->
                    navController.navigate(stayDetail(id)) { popUpTo(GUEST_STAY_SEARCH) { inclusive = true } }
                },
            )
        }
        composable(GUEST_STAY_DETAIL, arguments = listOf(navArgument("bookingId") { type = NavType.StringType })) {
            entry ->
            val id = entry.arguments?.getString("bookingId").orEmpty()
            val vm: BookingDetailViewModel =
                viewModel(
                    key = "stay-$id",
                    factory =
                        viewModelFactory {
                            initializer { BookingDetailViewModel(id, container.bookingFeatureFactory.repository) }
                        },
                )
            BookingDetailRoute(vm, onOpenInvoice = { navController.navigate(stayInvoice(id)) })
        }
        composable(GUEST_STAY_INVOICE, arguments = listOf(navArgument("bookingId") { type = NavType.StringType })) {
            entry ->
            val id = entry.arguments?.getString("bookingId").orEmpty()
            val vm: InvoiceViewModel =
                viewModel(
                    key = "invoice-$id",
                    factory =
                        viewModelFactory {
                            initializer { InvoiceViewModel(id, container.bookingFeatureFactory.repository) }
                        },
                )
            InvoiceRoute(vm)
        }
        composable(GUEST_SERVICES) {
            ServiceCatalogRoute(
                repository = container.serviceFeatureFactory.repository,
                customServiceRepository = container.serviceFeatureFactory.customServiceRepository,
            )
        }
        composable(GUEST_REQUESTS) {
            val vm: MyRequestsViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer {
                                MyRequestsViewModel(
                                    container.requestFeatureFactory.repository,
                                    createSavedStateHandle(),
                                )
                            }
                        }
                )
            MyRequestsRoute(
                viewModel = vm,
                onCreateRequest = { bookingId, transfer ->
                    navController.navigate(createGuestRequest(bookingId, transfer))
                },
                onOpenRequest = { bookingId, requestId -> navController.navigate(guestRequest(bookingId, requestId)) },
                onMessage = { bookingId ->
                    navController.navigate(bookingId?.let(::stayMessagingInbox) ?: MESSAGING_INBOX)
                },
            )
        }
        composable(
            GUEST_REQUEST_CREATE,
            arguments =
                listOf(
                    navArgument("bookingId") { type = NavType.StringType },
                    navArgument("transfer") {
                        type = NavType.BoolType
                        defaultValue = false
                    },
                ),
        ) { entry ->
            val vm: CreateRequestViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer {
                                CreateRequestViewModel(
                                    container.requestFeatureFactory.repository,
                                    entry.arguments?.getString("bookingId"),
                                    if (entry.arguments?.getBoolean("transfer") == true) RequestType.TRANSFER
                                    else RequestType.HOUSEKEEPING,
                                )
                            }
                        }
                )
            CreateRequestRoute(vm) { bookingId, requestId ->
                navController.navigate(guestRequest(bookingId, requestId)) {
                    popUpTo(GUEST_REQUEST_CREATE) { inclusive = true }
                }
            }
        }
        composable(
            route = GUEST_REQUEST_DETAIL,
            arguments =
                listOf(
                    navArgument("bookingId") { type = NavType.StringType },
                    navArgument("requestId") { type = NavType.StringType },
                ),
        ) { entry ->
            val bookingId = requireNotNull(entry.arguments?.getString("bookingId"))
            val requestId = requireNotNull(entry.arguments?.getString("requestId"))
            val vm: RequestDetailViewModel =
                viewModel(
                    factory =
                        viewModelFactory {
                            initializer {
                                RequestDetailViewModel(
                                    bookingId,
                                    requestId,
                                    container.sessionManager.session.value?.userId.orEmpty(),
                                    container.requestFeatureFactory.repository,
                                )
                            }
                        }
                )
            RequestDetailRoute(vm, onBack = { navController.popBackStack() })
        }
    }
}
