package org.mobile.resort.booking.data

import org.mobile.resort.booking.data.fake.FakeBookingRepository

class BookingFeatureFactory {
    val repository: BookingRepository = FakeBookingRepository()
}
