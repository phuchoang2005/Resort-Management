package org.mobile.resort.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoginRoute(viewModel: LoginViewModel, registered: Boolean, onRegister: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoginScreen(state, registered, viewModel::onEmailChange, viewModel::onPasswordChange, viewModel::login, onRegister)
}
