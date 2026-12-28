package org.mobile.resort.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import org.mobile.resort.core.database.booking.BookingDao
import org.mobile.resort.core.database.booking.CachedBookingEntity
import org.mobile.resort.core.database.requests.CachedRequestHistoryEntity
import org.mobile.resort.core.database.requests.CachedSupportRequestEntity
import org.mobile.resort.core.database.requests.RequestDao

@Database(
    entities = [CachedBookingEntity::class, CachedSupportRequestEntity::class, CachedRequestHistoryEntity::class],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao

    abstract fun requestDao(): RequestDao

    companion object {
        val MIGRATION_1_2 =
            object : Migration(1, 2) {
                override fun migrate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        """
                        CREATE TABLE cached_support_request (
                            guestId TEXT NOT NULL, id TEXT NOT NULL, bookingId TEXT NOT NULL, roomId TEXT NOT NULL,
                            type TEXT NOT NULL, source TEXT NOT NULL, description TEXT NOT NULL, status TEXT NOT NULL,
                            assignedTo TEXT, createdAt TEXT NOT NULL, updatedAt TEXT NOT NULL,
                            resolutionNote TEXT, declineReason TEXT, PRIMARY KEY(guestId, id)
                        )
                        """
                            .trimIndent()
                    )
                    db.execSQL(
                        "CREATE INDEX index_cached_support_request_guestId_bookingId ON cached_support_request (guestId, bookingId)"
                    )
                    db.execSQL(
                        """
                        CREATE TABLE cached_request_history (
                            guestId TEXT NOT NULL, requestId TEXT NOT NULL, id TEXT NOT NULL, fromStatus TEXT,
                            toStatus TEXT NOT NULL, actorId TEXT, changedAt TEXT NOT NULL, position INTEGER NOT NULL,
                            PRIMARY KEY(guestId, requestId, id),
                            FOREIGN KEY(guestId, requestId) REFERENCES cached_support_request(guestId, id) ON DELETE CASCADE
                        )
                        """
                            .trimIndent()
                    )
                }
            }

        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "resort_cache.db")
                .addMigrations(MIGRATION_1_2)
                .build()
    }
}
