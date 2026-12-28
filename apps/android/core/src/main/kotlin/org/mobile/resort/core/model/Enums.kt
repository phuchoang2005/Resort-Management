package org.mobile.resort.core.model

enum class BookingStatus {
    CONFIRMED,
    CHECKED_IN,
    CHECKED_OUT,
    CANCELLED,
}

@kotlinx.serialization.Serializable
enum class RoomStatus {
    AVAILABLE,
    OCCUPIED,
    DIRTY,
    MAINTENANCE,
}

enum class ServiceBookingStatus {
    BOOKED,
    DONE,
    CANCELLED,
}

enum class RequestStatus {
    NEW,
    IN_PROGRESS,
    DONE,
    DECLINED,
    CANCELLED,
}

enum class RequestType {
    HOUSEKEEPING,
    AMENITY,
    MAINTENANCE,
    TRANSFER,
    OTHER,
}

enum class RequestSource {
    GUEST,
    CHECKOUT,
}

enum class CustomServiceStatus {
    PENDING_REVIEW,
    OFFERED,
    ACCEPTED,
    DECLINED,
    EXPIRED,
}

enum class Role {
    GUEST,
    STAFF,
    ADMIN,
}
