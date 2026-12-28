package org.mobile.resort.services.data

import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.session.SessionManager

class ServiceFeatureFactory(session: SessionManager) {
    private val token = { session.session.value?.accessToken }
    private val unauthorized = session::logout
    val repository: ServiceRepository =
        DefaultServiceRepository(
            KtorServiceApi(ApiClientFactory.client, { ApiClientFactory.baseUrl }, token, unauthorized)
        )
    val customServiceRepository: CustomServiceRepository =
        DefaultCustomServiceRepository(
            KtorCustomServiceApi(ApiClientFactory.client, { ApiClientFactory.baseUrl }, token, unauthorized)
        )
}
