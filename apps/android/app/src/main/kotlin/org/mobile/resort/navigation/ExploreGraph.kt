package org.mobile.resort.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import org.mobile.resort.AppContainer
import org.mobile.resort.explore.ExploreScreen
import org.mobile.resort.explore.ExploreViewModel
import org.mobile.resort.explore.PlaceDetailScreen

internal fun NavGraphBuilder.exploreDestinations(navController: NavController, container: AppContainer) {
    composable(GUEST_EXPLORE) { entry ->
        val vm = exploreViewModel(navController, entry, container)
        val state by vm.state.collectAsStateWithLifecycle()
        val name = remember { container.sessionManager.session.value?.fullName.orEmpty() }
        ExploreScreen(
            name = name,
            state = state,
            onRetryStay = vm::loadStay,
            onRetryRoomTypes = vm::loadRoomTypes,
            onRetryPlaces = vm::loadPlaces,
            onOpenStay = { id -> navController.navigate(stayDetail(id)) },
            onSearchRooms = { navController.navigate(GUEST_STAY_SEARCH) },
            onOpenPlace = { id -> navController.navigate(guestPlace(id)) },
        )
    }
    composable(GUEST_PLACE_DETAIL, arguments = listOf(navArgument("placeId") { type = NavType.StringType })) { entry ->
        val vm = exploreViewModel(navController, entry, container)
        val state by vm.state.collectAsStateWithLifecycle()
        PlaceDetailScreen(
            places = state.places,
            placeId = entry.arguments?.getString("placeId").orEmpty(),
            onRetry = vm::loadPlaces,
            onBack = { navController.popBackStack() },
        )
    }
}

@Composable
private fun exploreViewModel(
    navController: NavController,
    entry: NavBackStackEntry,
    container: AppContainer,
): ExploreViewModel {
    val owner = remember(entry) { navController.getBackStackEntry(GUEST_EXPLORE) }
    return viewModel(viewModelStoreOwner = owner, factory = viewModelFactory {
        initializer { ExploreViewModel(container.exploreApi, container.bookingFeatureFactory.repository) }
    })
}
