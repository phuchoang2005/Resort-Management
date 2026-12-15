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
import org.mobile.resort.requests.ui.CreateRequestRoute
import org.mobile.resort.requests.ui.CreateRequestViewModel
import org.mobile.resort.requests.ui.MyRequestsRoute
import org.mobile.resort.requests.ui.MyRequestsViewModel
import org.mobile.resort.requests.ui.RequestDetailRoute
import org.mobile.resort.requests.ui.RequestDetailViewModel

fun NavGraphBuilder.guestGraph(
    navController: NavController,
    container: AppContainer,
    name: String,
    logout: () -> Unit,
) {
    navigation(startDestination = GUEST_HOME, route = GUEST) {
        composable(GUEST_HOME) {
            RoleHome(
                title = "Trang khách",
                fullName = name,
                onLogout = logout,
                primaryActionLabel = "Yêu cầu hỗ trợ",
                onPrimaryAction = { navController.navigate(GUEST_REQUESTS) },
                secondaryActionLabel = "Tin nhắn",
                onSecondaryAction = { navController.navigate(MESSAGING_INBOX) },
            )
        }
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
