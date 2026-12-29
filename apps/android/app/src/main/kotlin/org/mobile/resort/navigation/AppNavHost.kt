package org.mobile.resort.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import org.mobile.resort.AppContainer
import org.mobile.resort.auth.ui.LoginRoute
import org.mobile.resort.auth.ui.LoginViewModel
import org.mobile.resort.auth.ui.RegisterRoute
import org.mobile.resort.auth.ui.RegisterViewModel
import org.mobile.resort.core.session.Session

@Composable
fun AppNavHost(container: AppContainer) {
    val session by container.sessionManager.session.collectAsStateWithLifecycle()
    key(session?.userId, session?.role) {
        AccountNavHost(container, session)
    }
}

@Composable
private fun AccountNavHost(container: AppContainer, session: Session?) {
    val navController = rememberNavController()
    val context = LocalContext.current

    LaunchedEffect(session) {
        if (session == null) {
            context.cacheDir.listFiles()?.filter { it.name.startsWith("chat-") }?.forEach { it.delete() }
            container.staffFeatureFactory.repository.clear()
        }
    }

    val logout = container::logout
    val name = session?.fullName.orEmpty()
    val messagingApi = remember(session) { MessagingApi(container.sessionManager) }
    androidx.compose.runtime.DisposableEffect(messagingApi) {
        onDispose { messagingApi.close() }
    }

    AppShell(navController, logout) { padding ->
        NavHost(
            navController,
            startDestination = graphFor(session),
            modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
        ) {
            composable(LOGIN) { entry ->
                val vm: LoginViewModel =
                    viewModel(
                        factory =
                            viewModelFactory {
                                initializer { LoginViewModel(container.authRepository, container.sessionManager) }
                            }
                    )
                val registered = entry.savedStateHandle.get<Boolean>("registered") == true
                LoginRoute(
                    viewModel = vm,
                    registered = registered,
                    onRegister = { navController.navigate(REGISTER) { launchSingleTop = true } },
                    demoAccounts = demoAccounts,
                )
            }
            composable(REGISTER) {
                val vm: RegisterViewModel =
                    viewModel(
                        factory =
                            viewModelFactory {
                                initializer { RegisterViewModel(container.authRepository) }
                            }
                    )
                val toLogin: () -> Unit = { navController.popBackStack(LOGIN, inclusive = false) }
                RegisterRoute(
                    viewModel = vm,
                    onRegistered = {
                        navController.previousBackStackEntry?.savedStateHandle?.set("registered", true)
                        toLogin()
                    },
                    onBack = toLogin,
                )
            }
            guestGraph(navController, container)
            staffGraph(navController, container, name, session?.userId, logout)
            adminGraph(navController, container)
            composable(MESSAGING_INBOX) {
                MessagingInbox(
                    api = messagingApi,
                    userId = session?.userId.orEmpty(),
                    role = session?.role,
                    onOpenThread = { id -> navController.navigate(messagingThread(id)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                MESSAGING_STAY_INBOX,
                arguments = listOf(navArgument("bookingId") { type = NavType.StringType }),
            ) { entry ->
                MessagingInbox(
                    api = messagingApi,
                    userId = session?.userId.orEmpty(),
                    role = session?.role,
                    initialBookingId = entry.arguments?.getString("bookingId"),
                    onOpenThread = { id -> navController.navigate(messagingThread(id)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(
                MESSAGING_THREAD,
                arguments = listOf(navArgument("conversationId") { type = NavType.StringType }),
            ) { entry ->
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
