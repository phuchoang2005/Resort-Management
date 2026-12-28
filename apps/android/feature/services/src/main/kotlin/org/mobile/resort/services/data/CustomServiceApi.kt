package org.mobile.resort.services.data

interface CustomServiceApi {
    suspend fun list(bookingId: String): List<CustomServiceRequestDto>

    suspend fun create(bookingId: String, body: CreateCustomServiceRequestDto, key: String): CustomServiceRequestDto

    suspend fun accept(requestId: String, key: String): CustomServiceRequestDto

    suspend fun decline(requestId: String): CustomServiceRequestDto
}
