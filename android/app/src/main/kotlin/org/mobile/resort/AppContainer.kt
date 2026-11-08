package org.mobile.resort

import org.mobile.resort.auth.data.AuthRepository
import org.mobile.resort.admin.data.AdminFeatureFactory
import org.mobile.resort.booking.data.fake.FakeBookingRepository
import org.mobile.resort.core.session.SessionManager
import org.mobile.resort.requests.data.RequestFeatureFactory

class AppContainer {
    val sessionManager = SessionManager()
    val authRepository = AuthRepository()
    /** Shared for the duration of a demo so a newly created booking appears in booking history. */
    val bookingRepository = FakeBookingRepository()
    val requestFeatureFactory = RequestFeatureFactory()
    val adminFeatureFactory = AdminFeatureFactory()
}
