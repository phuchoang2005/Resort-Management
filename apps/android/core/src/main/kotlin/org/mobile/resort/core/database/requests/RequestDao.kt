package org.mobile.resort.core.database.requests

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

data class CachedRequestSnapshot(
    val requests: List<CachedSupportRequestEntity>,
    val history: List<CachedRequestHistoryEntity>,
)

@Dao
interface RequestDao {
    @Query(
        "SELECT * FROM cached_support_request WHERE guestId = :guestId AND bookingId = :bookingId ORDER BY createdAt DESC, id"
    )
    suspend fun requests(guestId: String, bookingId: String): List<CachedSupportRequestEntity>

    @Query(
        """
        SELECT history.* FROM cached_request_history AS history
        JOIN cached_support_request AS request ON request.guestId = history.guestId AND request.id = history.requestId
        WHERE request.guestId = :guestId AND request.bookingId = :bookingId
        ORDER BY history.position
    """
    )
    suspend fun history(guestId: String, bookingId: String): List<CachedRequestHistoryEntity>

    @Transaction
    suspend fun snapshot(guestId: String, bookingId: String): CachedRequestSnapshot =
        CachedRequestSnapshot(requests(guestId, bookingId), history(guestId, bookingId))

    @Upsert suspend fun upsertRequests(rows: List<CachedSupportRequestEntity>)

    @Upsert suspend fun upsertHistory(rows: List<CachedRequestHistoryEntity>)

    @Query("DELETE FROM cached_support_request WHERE guestId = :guestId AND bookingId = :bookingId")
    suspend fun deleteForBooking(guestId: String, bookingId: String)

    @Query("DELETE FROM cached_request_history WHERE guestId = :guestId AND requestId = :requestId")
    suspend fun deleteHistory(guestId: String, requestId: String)

    @Query("DELETE FROM cached_support_request WHERE :guestId IS NULL OR guestId != :guestId")
    suspend fun clearExcept(guestId: String?)

    @Transaction
    suspend fun replace(guestId: String, bookingId: String, snapshot: CachedRequestSnapshot) {
        deleteForBooking(guestId, bookingId)
        upsertRequests(snapshot.requests)
        upsertHistory(snapshot.history)
    }

    @Transaction
    suspend fun save(row: CachedSupportRequestEntity, history: List<CachedRequestHistoryEntity>) {
        upsertRequests(listOf(row))
        deleteHistory(row.guestId, row.id)
        upsertHistory(history)
    }
}
