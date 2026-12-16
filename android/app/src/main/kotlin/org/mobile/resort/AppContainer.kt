package org.mobile.resort

import android.content.Context
import org.mobile.resort.auth.data.AuthRepository
import org.mobile.resort.admin.data.AdminFeatureFactory
import org.mobile.resort.booking.data.BookingFeatureFactory
import org.mobile.resort.core.database.AppDatabase
import org.mobile.resort.core.session.SessionManager
import org.mobile.resort.requests.data.RequestFeatureFactory
import org.mobile.resort.staff.data.StaffFeatureFactory

class AppContainer(private val context: Context) {
    val database by lazy { AppDatabase.create(context) }
    val sessionManager = SessionManager()
    val authRepository = AuthRepository()
    val bookingFeatureFactory by lazy { BookingFeatureFactory(sessionManager, database.bookingDao()) }
    val requestFeatureFactory = RequestFeatureFactory()
    val staffFeatureFactory = StaffFeatureFactory(sessionManager)
    val adminFeatureFactory = AdminFeatureFactory(sessionManager)
}
