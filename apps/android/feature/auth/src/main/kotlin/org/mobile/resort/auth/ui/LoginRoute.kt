package org.mobile.resort.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoginRoute(
    viewModel: LoginViewModel,
    registered: Boolean,
    onRegister: () -> Unit,
    demoAccounts: List<DemoAccount> = emptyList(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoginScreen(
        state = state,
        registered = registered,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLogin = viewModel::login,
        onRegister = onRegister,
        demoAccounts = demoAccounts,
        onDemoLogin = {
            viewModel.onEmailChange(it.email)
            viewModel.onPasswordChange(it.password)
            viewModel.login()
        },
    )
}
