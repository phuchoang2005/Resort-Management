package org.mobile.resort.requests.data

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.mobile.resort.core.database.requests.CachedRequestSnapshot
import org.mobile.resort.core.database.requests.RequestDao
import org.mobile.resort.core.model.BookingStatus
import org.mobile.resort.core.model.Role
import org.mobile.resort.core.network.ApiException
import org.mobile.resort.core.network.dto.CreateSupportRequestDto
import org.mobile.resort.core.network.dto.SupportRequestDto
import org.mobile.resort.core.session.Session
import org.mobile.resort.core.session.SessionManager

internal class DefaultRequestRepository(
    private val api: RequestApi,
    private val cache: RequestDao,
    private val sessions: SessionManager,
) : RequestRepository {
    // Serialize the snapshots and mutations for a booking so a stale list cannot overwrite a newer action.
    private val requestsLock = Mutex()
    private val cacheLock = Mutex()

    suspend fun clearInactiveAccounts() = cacheLock.withLock {
        cache.clearExcept(sessions.session.value?.takeIf { it.role == Role.GUEST }?.userId)
    }

    override suspend fun stayingBookings(): List<StayingBooking> = authenticated { _, token ->
        api.bookings(token)
            .filter { it.status == BookingStatus.CHECKED_IN }
            .map { stay ->
                val number =
                    try {
                        stay.room?.number ?: api.booking(token, stay.id).room?.number
                    } catch (_: IOException) {
                        null
                    } catch (error: ApiException) {
                        if (error.code == "UNAUTHENTICATED") throw error
                        null
                    }
                StayingBooking(stay.id, stay.code, number)
            }
    }

    override suspend fun places(): List<RequestPlace> = authenticated { _, token -> api.places(token) }

    override suspend fun requestsFor(bookingId: String): RequestLoad = authenticated { session, token ->
        requestsLock.withLock {
            requireCurrent(session)
            val rows =
                try {
                    api.requests(token, bookingId)
                } catch (error: IOException) {
                    val cached = cacheLock.withLock {
                        requireCurrent(session)
                        cache.snapshot(session.userId, bookingId).toDtos()
                    }
                    if (cached.isEmpty()) throw error
                    return@withLock RequestLoad(cached, fromCache = true)
                }
            cacheLock.withLock {
                requireCurrent(session)
                cache.replace(
                    session.userId,
                    bookingId,
                    CachedRequestSnapshot(
                        rows.map { it.toCache(session.userId) },
                        rows.flatMap { it.historyToCache(session.userId) },
                    ),
                )
            }
            RequestLoad(rows)
        }
    }

    override suspend fun create(bookingId: String, key: String, body: CreateSupportRequestDto): SupportRequestDto =
        mutate { token ->
            api.create(token, bookingId, key, body)
        }

    override suspend fun cancel(bookingId: String, id: String): SupportRequestDto = mutate { token ->
        api.cancel(token, id).also { check(it.bookingId == bookingId) { "Yêu cầu không thuộc kỳ ở đã chọn." } }
    }

    private suspend fun mutate(send: suspend (String) -> SupportRequestDto): SupportRequestDto =
        authenticated { session, token ->
            requestsLock.withLock {
                requireCurrent(session)
                val row = send(token)
                cacheLock.withLock {
                    requireCurrent(session)
                    cache.save(row.toCache(session.userId), row.historyToCache(session.userId))
                }
                row
            }
        }

    private suspend fun <T> authenticated(block: suspend (Session, String) -> T): T {
        val session =
            sessions.session.value?.takeIf { it.role == Role.GUEST }
                ?: throw ApiException("UNAUTHENTICATED", "Chưa đăng nhập.")
        val token = session.accessToken ?: throw ApiException("UNAUTHENTICATED", "Chưa đăng nhập.")
        return try {
            block(session, token).also { requireCurrent(session) }
        } catch (error: ApiException) {
            if (error.code == "UNAUTHENTICATED") {
                sessions.logoutIfCurrent(session)
                clearInactiveAccounts()
            }
            requireCurrent(session)
            throw error
        }
    }

    private fun requireCurrent(expected: Session) {
        if (sessions.session.value != expected) throw CancellationException("Phiên đăng nhập đã thay đổi.")
    }
}
