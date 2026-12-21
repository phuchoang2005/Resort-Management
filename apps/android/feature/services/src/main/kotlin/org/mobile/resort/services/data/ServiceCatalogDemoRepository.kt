package org.mobile.resort.services.data

interface ServiceCatalogDemoRepository {
    fun getActiveServices(): List<ServiceDemoModel>
}
