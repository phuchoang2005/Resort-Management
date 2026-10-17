package org.mobile.resort.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.mobile.resort.core.model.Role

data class Session(val userId: String, val fullName: String, val role: Role)

// In memory only; S2-03 adds SecureSessionStore behind the same functions.
class SessionManager {
    private val _session = MutableStateFlow<Session?>(null)
    val session: StateFlow<Session?> = _session

    fun onLogin(session: Session) {
        _session.value = session
    }

    fun logout() {
        _session.value = null
    }
}
