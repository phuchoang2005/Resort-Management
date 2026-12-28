package org.mobile.resort.core.database.requests

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "cached_request_history",
    primaryKeys = ["guestId", "requestId", "id"],
    foreignKeys =
        [
            ForeignKey(
                entity = CachedSupportRequestEntity::class,
                parentColumns = ["guestId", "id"],
                childColumns = ["guestId", "requestId"],
                onDelete = ForeignKey.CASCADE,
            )
        ],
)
data class CachedRequestHistoryEntity(
    val guestId: String,
    val requestId: String,
    val id: String,
    val fromStatus: String?,
    val toStatus: String,
    val actorId: String?,
    val changedAt: String,
    val position: Int,
)
