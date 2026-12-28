package org.mobile.resort.core.database

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mobile.resort.core.database.requests.CachedRequestHistoryEntity
import org.mobile.resort.core.database.requests.CachedSupportRequestEntity

@RunWith(AndroidJUnit4::class)
class RequestCacheMigrationTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    @get:Rule val helper = MigrationTestHelper(instrumentation, AppDatabase::class.java)

    @Test
    fun migratesBookingAndIsolatesRequestsAndHistoryByGuest() = runTest {
        val name = "requests-migration.db"
        instrumentation.targetContext.deleteDatabase(name)
        helper.createDatabase(name, 1).use { db ->
            db.execSQL(
                """
                INSERT INTO cached_booking (id, code, guest_id, room_id, check_in, check_out, guests, status,
                    nightly_price_snapshot_vnd, total_amount_vnd)
                VALUES ('stay', 'BK1', 'guest', 'room', '2027-01-14', '2027-01-16', 1, 'CHECKED_IN', 500, 1000)
                """
                    .trimIndent()
            )
        }
        helper.runMigrationsAndValidate(name, 2, true, AppDatabase.MIGRATION_1_2).close()
        val db =
            Room.databaseBuilder(instrumentation.targetContext, AppDatabase::class.java, name)
                .addMigrations(AppDatabase.MIGRATION_1_2)
                .build()
        try {
            assertEquals("BK1", db.bookingDao().getMineById("guest", "stay")?.code)
            val dao = db.requestDao()
            val first = row("guest")
            val other = row("other")
            dao.save(first, listOf(event("guest", "owner-history")))
            dao.save(other, listOf(event("other", "other-history")))
            assertEquals(listOf(first), dao.snapshot("guest", "stay").requests)
            assertEquals("owner-history", dao.snapshot("guest", "stay").history.single().id)
            assertEquals("other-history", dao.snapshot("other", "stay").history.single().id)
            dao.clearExcept("other")
            assertTrue(dao.snapshot("guest", "stay").history.isEmpty())
            assertEquals(listOf(other), dao.snapshot("other", "stay").requests)
        } finally {
            db.close()
            instrumentation.targetContext.deleteDatabase(name)
        }
    }

    private fun row(guest: String) =
        CachedSupportRequestEntity(
            guest,
            "request",
            "stay",
            "room",
            "AMENITY",
            "GUEST",
            "Khăn",
            "NEW",
            null,
            "2027-01-15T00:00:00Z",
            "2027-01-15T00:00:00Z",
            null,
            null,
        )

    private fun event(guest: String, id: String) =
        CachedRequestHistoryEntity(guest, "request", id, null, "NEW", guest, "2027-01-15T00:00:00Z", 0)
}
