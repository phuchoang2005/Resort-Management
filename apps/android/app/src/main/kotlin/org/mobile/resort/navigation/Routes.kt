package org.mobile.resort.navigation

import org.mobile.resort.core.model.Role
import org.mobile.resort.core.session.Session

const val LOGIN = "login"
internal const val REGISTER = "register"
const val GUEST = "guest"
const val STAFF = "staff"
const val ADMIN = "admin"
internal const val GUEST_EXPLORE = "guest_explore"
internal const val GUEST_PLACE_DETAIL = "guest/explore/places/{placeId}"
internal const val GUEST_STAYS = "guest_stays"
internal const val GUEST_STAY_SEARCH = "guest_stays/search"
internal const val GUEST_STAY_DETAIL = "guest_stays/{bookingId}"
internal const val GUEST_STAY_INVOICE = "guest_stays/{bookingId}/invoice"
internal const val GUEST_SERVICES = "guest_services"
internal const val GUEST_REQUESTS = "guest_requests"
internal const val GUEST_SUPPORT = GUEST_REQUESTS
internal const val GUEST_REQUEST_CREATE = "guest_requests/create?bookingId={bookingId}&transfer={transfer}"
internal const val GUEST_REQUEST_DETAIL = "guest_requests/{bookingId}/{requestId}"
internal const val STAFF_HOME = "staff_home"
internal const val STAFF_BOOKINGS = "staff/bookings"
internal const val STAFF_SERVICES = "staff/services"
internal const val STAFF_CUSTOM_SERVICES = "staff/custom-services"
internal const val STAFF_REQUESTS = "staff/requests"
internal const val STAFF_ROOMS = "staff/rooms"
internal const val STAFF_CHECK_IN = "staff/bookings/{bookingId}/check-in"
internal const val STAFF_INVOICE = "staff/bookings/{bookingId}/invoice"
internal const val STAFF_CHECK_OUT = "staff/bookings/{bookingId}/check-out"
internal const val ADMIN_HOME = "admin_home"
internal const val ADMIN_ROOM_TYPES = "admin/room-types"
internal const val ADMIN_ROOMS = "admin/rooms"
internal const val ADMIN_SERVICES = "admin/services"
internal const val ADMIN_SERVICE_SLOTS = "admin/service-slots"
internal const val ADMIN_STAFF = "admin/staff"
internal const val MESSAGING_INBOX = "messaging"
internal const val MESSAGING_STAY_INBOX = "messaging/stay/{bookingId}"
internal const val MESSAGING_THREAD = "messaging/{conversationId}"

fun graphFor(session: Session?): String =
    when (session?.role) {
        null -> LOGIN
        Role.GUEST -> GUEST
        Role.STAFF -> STAFF
        Role.ADMIN -> ADMIN
    }

internal fun guestRequest(bookingId: String, requestId: String) = "guest_requests/$bookingId/$requestId"

internal fun createGuestRequest(bookingId: String, transfer: Boolean) =
    "guest_requests/create?bookingId=$bookingId&transfer=$transfer"

internal fun stayMessagingInbox(bookingId: String) = "messaging/stay/$bookingId"

internal fun stayDetail(id: String) = "guest_stays/$id"

internal fun guestPlace(id: String) = "guest/explore/places/$id"

internal fun stayInvoice(id: String) = "guest_stays/$id/invoice"

internal fun staffCheckIn(id: String) = "staff/bookings/$id/check-in"

internal fun staffInvoice(id: String) = "staff/bookings/$id/invoice"

internal fun staffCheckOut(id: String) = "staff/bookings/$id/check-out"

internal fun messagingThread(id: String) = "messaging/$id"
