package org.mobile.resort

import android.content.Context
import android.util.Log
import io.ktor.client.request.bearerAuth
import io.ktor.client.request.post
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.mobile.resort.admin.data.AdminFeatureFactory
import org.mobile.resort.auth.data.AuthRepository
import org.mobile.resort.booking.data.BookingFeatureFactory
import org.mobile.resort.core.database.AppDatabase
import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.session.AndroidSecureSessionStore
import org.mobile.resort.core.session.SessionManager
import org.mobile.resort.explore.ExploreApi
import org.mobile.resort.requests.data.RequestFeatureFactory
import org.mobile.resort.services.data.ServiceFeatureFactory
import org.mobile.resort.staff.data.StaffFeatureFactory

class AppContainer(private val context: Context) {
    val database by lazy { AppDatabase.create(context) }
    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val sessionManager = SessionManager(AndroidSecureSessionStore(context))
    val authRepository = AuthRepository()
    val exploreApi by lazy { ExploreApi() }
    val bookingFeatureFactory by lazy { BookingFeatureFactory(sessionManager, database.bookingDao()) }
    val requestFeatureFactory = RequestFeatureFactory(sessionManager, database.requestDao())
    val serviceFeatureFactory = ServiceFeatureFactory(sessionManager)
    val staffFeatureFactory = StaffFeatureFactory(sessionManager)
    val adminFeatureFactory = AdminFeatureFactory(sessionManager)

    fun logout() {
        val current = sessionManager.session.value ?: return
        sessionManager.logoutIfCurrent(current)
        val token = current.accessToken ?: return
        applicationScope.launch {
            try {
                val response =
                    ApiClientFactory.client.post("${ApiClientFactory.baseUrl}/auth/logout") { bearerAuth(token) }
                if (response.status.value !in 200..299 && response.status.value != 401) {
                    Log.w("Auth", "Server session revocation was unsuccessful")
                }
            } catch (_: java.io.IOException) {
                Log.w("Auth", "Could not reach server to revoke session")
            }
        }
    }
}
