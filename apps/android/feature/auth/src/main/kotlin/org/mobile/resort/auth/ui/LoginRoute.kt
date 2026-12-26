package org.mobile.resort.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LoginRoute(viewModel: LoginViewModel, onRegister: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LoginScreen(state, viewModel::onEmailChange, viewModel::onPasswordChange, viewModel::login, onRegister)
}
