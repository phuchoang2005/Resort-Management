package org.mobile.resort.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import org.mobile.resort.AppContainer
import org.mobile.resort.auth.ui.LoginRoute
import org.mobile.resort.auth.ui.LoginViewModel
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.session.Session

const val LOGIN = "login"
const val GUEST = "guest"
const val STAFF = "staff"
const val ADMIN = "admin"

// The only place that maps a session to a graph, so a role can never land in another role's graph.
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
        navigation(startDestination = "guest_home", route = GUEST) {
            composable("guest_home") { RoleHome("Trang khách", name, logout) }
        }
        navigation(startDestination = "staff_home", route = STAFF) {
            composable("staff_home") { RoleHome("Trang nhân viên", name, logout) }
        }
        navigation(startDestination = "admin_home", route = ADMIN) {
            composable("admin_home") { RoleHome("Trang quản trị", name, logout) }
        }
    }
}
