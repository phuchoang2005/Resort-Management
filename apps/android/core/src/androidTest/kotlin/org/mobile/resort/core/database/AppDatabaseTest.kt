package org.mobile.resort.core.database

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mobile.resort.core.database.booking.CachedBookingEntity

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After fun tearDown() = db.close()

    @Test
    fun upsertedBookingIsObservedByGuest() = runTest {
        val booking =
            CachedBookingEntity(
                id = "b1",
                code = "BK001",
                guestId = "g1",
                roomId = "r1",
                checkIn = "2026-12-20",
                checkOut = "2026-12-22",
                guests = 2,
                status = "CONFIRMED",
                nightlyPriceSnapshotVnd = 500_000,
                totalAmountVnd = 1_000_000,
            )
        db.bookingDao().upsert(listOf(booking))

        assertEquals(listOf(booking), db.bookingDao().observeMine("g1").first())
        assertEquals(emptyList<CachedBookingEntity>(), db.bookingDao().observeMine("g2").first())
    }
}
