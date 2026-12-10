package org.mobile.resort.core.database.booking

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Query("SELECT * FROM cached_booking WHERE guest_id = :guestId ORDER BY check_in DESC")
    fun observeMine(guestId: String): Flow<List<CachedBookingEntity>>

    @Query("SELECT * FROM cached_booking WHERE guest_id = :guestId ORDER BY check_in DESC")
    suspend fun getMine(guestId: String): List<CachedBookingEntity>

    @Query("SELECT * FROM cached_booking WHERE id = :id AND guest_id = :guestId")
    suspend fun getMineById(guestId: String, id: String): CachedBookingEntity?

    @Upsert
    suspend fun upsert(bookings: List<CachedBookingEntity>)

    @Query("DELETE FROM cached_booking WHERE guest_id = :guestId")
    suspend fun deleteMine(guestId: String)

    @Transaction
    suspend fun replaceMine(guestId: String, bookings: List<CachedBookingEntity>) {
        deleteMine(guestId)
        upsert(bookings)
    }

    @Query("DELETE FROM cached_booking")
    suspend fun clear()
}
