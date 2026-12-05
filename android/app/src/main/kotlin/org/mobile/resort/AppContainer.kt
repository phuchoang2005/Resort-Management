package org.mobile.resort

import org.mobile.resort.auth.data.AuthRepository
import org.mobile.resort.admin.data.AdminFeatureFactory
import org.mobile.resort.core.session.SessionManager
import org.mobile.resort.requests.data.RequestFeatureFactory

class AppContainer {
    val sessionManager = SessionManager()
    val authRepository = AuthRepository()
    val requestFeatureFactory = RequestFeatureFactory()
    val adminFeatureFactory = AdminFeatureFactory(sessionManager)
}
