package org.mobile.resort.services.data

data class ServiceSlotDemoModel(
    val id: String,
    val serviceId: String,
    val startsAt: String,
    val capacity: Int,
    val remaining: Int,
) {
    init {
        require(capacity > 0)
        require(remaining in 0..capacity)
    }
}
