package org.mobile.resort.requests.data

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.OutgoingContent
import java.net.SocketTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mobile.resort.core.database.requests.CachedRequestHistoryEntity
import org.mobile.resort.core.database.requests.CachedSupportRequestEntity
import org.mobile.resort.core.database.requests.RequestDao
import org.mobile.resort.core.model.RequestType
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.network.dto.CreateSupportRequestDto
import org.mobile.resort.core.session.Session
import org.mobile.resort.core.session.SessionManager

class DefaultRequestRepositoryTest {
    private val guest = Session("guest", "Guest", Role.GUEST, "guest-token")
    private val other = Session("other", "Other", Role.GUEST, "other-token")
    private val session = SessionManager().apply { onLogin(guest) }
    private val cache = TestRequestDao()
    private val row =
        """
        {"id":"request","bookingId":"stay","roomId":"room","type":"AMENITY","source":"GUEST","description":"Khăn",
         "status":"NEW","assignedTo":null,"createdAt":"2027-01-15T01:00:00Z","updatedAt":"2027-01-15T01:00:00Z",
         "transfer":null,"resolutionNote":null,"declineReason":null,
         "history":[{"id":"first","fromStatus":null,"toStatus":"NEW","actorId":"guest","changedAt":"2027-01-15T01:00:00Z"}]}
        """
            .trimIndent()

    @Test
    fun loadsCheckedInBookingsAndRoomDetails() = runTest {
        HttpClient(
                MockEngine { request ->
                    assertEquals("Bearer guest-token", request.headers["Authorization"])
                    respond(
                        when (request.url.encodedPath) {
                            "/api/v1/bookings/mine" ->
                                """{"items":[{"id":"stay","code":"BK-1","status":"CHECKED_IN"},{"id":"old","code":"BK-0","status":"CHECKED_OUT"}]}"""
                            "/api/v1/bookings/stay" ->
                                """{"id":"stay","code":"BK-1","status":"CHECKED_IN","room":{"number":"A101"}}"""
                            else -> error(request.url.toString())
                        }
                    )
                }
            )
            .use { client ->
                assertEquals(listOf(StayingBooking("stay", "BK-1", "A101")), repo(client).stayingBookings())
            }
    }

    @Test
    fun serializesExactRetryAndCachesServerResponseOnly() = runTest {
        val writes = mutableListOf<Pair<String?, String>>()
        HttpClient(
                MockEngine { request ->
                    writes += request.headers["Idempotency-Key"] to request.payload()
                    if (writes.size == 1) throw SocketTimeoutException("timed out")
                    respond(row, HttpStatusCode.Created)
                }
            )
            .use { client ->
                val repo = repo(client)
                val dto = CreateSupportRequestDto(RequestType.AMENITY, "Khăn")
                assertTrue(runCatching { repo.create("stay", "same-key", dto) }.isFailure)
                assertTrue(cache.requests("guest", "stay").isEmpty())
                val created = repo.create("stay", "same-key", dto)
                assertEquals(writes.first(), writes.last())
                assertEquals("same-key", writes.first().first)
                assertFalse(writes.first().second.contains("transfer"))
                assertNull(created.transfer)
                assertNull(created.resolutionNote)
                assertNull(created.declineReason)
                assertNull(created.history.single().fromStatus)
                assertEquals("request", cache.snapshot("guest", "stay").requests.single().id)
            }
    }

    @Test
    fun exposesCachedHistoryWithoutTransferOnNetworkFailureAndClearsOn401() = runTest {
        var calls = 0
        val trip =
            row.replace("\"type\":\"AMENITY\"", "\"type\":\"TRANSFER\"")
                .replace(
                    "\"transfer\":null",
                    """"transfer":{"fromPlaceId":"spa","toPlaceId":"food","requestedAt":"2027-01-15T09:00:00+07:00","passengers":2,"luggageNote":null}""",
                )
        HttpClient(
                MockEngine {
                    when (++calls) {
                        1 -> respond("""{"items":[$trip]}""")
                        2 -> throw SocketTimeoutException("timed out")
                        else -> respond("{}", HttpStatusCode.Unauthorized)
                    }
                }
            )
            .use { client ->
                val repo = repo(client)
                assertNotNull(repo.requestsFor("stay").items.single().transfer)
                val offline = repo.requestsFor("stay")
                assertTrue(offline.fromCache)
                assertNull(offline.items.single().transfer)
                assertEquals("first", offline.items.single().history.single().id)
                assertTrue(runCatching { repo.requestsFor("stay") }.exceptionOrNull() is CancellationException)
                assertNull(session.session.value)
                assertTrue(cache.requests("guest", "stay").isEmpty())
            }
    }

    @Test
    fun lateResponseCannotPopulateCacheOrLogOutNewAccount() = runTest {
        for (status in listOf(HttpStatusCode.OK, HttpStatusCode.Unauthorized)) {
            session.onLogin(guest)
            HttpClient(
                    MockEngine {
                        session.onLogin(other)
                        respond("""{"items":[$row]}""", status)
                    }
                )
                .use { client ->
                    assertTrue(
                        runCatching { repo(client).requestsFor("stay") }.exceptionOrNull() is CancellationException
                    )
                    assertEquals(other, session.session.value)
                    assertTrue(cache.requests("guest", "stay").isEmpty())
                    assertTrue(cache.requests("other", "stay").isEmpty())
                }
        }
    }

    private fun repo(client: HttpClient) =
        DefaultRequestRepository(RequestApi(client) { "https://resort.test/api/v1" }, cache, session)

    private fun HttpRequestData.payload(): String = (body as OutgoingContent.ByteArrayContent).bytes().decodeToString()
}

private class TestRequestDao : RequestDao {
    private val rows = mutableListOf<CachedSupportRequestEntity>()
    private val events = mutableListOf<CachedRequestHistoryEntity>()

    override suspend fun requests(guestId: String, bookingId: String) = rows.filter {
        it.guestId == guestId && it.bookingId == bookingId
    }

    override suspend fun history(guestId: String, bookingId: String): List<CachedRequestHistoryEntity> {
        val ids = requests(guestId, bookingId).map { it.id }.toSet()
        return events.filter { it.guestId == guestId && it.requestId in ids }
    }

    override suspend fun upsertRequests(rows: List<CachedSupportRequestEntity>) {
        for (row in rows) {
            this.rows.removeAll { it.guestId == row.guestId && it.id == row.id }
            this.rows += row
        }
    }

    override suspend fun upsertHistory(rows: List<CachedRequestHistoryEntity>) {
        events += rows
    }

    override suspend fun deleteForBooking(guestId: String, bookingId: String) {
        requests(guestId, bookingId).forEach { deleteHistory(guestId, it.id) }
        rows.removeAll { it.guestId == guestId && it.bookingId == bookingId }
    }

    override suspend fun deleteHistory(guestId: String, requestId: String) {
        events.removeAll { it.guestId == guestId && it.requestId == requestId }
    }

    override suspend fun clearExcept(guestId: String?) {
        rows.removeAll { it.guestId != guestId }
        events.removeAll { it.guestId != guestId }
    }
}
