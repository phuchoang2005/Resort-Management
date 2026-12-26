package org.mobile.resort.services.data

import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.session.SessionManager

class ServiceFeatureFactory(session: SessionManager) {
    val repository: ServiceRepository = DefaultServiceRepository(
        api = KtorServiceApi(
            client = ApiClientFactory.client,
            baseUrl = { ApiClientFactory.baseUrl },
            accessToken = { session.session.value?.accessToken },
            onUnauthorized = session::logout,
        ),
    )
}
