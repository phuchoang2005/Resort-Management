package org.mobile.resort

import org.mobile.resort.auth.data.AuthRepository
import org.mobile.resort.core.session.SessionManager

class AppContainer {
    val sessionManager = SessionManager()
    val authRepository = AuthRepository()
}
