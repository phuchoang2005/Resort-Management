package org.mobile.resort.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.auth.data.AuthRepository
import org.mobile.resort.core.session.SessionManager

class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, emailError = null, error = null) }

    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, passwordError = null, error = null) }

    fun useDemoAccount(email: String) = _state.update {
        it.copy(
            email = email,
            password = DEMO_PASSWORD,
            emailError = null,
            passwordError = null,
            error = null,
        )
    }

    fun login() {
        val s = _state.value
        if (s.isLoading) return
        val emailError = if ("@" in s.email) null else "Email không hợp lệ"
        val passwordError = if (s.password.length >= 6) null else "Mật khẩu tối thiểu 6 ký tự"
        if (emailError != null || passwordError != null) {
            _state.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            authRepository.login(s.email, s.password)
                .onSuccess { session ->
                    sessionManager.onLogin(session)
                    _state.update { it.copy(isLoading = false) }
                }
                .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
        }
    }

    private companion object {
        const val DEMO_PASSWORD = "resort-demo"
    }
}
