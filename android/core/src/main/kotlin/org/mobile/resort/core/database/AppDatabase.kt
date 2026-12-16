package org.mobile.resort.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import org.mobile.resort.core.database.booking.BookingDao
import org.mobile.resort.core.database.booking.CachedBookingEntity

@Database(entities = [CachedBookingEntity::class], version = 1, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookingDao(): BookingDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "resort_cache.db").build()
    }
}
