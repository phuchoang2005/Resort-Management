package org.mobile.resort.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.mobile.resort.AppContainer
import org.mobile.resort.auth.ui.LoginRoute
import org.mobile.resort.auth.ui.LoginViewModel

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

    AppShell(navController, logout) { padding ->
        NavHost(navController, startDestination = start, modifier = Modifier.padding(padding)) {
            composable(LOGIN) {
                val vm: LoginViewModel = viewModel(factory = viewModelFactory {
                    initializer { LoginViewModel(container.authRepository, container.sessionManager) }
                })
                LoginRoute(vm)
            }
            guestGraph(navController, container)
            staffGraph(navController, container, name, session?.userId, logout)
            adminGraph(navController, container, logout)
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
}
