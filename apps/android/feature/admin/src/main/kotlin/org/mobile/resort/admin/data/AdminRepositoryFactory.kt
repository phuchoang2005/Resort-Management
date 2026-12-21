package org.mobile.resort.admin.data

import org.mobile.resort.core.session.SessionManager

class AdminFeatureFactory(sessionManager: SessionManager) {
    val repository: AdminRepository = LiveAdminRepository(sessionManager)
}
