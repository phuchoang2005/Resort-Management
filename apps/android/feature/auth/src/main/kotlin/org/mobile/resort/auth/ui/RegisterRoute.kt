package org.mobile.resort.auth.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun RegisterRoute(viewModel: RegisterViewModel, onRegistered: () -> Unit, onBack: () -> Unit) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.isRegistered) {
        if (state.isRegistered) onRegistered()
    }
    RegisterScreen(
        state,
        viewModel::onFullNameChange,
        viewModel::onEmailChange,
        viewModel::onPasswordChange,
        viewModel::register,
        onBack,
    )
}
