package org.mobile.resort.booking.data

import org.mobile.resort.core.database.booking.BookingDao
import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.session.SessionManager

class BookingFeatureFactory(session: SessionManager, dao: BookingDao) {
    val repository: BookingRepository =
        DefaultBookingRepository(
            api =
                KtorBookingApi(
                    client = ApiClientFactory.client,
                    baseUrl = { ApiClientFactory.baseUrl },
                    accessToken = { session.session.value?.accessToken },
                    onUnauthorized = session::logout,
                ),
            cache = dao,
            currentGuestId = { session.session.value?.userId },
        )
}
