package org.mobile.resort.staff.data

import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.CustomServiceStatus
import org.mobile.resort.core.model.RequestSource
import org.mobile.resort.core.model.RequestStatus
import org.mobile.resort.core.model.RoomStatus
import org.mobile.resort.core.model.ServiceBookingStatus
import org.mobile.resort.core.network.ApiClientFactory
import org.mobile.resort.core.network.ApiErrorMapper
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.session.SessionManager
import org.mobile.resort.staff.ui.model.StaffBookingItem
import org.mobile.resort.staff.ui.model.StaffCheckOutItem
import org.mobile.resort.staff.ui.model.StaffCustomServiceItem
import org.mobile.resort.staff.ui.model.StaffCustomServiceOffer
import org.mobile.resort.staff.ui.model.StaffInvoiceItem
import org.mobile.resort.staff.ui.model.StaffInvoiceLineItem
import org.mobile.resort.staff.ui.model.StaffRequestItem
import org.mobile.resort.staff.ui.model.StaffRoomItem
import org.mobile.resort.staff.ui.model.StaffServiceItem

/** Repository mạng cho phiên STAFF. Mọi thao tác ghi đi qua API và tải lại dữ liệu đã commit. */
class LiveStaffRepository(
    private val session: SessionManager,
    private val client: HttpClient = ApiClientFactory.client,
    private val endpoint: () -> String = { ApiClientFactory.baseUrl },
) : StaffRepository {
    private val paymentKeys = mutableMapOf<Pair<String, String>, String>()
    private val offerKeys = mutableMapOf<Pair<String, String>, String>()
    private val _bookings = MutableStateFlow<List<StaffBookingItem>>(emptyList())
    private val _rooms = MutableStateFlow<List<StaffRoomItem>>(emptyList())
    private val _serviceBookings = MutableStateFlow<List<StaffServiceItem>>(emptyList())
    private val _requests = MutableStateFlow<List<StaffRequestItem>>(emptyList())
    private val _customServiceRequests = MutableStateFlow<List<StaffCustomServiceItem>>(emptyList())
    override val bookings: StateFlow<List<StaffBookingItem>> = _bookings.asStateFlow()
    override val rooms: StateFlow<List<StaffRoomItem>> = _rooms.asStateFlow()
    override val serviceBookings: StateFlow<List<StaffServiceItem>> = _serviceBookings.asStateFlow()
    override val requests: StateFlow<List<StaffRequestItem>> = _requests.asStateFlow()
    override val customServiceRequests: StateFlow<List<StaffCustomServiceItem>> = _customServiceRequests.asStateFlow()

    override fun clear() {
        _bookings.value = emptyList()
        _rooms.value = emptyList()
        _serviceBookings.value = emptyList()
        _requests.value = emptyList()
        _customServiceRequests.value = emptyList()
        paymentKeys.clear()
        offerKeys.clear()
    }

    private suspend fun request(
        path: String,
        method: String = "GET",
        payload: JsonObject? = null,
        key: String? = null,
    ): JsonObject {
        val owner = session.session.value
        val token = owner?.accessToken ?: throw ApiException("UNAUTHENTICATED", "Chưa đăng nhập")
        val url = "${endpoint()}/$path"
        val response =
            when (method) {
                "POST" ->
                    client.post(url) {
                        header("Authorization", "Bearer $token")
                        if (key != null) header("Idempotency-Key", key)
                        contentType(ContentType.Application.Json)
                        setBody(payload?.toString() ?: "{}")
                    }
                "PATCH" ->
                    client.patch(url) {
                        header("Authorization", "Bearer $token")
                        contentType(ContentType.Application.Json)
                        setBody(payload?.toString() ?: "{}")
                    }
                else -> client.get(url) { header("Authorization", "Bearer $token") }
            }
        val text = response.bodyAsText()
        if (response.status.value == 401) session.logoutIfCurrent(owner)
        if (session.session.value != owner) throw CancellationException("Phiên đăng nhập đã thay đổi.")
        if (response.status.value !in 200..299) throw ApiErrorMapper.parse(response.status.value, text)
        return Json.parseToJsonElement(text).jsonObject
    }

    override suspend fun loadBookings(): Result<List<StaffBookingItem>> = runCatching {
        val items = request("staff/bookings").items()
        if (items.any { it.optional("roomNumber") == null && it.get("room") == null }) loadRooms().getOrThrow()
        items.map { it.booking() }.also { _bookings.value = it }
    }

    override suspend fun loadRooms(): Result<List<StaffRoomItem>> = runCatching {
        request("staff/rooms").items().map { it.room() }.also { _rooms.value = it }
    }

    override suspend fun loadServiceBookings(): Result<List<StaffServiceItem>> = runCatching {
        request("staff/service-bookings").items().map { it.service() }.also { _serviceBookings.value = it }
    }

    override suspend fun loadRequests(): Result<List<StaffRequestItem>> = runCatching {
        val owner = session.session.value
        val paths =
            listOf("staff/requests") + listOf("DONE", "DECLINED", "CANCELLED").map { "staff/requests?status=$it" }
        coroutineScope {
            paths
                .map { path -> async { request(path).items() } }
                .awaitAll()
                .flatten()
                .map { it.supportRequest() }
                .distinctBy { it.id }
        }
            .also {
                if (session.session.value != owner) throw CancellationException("Phiên đăng nhập đã thay đổi.")
                _requests.value = it
            }
    }

    override suspend fun loadCustomServiceRequests(status: CustomServiceStatus?): Result<List<StaffCustomServiceItem>> =
        runCatching {
            val owner = session.session.value
            val loaded =
                if (status != null) {
                    request("staff/custom-service-requests?status=${status.name}").items().map {
                        it.customServiceRequest()
                    }
                } else {
                    val paths =
                        listOf("staff/custom-service-requests") +
                            listOf("ACCEPTED", "DECLINED", "EXPIRED").map { "staff/custom-service-requests?status=$it" }
                    coroutineScope {
                        paths
                            .map { path -> async { request(path).items() } }
                            .awaitAll()
                            .flatten()
                            .map { it.customServiceRequest() }
                            .distinctBy { it.id }
                    }
                }
            if (session.session.value != owner) throw CancellationException("Phiên đăng nhập đã thay đổi.")
            _customServiceRequests.value = loaded
            loaded
        }

    override suspend fun loadInvoice(bookingId: String): Result<StaffInvoiceItem> = runCatching {
        val booking =
            findBooking(bookingId)
                ?: loadBookings().getOrThrow().firstOrNull { it.id == bookingId }
                ?: error("Không tìm thấy booking")
        request("bookings/$bookingId/invoice").invoice(booking)
    }

    override suspend fun loadCheckOut(bookingId: String): Result<StaffCheckOutItem> = runCatching {
        val booking =
            findBooking(bookingId)
                ?: loadBookings().getOrThrow().firstOrNull { it.id == bookingId }
                ?: error("Không tìm thấy booking")
        val invoice = loadInvoice(bookingId).getOrThrow()
        val room =
            findRoomByNumber(booking.roomNumber)
                ?: loadRooms().getOrThrow().firstOrNull { it.number == booking.roomNumber }
        val pending =
            loadServiceBookings().getOrThrow().count {
                it.bookingId == bookingId && it.status == ServiceBookingStatus.BOOKED
            }
        StaffCheckOutItem(
            booking.id,
            booking.code,
            booking.guestName,
            "",
            booking.roomNumber,
            room?.roomTypeName ?: "",
            booking.checkInDate,
            booking.checkOutDate,
            invoice.totalVnd,
            invoice.paidVnd,
            pending,
        )
    }

    override fun findBooking(bookingId: String): StaffBookingItem? = _bookings.value.firstOrNull { it.id == bookingId }

    override fun findRoomByNumber(roomNumber: String): StaffRoomItem? =
        _rooms.value.firstOrNull { it.number == roomNumber }

    override suspend fun checkIn(bookingId: String): Result<StaffBookingItem> = runCatching {
        try {
            request("staff/bookings/$bookingId/check-in", "POST")
        } catch (error: Exception) {
            loadBookings()
            loadRooms()
            throw error
        }
        loadBookings().getOrThrow().first { it.id == bookingId }.also { loadRooms().getOrThrow() }
    }

    override suspend fun recordPayment(bookingId: String, method: String): Result<StaffInvoiceItem> = runCatching {
        val booking = findBooking(bookingId) ?: loadBookings().getOrThrow().first { it.id == bookingId }
        val intent = bookingId to method
        val key = paymentKeys.getOrPut(intent) { UUID.randomUUID().toString() }
        request("staff/bookings/$bookingId/record-payment", "POST", buildJsonObject { put("method", method) }, key)
            .invoice(booking)
            .also { paymentKeys.remove(intent) }
    }

    override suspend fun checkOut(bookingId: String): Result<StaffCheckOutItem> = runCatching {
        try {
            request("staff/bookings/$bookingId/check-out", "POST")
        } catch (error: Exception) {
            loadBookings()
            loadRooms()
            loadRequests()
            throw error
        }
        loadBookings().getOrThrow()
        loadRooms().getOrThrow()
        loadRequests().getOrThrow()
        loadCheckOut(bookingId).getOrThrow()
    }

    override suspend fun completeService(serviceBookingId: String): Result<StaffServiceItem> = runCatching {
        try {
            request("staff/service-bookings/$serviceBookingId/complete", "POST")
        } catch (error: Exception) {
            loadServiceBookings()
            throw error
        }
        loadServiceBookings().getOrThrow().first { it.id == serviceBookingId }
    }

    override suspend fun cancelService(serviceBookingId: String, reason: String): Result<StaffServiceItem> =
        runCatching {
            try {
                request(
                    "staff/service-bookings/$serviceBookingId/cancel",
                    "POST",
                    buildJsonObject { put("reason", reason.trim()) },
                )
            } catch (error: Exception) {
                loadServiceBookings()
                throw error
            }
            loadServiceBookings().getOrThrow().first { it.id == serviceBookingId }
        }

    override suspend fun claimRequest(requestId: String, staffName: String): Result<StaffRequestItem> =
        updateRequest(requestId, "claim")

    override suspend fun completeRequest(requestId: String, resolutionNote: String?): Result<StaffRequestItem> =
        updateRequest(
                requestId,
                "complete",
                buildJsonObject {
                    resolutionNote?.trim()?.takeIf { it.isNotEmpty() }?.let { put("resolutionNote", it) }
                },
            )
            .also { result ->
                if (result.getOrNull()?.source == RequestSource.CHECKOUT) loadRooms()
            }

    override suspend fun declineRequest(requestId: String, reason: String): Result<StaffRequestItem> =
        updateRequest(requestId, "decline", buildJsonObject { put("reason", reason.trim()) })

    override suspend fun submitCustomServiceOffer(
        requestId: String,
        description: String,
        startsAt: String,
        priceVnd: Long,
        expiresAt: String,
    ): Result<StaffCustomServiceItem> = runCatching {
        val desc = description.trim()
        val start = startsAt.trim()
        val expires = expiresAt.trim()
        val fingerprint = "$desc|$start|$priceVnd|$expires"
        val intent = requestId to fingerprint
        val key = offerKeys.getOrPut(intent) { UUID.randomUUID().toString() }
        val payload = buildJsonObject {
            put("description", desc)
            put("startsAt", start)
            put("priceVnd", priceVnd)
            put("expiresAt", expires)
        }
        try {
            val updated =
                request("staff/custom-service-requests/$requestId/offer", "POST", payload, key).customServiceRequest()
            offerKeys.remove(intent)
            _customServiceRequests.update { rows ->
                if (rows.any { it.id == updated.id }) rows.map { if (it.id == updated.id) updated else it }
                else rows + updated
            }
            updated
        } catch (error: CancellationException) {
            throw error
        } catch (error: ApiException) {
            if (error.code != "HTTP_503" && error.code != "HTTP_500") offerKeys.remove(intent)
            loadCustomServiceRequests()
            throw error
        }
    }

    override suspend fun declineCustomServiceRequest(
        requestId: String,
        reason: String,
    ): Result<StaffCustomServiceItem> = runCatching {
        val payload = buildJsonObject { put("reason", reason.trim()) }
        try {
            val updated =
                request("staff/custom-service-requests/$requestId/decline", "POST", payload).customServiceRequest()
            _customServiceRequests.update { rows ->
                if (rows.any { it.id == updated.id }) rows.map { if (it.id == updated.id) updated else it }
                else rows + updated
            }
            updated
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            loadCustomServiceRequests()
            throw error
        }
    }

    private suspend fun updateRequest(
        requestId: String,
        action: String,
        payload: JsonObject? = null,
    ): Result<StaffRequestItem> =
        try {
            val updated = request("staff/requests/$requestId/$action", "POST", payload).supportRequest()
            _requests.update { rows ->
                if (rows.any { it.id == updated.id }) rows.map { if (it.id == updated.id) updated else it }
                else rows + updated
            }
            Result.success(updated)
        } catch (error: CancellationException) {
            throw error
        } catch (error: Exception) {
            loadRequests()
            Result.failure(error)
        }

    override suspend fun changeRoomStatus(roomId: String, newStatus: RoomStatus): Result<StaffRoomItem> = runCatching {
        try {
            request("rooms/$roomId/status", "PATCH", buildJsonObject { put("status", newStatus.name) })
        } catch (error: Exception) {
            loadRooms()
            throw error
        }
        loadRooms().getOrThrow().first { it.id == roomId }
    }

    private fun JsonObject.items(): List<JsonObject> = getValue("items").jsonArray.map { it.jsonObject }

    private fun JsonObject.text(key: String): String = getValue(key).jsonPrimitive.content

    private fun JsonObject.optional(key: String): String? =
        get(key)?.jsonPrimitive?.content?.takeUnless { it == "null" }

    private fun JsonObject.long(key: String): Long = text(key).toLong()

    private fun JsonObject.int(key: String): Int = text(key).toInt()

    private fun displayDate(value: String): String = runCatching {
        LocalDate.parse(value).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    }
        .getOrDefault(value)

    private fun displayTime(value: String): String = runCatching {
        Instant.parse(value)
            .atZone(ZoneId.of("Asia/Ho_Chi_Minh"))
            .format(DateTimeFormatter.ofPattern("HH:mm - dd/MM/yyyy"))
    }
        .getOrDefault(value)

    private fun JsonObject.booking(): StaffBookingItem {
        val roomNumber =
            optional("roomNumber")
                ?: get("room")?.jsonObject?.optional("number")
                ?: _rooms.value.firstOrNull { it.id == optional("roomId") }?.number
                ?: "?"
        return StaffBookingItem(
            text("id"),
            text("code"),
            optional("guestName") ?: "Khách ${optional("guestId")?.take(8).orEmpty()}",
            roomNumber,
            displayDate(text("checkIn")),
            displayDate(text("checkOut")),
            int("guests"),
            BookingStatus.valueOf(text("status")),
            long("totalAmountVnd"),
        )
    }

    private fun JsonObject.room() =
        StaffRoomItem(
            text("id"),
            text("number"),
            getValue("roomType").jsonObject.text("name"),
            getValue("roomType").jsonObject.int("capacity"),
            RoomStatus.valueOf(text("status")),
        )

    private fun JsonObject.service(): StaffServiceItem {
        val booking = _bookings.value.firstOrNull { it.id == optional("bookingId") }
        return StaffServiceItem(
            text("id"),
            optional("serviceName") ?: "Dịch vụ",
            optional("guestName") ?: booking?.guestName ?: "Khách",
            optional("roomNumber") ?: booking?.roomNumber ?: "?",
            displayTime(text("startsAt")),
            long("priceSnapshotVnd"),
            ServiceBookingStatus.valueOf(text("status")),
            text("bookingId"),
            optional("specialInstructions"),
        )
    }

    private fun JsonObject.supportRequest(): StaffRequestItem {
        val title =
            when (text("type")) {
                "HOUSEKEEPING" -> "Dọn phòng"
                "AMENITY" -> "Tiện nghi"
                "MAINTENANCE" -> "Bảo trì"
                "TRANSFER" -> "Xe đưa đón"
                else -> "Yêu cầu khác"
            }
        val transfer = get("transfer")?.takeUnless { it.toString() == "null" }?.jsonObject
        val detail = buildList {
            add(text("description"))
            if (transfer != null) {
                val from = transfer.optional("fromPlaceName") ?: transfer.optional("fromPlaceId")
                val to = transfer.optional("toPlaceName") ?: transfer.optional("toPlaceId")
                if (from != null && to != null) add("$from → $to")
                add(displayTime(transfer.text("requestedAt")))
                add("${transfer.int("passengers")} khách")
                transfer.optional("luggageNote")?.let { add("Hành lý · $it") }
            }
        }
            .joinToString(" • ")
        val assignedTo = optional("assignedTo")
        val assignedName =
            optional("assignedStaffName")
                ?: when (assignedTo) {
                    null -> null
                    session.session.value?.userId -> session.session.value?.fullName
                    else -> "Nhân viên khác"
                }
        val booking = _bookings.value.firstOrNull { it.id == optional("bookingId") }
        val roomNumber =
            optional("roomNumber")
                ?: booking?.roomNumber
                ?: _rooms.value.firstOrNull { it.id == optional("roomId") }?.number
                ?: "?"
        return StaffRequestItem(
            text("id"),
            title,
            optional("guestName") ?: booking?.guestName ?: "Khách",
            roomNumber,
            displayTime(text("createdAt")),
            detail,
            assignedName,
            RequestStatus.valueOf(text("status")),
            assignedTo,
            RequestSource.valueOf(text("source")),
            optional("resolutionNote"),
        )
    }

    private fun JsonObject.customServiceRequest(): StaffCustomServiceItem {
        val offerObj = get("offer")?.takeUnless { it.toString() == "null" }?.jsonObject
        val offer = offerObj?.let {
            StaffCustomServiceOffer(
                description = it.text("description"),
                startsAt = it.text("startsAt"),
                priceVnd = it.long("priceVnd"),
                expiresAt = it.text("expiresAt"),
            )
        }
        val booking = _bookings.value.firstOrNull { it.id == optional("bookingId") }
        return StaffCustomServiceItem(
            id = text("id"),
            bookingId = text("bookingId"),
            serviceId = optional("serviceId"),
            description = text("description"),
            preferredAt = text("preferredAt"),
            participants = int("participants"),
            status = CustomServiceStatus.valueOf(text("status")),
            offer = offer,
            declineReason = optional("declineReason"),
            serviceBookingId = optional("serviceBookingId"),
            guestName = optional("guestName") ?: booking?.guestName,
            roomNumber = optional("roomNumber") ?: booking?.roomNumber,
        )
    }

    private fun JsonObject.invoice(booking: StaffBookingItem): StaffInvoiceItem =
        StaffInvoiceItem(
            bookingId = booking.id,
            bookingCode = booking.code,
            guestName = booking.guestName,
            roomNumber = booking.roomNumber,
            totalVnd = long("totalVnd"),
            paidVnd = long("paidVnd"),
            balanceVnd = long("balanceVnd"),
            items =
                items()
                    .filter { it.text("active") == "true" }
                    .map {
                        StaffInvoiceLineItem(
                            it.text("id"),
                            it.text("type"),
                            if (it.text("type") == "ROOM") "Tiền phòng" else "Dịch vụ",
                            it.long("amountVnd"),
                        )
                    },
        )
}
