package org.mobile.resort.core.database.booking

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "cached_booking", indices = [Index("guest_id", "check_in")])
data class CachedBookingEntity(
    @PrimaryKey val id: String,
    val code: String,
    @ColumnInfo(name = "guest_id") val guestId: String,
    @ColumnInfo(name = "room_id") val roomId: String,
    @ColumnInfo(name = "check_in") val checkIn: String,
    @ColumnInfo(name = "check_out") val checkOut: String,
    val guests: Int,
    val status: String,
    @ColumnInfo(name = "nightly_price_snapshot_vnd") val nightlyPriceSnapshotVnd: Long,
    @ColumnInfo(name = "total_amount_vnd") val totalAmountVnd: Long,
)
