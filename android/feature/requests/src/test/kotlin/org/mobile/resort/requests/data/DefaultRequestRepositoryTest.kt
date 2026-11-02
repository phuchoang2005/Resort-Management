package org.mobile.resort.requests.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RequestType

class DefaultRequestRepositoryTest {
    @Test
    fun createAddsNewRequestForStayingBooking() {
        val repository = DefaultRequestRepository()
        val booking = repository.stayingBookings().single()

        val created = repository.create(booking.id, RequestType.MAINTENANCE, "Điều hòa không mát")

        assertEquals(RequestStatus.NEW, created.status)
        assertTrue(repository.requestsFor(booking.id).any { it.id == created.id })
    }

    @Test
    fun cancelRejectsRequestThatIsNoLongerNew() {
        val repository = DefaultRequestRepository()
        val id = repository.requestsFor(repository.stayingBookings().single().id).single().id
        repository.cancel(id)

        val error = runCatching { repository.cancel(id) }.exceptionOrNull()

        assertTrue(error is RequestValidationException)
    }

    @Test
    fun descriptionCannotExceedFiveHundredCharacters() {
        val repository = DefaultRequestRepository()
        val error = runCatching {
            repository.create(repository.stayingBookings().single().id, RequestType.OTHER, "x".repeat(501))
        }.exceptionOrNull()

        assertTrue(error is RequestValidationException)
    }
}
