package org.mobile.resort.core.session

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.mobile.resort.core.model.Role

data class Session(val userId: String, val fullName: String, val role: Role, val accessToken: String? = null)


class SessionManager(private val store: SecureSessionStore? = null) {
    private val _session = MutableStateFlow(store?.load())
    val session: StateFlow<Session?> = _session

    @Synchronized
    fun onLogin(session: Session) {
        store?.save(session)
        _session.value = session
    }

    @Synchronized
    fun logoutIfCurrent(expected: Session) {
        if (_session.value == expected) logout()
    }

    @Synchronized
    fun logout() {
        store?.save(null)
        _session.value = null
    }
}
