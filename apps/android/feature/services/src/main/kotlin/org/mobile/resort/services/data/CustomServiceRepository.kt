package org.mobile.resort.services.data

interface CustomServiceRepository {
    suspend fun loadRequests(bookingId: String): Result<List<CustomServiceRequestModel>>

    suspend fun createRequest(
        bookingId: String,
        serviceId: String?,
        description: String,
        preferredAt: String,
        participants: Int,
    ): Result<CustomServiceRequestModel>

    suspend fun acceptOffer(requestId: String): Result<CustomServiceRequestModel>

    suspend fun declineOffer(requestId: String): Result<CustomServiceRequestModel>
}
