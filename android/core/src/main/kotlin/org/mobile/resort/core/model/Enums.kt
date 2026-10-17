package org.mobile.resort.core.model

enum class BookingStatus { CONFIRMED, CHECKED_IN, CHECKED_OUT, CANCELLED }

enum class RoomStatus { AVAILABLE, OCCUPIED, DIRTY, MAINTENANCE }

enum class ServiceBookingStatus { BOOKED, DONE, CANCELLED }

enum class RequestStatus { NEW, IN_PROGRESS, DONE, CANCELLED }

enum class Role { GUEST, STAFF, ADMIN }
