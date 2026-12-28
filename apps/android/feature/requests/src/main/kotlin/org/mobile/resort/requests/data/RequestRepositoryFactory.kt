package org.mobile.resort.requests.data

import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import org.mobile.resort.core.database.requests.RequestDao
import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.session.SessionManager

class RequestFeatureFactory(session: SessionManager, dao: RequestDao) {
    private val liveRepository =
        DefaultRequestRepository(
            RequestApi(ApiClientFactory.client) { ApiClientFactory.baseUrl },
            dao,
            session,
        )
    val repository: RequestRepository = liveRepository

    init {
        // The factory lives in the application container.
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            session.session.collect {
                try {
                    liveRepository.clearInactiveAccounts()
                } catch (_: android.database.sqlite.SQLiteException) {
                    Log.w("Requests", "Could not remove inactive request cache")
                }
            }
        }
    }
}
