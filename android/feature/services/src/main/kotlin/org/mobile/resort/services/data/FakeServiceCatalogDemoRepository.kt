package org.mobile.resort.services.data

class FakeServiceCatalogDemoRepository(
    private val services: List<ServiceDemoModel> = ServiceDemoData.services,
) : ServiceCatalogDemoRepository {
    override fun getActiveServices(): List<ServiceDemoModel> =
        services.filter { it.active }
}
