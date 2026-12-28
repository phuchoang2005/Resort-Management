package org.mobile.resort.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.mobile.resort.auth.data.AuthRepository

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state

    fun onFullNameChange(value: String) = _state.update {
        it.copy(fullName = value, fullNameError = null, error = null)
    }

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, emailError = null, error = null) }

    fun onPasswordChange(value: String) = _state.update {
        it.copy(password = value, passwordError = null, error = null)
    }

    fun register() {
        val s = _state.value
        if (s.isLoading || s.isRegistered) return
        val fullNameError = if (s.fullName.isNotBlank()) null else "Vui lòng nhập họ tên"
        val emailError = if ("@" in s.email) null else "Email không hợp lệ"
        val passwordError = if (s.password.length >= 8) null else "Mật khẩu tối thiểu 8 ký tự"
        if (fullNameError != null || emailError != null || passwordError != null) {
            _state.update {
                it.copy(fullNameError = fullNameError, emailError = emailError, passwordError = passwordError)
            }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            authRepository
                .register(s.fullName, s.email, s.password)
                .onSuccess { _state.update { it.copy(isLoading = false, isRegistered = true) } }
                .onFailure { e -> _state.update { it.copy(isLoading = false, error = e.message) } }
        }
    }
}
