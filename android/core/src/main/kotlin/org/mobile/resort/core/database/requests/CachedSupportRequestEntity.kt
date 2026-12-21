package org.mobile.resort.core.database.requests

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "cached_support_request",
    primaryKeys = ["guestId", "id"],
    indices = [Index(value = ["guestId", "bookingId"])],
)
data class CachedSupportRequestEntity(
    val guestId: String,
    val id: String,
    val bookingId: String,
    val roomId: String,
    val type: String,
    val source: String,
    val description: String,
    val status: String,
    val assignedTo: String?,
    val createdAt: String,
    val updatedAt: String,
    val resolutionNote: String?,
    val declineReason: String?,
)
