package com.marutiinfosoft.halalfoodchecker

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.marutiinfosoft.halalfoodchecker.data.AppDatabase
import com.marutiinfosoft.halalfoodchecker.data.MIGRATION_2_3
import com.marutiinfosoft.halalfoodchecker.data.MIGRATION_3_4
import com.marutiinfosoft.halalfoodchecker.data.MIGRATION_4_5
import com.marutiinfosoft.halalfoodchecker.data.MIGRATION_5_6
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Upgrades the database of version 1.2 (schema 4, what testers have installed) to the current one with
 * the app's own migrations, the way a phone does after an update. Room checks the migrated tables against
 * the current entities when it opens the file, so a wrong migration fails here. History, tracker days and
 * the user's own additive statuses must survive.
 */
@RunWith(AndroidJUnit4::class)
class MigrationTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val dbName = "migration-test.db"

    @After
    fun cleanUp() {
        context.deleteDatabase(dbName)
    }

    @Test
    fun from4ToCurrentKeepsUserData() {
        context.deleteDatabase(dbName)
        val file = context.getDatabasePath(dbName).apply { parentFile?.mkdirs() }
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            V4_TABLES.forEach(db::execSQL)
            db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
            db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '$V4_IDENTITY')")
            db.execSQL(
                "INSERT INTO scan_history (scanType, barcode, productName, verdict, confidence, madhabUsed, resultJson, timestamp) " +
                    "VALUES ('BARCODE', '4001686301265', 'Gummibärchen', 'HARAM', 'HIGH', 'GENERAL', '{}', 1733300000000)",
            )
            db.execSQL("INSERT INTO tracker_entries (date, fasted, suhur, waterMl, sleepMinutes, energy, weightKg) VALUES ('2026-12-01', 1, 1, 1750, 420, 4, 58.0)")
            db.execSQL("INSERT INTO user_rule_overrides (ruleId, customStatus, updatedAt) VALUES ('e471', 'HARAM', 1733300000000)")
            db.version = 4
        }

        // Same builder as the app, but without the destructive fallback: a failed migration must fail the test.
        val room = Room.databaseBuilder(context, AppDatabase::class.java, dbName)
            .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
            .build()
        try {
            runBlocking {
                val history = room.history().observeAll().first()
                assertEquals(1, history.size)
                assertEquals("Gummibärchen", history[0].productName)
                val day = room.tracker().get("2026-12-01")!!
                assertTrue(day.fasted)
                assertEquals(1750, day.waterMl)
                assertEquals(58.0, day.weightKg!!, 0.001)
                // Columns added by schema 6 start empty.
                assertNull(day.heightCm)
                assertNull(day.mood)
                assertNull(day.note)
                assertEquals(58.0, room.tracker().latestWeight()!!, 0.001)
                // Rules and products are rebuilt (empty until the app reloads them from its assets).
                assertEquals(0, room.rules().count())
            }
            assertEquals(6, room.openHelper.readableDatabase.version)
        } finally {
            room.close()
        }
    }

    private companion object {
        /** Identity hash and tables of app/schemas/.../4.json. */
        const val V4_IDENTITY = "75df064046fe72eb96ec6036736b8400"
        val V4_TABLES = listOf(
            "CREATE TABLE IF NOT EXISTS `scan_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `scanType` TEXT NOT NULL, `barcode` TEXT, `productName` TEXT NOT NULL, `verdict` TEXT NOT NULL, `confidence` TEXT NOT NULL, `madhabUsed` TEXT NOT NULL, `resultJson` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)",
            "CREATE TABLE IF NOT EXISTS `cached_products` (`barcode` TEXT NOT NULL, `productName` TEXT, `brands` TEXT, `imageUrl` TEXT, `rawIngredientsText` TEXT, `additivesTagsJson` TEXT NOT NULL, `labelsTagsJson` TEXT NOT NULL, `analysisTagsJson` TEXT NOT NULL, `tracesTagsJson` TEXT NOT NULL, `cachedAt` INTEGER NOT NULL, `allergensTagsJson` TEXT NOT NULL, `ingredientsTagsJson` TEXT NOT NULL, `categoriesTagsJson` TEXT NOT NULL, `quantity` TEXT, PRIMARY KEY(`barcode`))",
            "CREATE TABLE IF NOT EXISTS `tracker_entries` (`date` TEXT NOT NULL, `fasted` INTEGER NOT NULL, `suhur` INTEGER NOT NULL, `waterMl` INTEGER, `sleepMinutes` INTEGER, `energy` INTEGER, `weightKg` REAL, PRIMARY KEY(`date`))",
            "CREATE TABLE IF NOT EXISTS `halal_rules` (`id` TEXT NOT NULL, `code` TEXT, `canonicalName` TEXT NOT NULL, `category` TEXT NOT NULL, `aliasesJson` TEXT NOT NULL, `defaultStatus` TEXT NOT NULL, `madhabOverridesJson` TEXT NOT NULL, `haramModifiersJson` TEXT NOT NULL, `safeModifiersJson` TEXT NOT NULL, `veganResolvesToHalal` INTEGER NOT NULL, `toxicityLevel` TEXT NOT NULL, `regulatoryStatusJson` TEXT NOT NULL, `explanation` TEXT NOT NULL, `source` TEXT NOT NULL, `doubtModifiersJson` TEXT NOT NULL, `origin` TEXT, `functionalClass` TEXT, PRIMARY KEY(`id`))",
            "CREATE TABLE IF NOT EXISTS `user_rule_overrides` (`ruleId` TEXT NOT NULL, `customStatus` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`ruleId`))",
            "CREATE TABLE IF NOT EXISTS `halal_certifiers` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `acronym` TEXT NOT NULL, `country` TEXT NOT NULL, `region` TEXT NOT NULL, `websiteUrl` TEXT, `description` TEXT NOT NULL, `offTagsJson` TEXT NOT NULL, PRIMARY KEY(`id`))",
        )
    }
}
