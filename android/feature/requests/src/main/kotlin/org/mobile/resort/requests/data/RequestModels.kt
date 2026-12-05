package org.mobile.resort.requests.data

data class StayingBooking(
    val id: String,
    val code: String,
    val roomNumber: String,
)

class RequestValidationException(message: String) : IllegalArgumentException(message)
