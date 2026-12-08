package com.marutiinfosoft.halalfoodchecker.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

// ====================================================================== entities

/** One Halal rule (E-number or ingredient). Loaded from assets/halal_rules.json; JSON columns hold lists/maps. */
@Entity(tableName = "halal_rules")
data class HalalRuleEntity(
    @PrimaryKey val id: String,
    val code: String?,
    val canonicalName: String,
    /** ADDITIVE | MEAT | ALCOHOL | DAIRY_ENZYME | SEAFOOD | INSECT | FLAVORING */
    val category: String,
    /** {"en":[...],"ar":[...],"de":[...],"fr":[...],"tr":[...]} */
    val aliasesJson: String,
    /** HALAL | MUSHBOOH | HARAM */
    val defaultStatus: String,
    /** {"HANAFI":"MUSHBOOH","SHAFII":"HALAL",...} */
    val madhabOverridesJson: String,
    val haramModifiersJson: String,
    val safeModifiersJson: String,
    val veganResolvesToHalal: Boolean,
    /** NONE | LOW | MEDIUM | HIGH */
    val toxicityLevel: String,
    /** {"EU":"APPROVED","US":"NOT_PERMITTED",...} */
    val regulatoryStatusJson: String,
    val explanation: String,
    val source: String,
    /** Words that make the ingredient doubtful rather than Haram ("gelatine (beef)"). */
    val doubtModifiersJson: String,
    /** Usual origin, used by the additive list. */
    val origin: String?,
    /** Additive class letter, used by the additive list. */
    val functionalClass: String?,
    /** {"fr":"Gélatine","ru":"Желатин",...}: display names in the app languages. */
    val namesJson: String,
    /** String resource name of the short translated explanation (exp_pork, exp_plant...). */
    val explanationKey: String,
)

/** Open Food Facts product saved for 30 days, keyed by the normalised (EAN-13) barcode. */
@Entity(tableName = "cached_products")
data class CachedProductEntity(
    @PrimaryKey val barcode: String,
    val productName: String?,
    val brands: String?,
    val imageUrl: String?,
    val rawIngredientsText: String?,
    val additivesTagsJson: String,
    val labelsTagsJson: String,
    val analysisTagsJson: String,
    val tracesTagsJson: String,
    val cachedAt: Long,
    val allergensTagsJson: String,
    /** Ingredient taxonomy tags, used when the ingredient text is in a language the rules do not cover. */
    val ingredientsTagsJson: String,
    /** Category tags (wines, beers, hams...), which settle the status even without an ingredient list. */
    val categoriesTagsJson: String,
    /** Pack size ("400 g"). */
    val quantity: String?,
    /** App language the name and ingredient text were requested in. */
    val lang: String,
)

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** BARCODE | OCR | MANUAL */
    val scanType: String,
    val barcode: String?,
    val productName: String,
    /** HALAL_CERTIFIED | HALAL | MUSHBOOH | HARAM | INSUFFICIENT_DATA */
    val verdict: String,
    /** HIGH | MEDIUM | LOW */
    val confidence: String,
    /** HANAFI, SHAFII, MALIKI, HANBALI, JAFARI or GENERAL */
    val madhabUsed: String,
    /** Brand, image, ingredient text and flagged items (see [HistoryDetails]). */
    val resultJson: String,
    val timestamp: Long = System.currentTimeMillis(),
)

/** The user's own status for a rule; applied after every other stage of the engine. */
@Entity(tableName = "user_rule_overrides")
data class UserRuleOverrideEntity(
    @PrimaryKey val ruleId: String,
    /** HALAL | MUSHBOOH | HARAM */
    val customStatus: String,
    val updatedAt: Long = System.currentTimeMillis(),
)

/** Halal certification body, loaded from assets/halal_certifiers.json. */
@Entity(tableName = "halal_certifiers")
data class HalalCertifierEntity(
    @PrimaryKey val id: String,
    val name: String,
    val acronym: String,
    val country: String,
    val region: String,
    val websiteUrl: String?,
    val description: String,
    /** Open Food Facts label tags of this certifier. */
    val offTagsJson: String,
)

/** One day of the Daily tracker. Date is ISO yyyy-MM-dd. */
@Entity(tableName = "tracker_entries")
data class TrackerEntry(
    @PrimaryKey val date: String,
    val fasted: Boolean = false,
    val suhur: Boolean = false,
    val waterMl: Int? = null,
    val sleepMinutes: Int? = null,
    val energy: Int? = null,
    val weightKg: Double? = null,
    /** Kind of fast ([FastingType] name) when [fasted]. */
    val fastingType: String? = null,
    val heightCm: Double? = null,
    /** 1 poor, 2 average, 3 good. */
    val sleepQuality: Int? = null,
    /** 1 (very sad) .. 6 (very happy). */
    val mood: Int? = null,
    val note: String? = null,
) {
    val isEmpty: Boolean
        get() = !fasted && !suhur && waterMl == null && sleepMinutes == null && energy == null && weightKg == null &&
            heightCm == null && sleepQuality == null && mood == null && note.isNullOrBlank()
}

/** Kinds of fast offered by the Daily tracker. */
enum class FastingType { RAMADAN, MONDAY_THURSDAY, AYYAM_AL_BID, ASHURA, ARAFAH, SHAWWAL, QADA, VOLUNTARY }

// ====================================================================== DAOs

@Dao
interface ScanHistoryDao {
    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ScanHistoryEntity>>

    @Query("SELECT * FROM scan_history WHERE id = :id")
    suspend fun get(id: Long): ScanHistoryEntity?

    @Insert
    suspend fun insert(item: ScanHistoryEntity): Long

    @Query("SELECT * FROM scan_history")
    suspend fun getAll(): List<ScanHistoryEntity>

    /** Stores a new verdict for an entry after the user changed their rules, school or criteria. */
    @Query("UPDATE scan_history SET verdict = :verdict, confidence = :confidence, madhabUsed = :madhab, resultJson = :resultJson WHERE id = :id")
    suspend fun updateVerdict(id: Long, verdict: String, confidence: String, madhab: String, resultJson: String)

    @Query("DELETE FROM scan_history WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT COUNT(*) FROM scan_history WHERE barcode = :barcode")
    suspend fun countBarcode(barcode: String): Int

    @Query("DELETE FROM scan_history WHERE barcode = :barcode")
    suspend fun deleteBarcode(barcode: String)

    @Query("DELETE FROM scan_history")
    suspend fun clear()

    /** Keeps only the newest [keep] rows. */
    @Query("DELETE FROM scan_history WHERE id NOT IN (SELECT id FROM scan_history ORDER BY timestamp DESC LIMIT :keep)")
    suspend fun trim(keep: Int)
}

@Dao
interface CachedProductDao {
    @Query("SELECT * FROM cached_products WHERE barcode = :barcode")
    suspend fun get(barcode: String): CachedProductEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(product: CachedProductEntity)

    @Query("DELETE FROM cached_products WHERE cachedAt < :before")
    suspend fun deleteOlderThan(before: Long)
}

@Dao
interface HalalRuleDao {
    @Query("SELECT * FROM halal_rules")
    suspend fun getAll(): List<HalalRuleEntity>

    @Query("SELECT COUNT(*) FROM halal_rules")
    suspend fun count(): Int

    @Query("DELETE FROM halal_rules")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<HalalRuleEntity>)
}

@Dao
interface UserRuleOverrideDao {
    @Query("SELECT * FROM user_rule_overrides")
    fun observeAll(): Flow<List<UserRuleOverrideEntity>>

    @Query("SELECT * FROM user_rule_overrides")
    suspend fun getAll(): List<UserRuleOverrideEntity>

    @Upsert
    suspend fun upsert(item: UserRuleOverrideEntity)

    @Query("DELETE FROM user_rule_overrides WHERE ruleId = :ruleId")
    suspend fun delete(ruleId: String)
}

@Dao
interface HalalCertifierDao {
    @Query("SELECT * FROM halal_certifiers ORDER BY name")
    fun observeAll(): Flow<List<HalalCertifierEntity>>

    @Query("SELECT * FROM halal_certifiers")
    suspend fun getAll(): List<HalalCertifierEntity>

    @Query("SELECT COUNT(*) FROM halal_certifiers")
    suspend fun count(): Int

    @Query("DELETE FROM halal_certifiers")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<HalalCertifierEntity>)
}

@Dao
interface TrackerDao {
    @Query("SELECT * FROM tracker_entries WHERE date BETWEEN :from AND :to ORDER BY date")
    fun observeRange(from: String, to: String): Flow<List<TrackerEntry>>

    @Query("SELECT * FROM tracker_entries WHERE date = :date")
    suspend fun get(date: String): TrackerEntry?

    /** Most recent height recorded on or before [date]: height rarely changes, so a new day starts with it. */
    @Query("SELECT heightCm FROM tracker_entries WHERE heightCm IS NOT NULL AND date <= :date ORDER BY date DESC LIMIT 1")
    suspend fun lastHeight(date: String): Double?

    @Query("SELECT weightKg FROM tracker_entries WHERE weightKg IS NOT NULL AND date < :date ORDER BY date DESC LIMIT 1")
    suspend fun lastWeightBefore(date: String): Double?

    /** Latest recorded values on any date (used when no earlier date has one). */
    @Query("SELECT weightKg FROM tracker_entries WHERE weightKg IS NOT NULL ORDER BY date DESC LIMIT 1")
    suspend fun latestWeight(): Double?

    @Query("SELECT heightCm FROM tracker_entries WHERE heightCm IS NOT NULL ORDER BY date DESC LIMIT 1")
    suspend fun latestHeight(): Double?

    @Upsert
    suspend fun upsert(entry: TrackerEntry)

    @Query("DELETE FROM tracker_entries WHERE date = :date")
    suspend fun delete(date: String)
}

// ====================================================================== database

@Database(
    entities = [
        ScanHistoryEntity::class,
        CachedProductEntity::class,
        TrackerEntry::class,
        HalalRuleEntity::class,
        UserRuleOverrideEntity::class,
        HalalCertifierEntity::class,
    ],
    version = 6,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun history(): ScanHistoryDao
    abstract fun products(): CachedProductDao
    abstract fun tracker(): TrackerDao
    abstract fun rules(): HalalRuleDao
    abstract fun overrides(): UserRuleOverrideDao
    abstract fun certifiers(): HalalCertifierDao

    companion object {
        fun create(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "halal_food_checker.db")
                .addMigrations(MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
    }
}

/** 1.1 -> 1.1.x: product cache gains ingredient and category tags. History and tracker data are kept. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE cached_products ADD COLUMN ingredientTags TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE cached_products ADD COLUMN categoryTags TEXT NOT NULL DEFAULT ''")
    }
}

/**
 * 3 -> 4: Halal rule, override and certifier tables; new product cache format (the cache is rebuilt);
 * history rows are converted to the new format so the user keeps them.
 */
val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // The rule and product tables are recreated in their latest form by MIGRATION_4_5.
        db.execSQL(SQL_CREATE_OVERRIDES)
        db.execSQL(SQL_CREATE_CERTIFIERS)
        db.execSQL("DROP TABLE IF EXISTS `cached_products`")

        db.execSQL(SQL_CREATE_HISTORY.replace("`scan_history`", "`scan_history_new`"))
        db.query("SELECT id, barcode, productName, brand, imageUrl, status, flagged, ingredientsText, scanType, timestamp FROM scan_history").use { c ->
            while (c.moveToNext()) {
                val status = c.getString(5) ?: "UNKNOWN"
                val details = HistoryDetails(
                    brand = c.getString(3) ?: "",
                    imageUrl = c.getString(4) ?: "",
                    ingredientsText = c.getString(7) ?: "",
                    flaggedSummary = c.getString(6) ?: "",
                )
                val values = ContentValues().apply {
                    put("id", c.getLong(0))
                    put("scanType", if (c.getString(8) == "BARCODE") "BARCODE" else "OCR")
                    if (c.isNull(1)) putNull("barcode") else put("barcode", c.getString(1))
                    put("productName", c.getString(2) ?: "")
                    put("verdict", if (status == "UNKNOWN") "INSUFFICIENT_DATA" else status)
                    put("confidence", "MEDIUM")
                    put("madhabUsed", "GENERAL")
                    put("resultJson", details.toJson())
                    put("timestamp", c.getLong(9))
                }
                db.insert("scan_history_new", SQLiteDatabase.CONFLICT_REPLACE, values)
            }
        }
        db.execSQL("DROP TABLE `scan_history`")
        db.execSQL("ALTER TABLE `scan_history_new` RENAME TO `scan_history`")
    }
}

/**
 * 4 -> 5 (version 1.3, more languages): rules gain translated names and explanation keys and are
 * reloaded from the assets; the product cache remembers the language of its text (cache is rebuilt).
 * History, user rules, certifiers and tracker data are kept.
 */
val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("DROP TABLE IF EXISTS `halal_rules`")
        db.execSQL(SQL_CREATE_RULES)
        db.execSQL("DROP TABLE IF EXISTS `cached_products`")
        db.execSQL(SQL_CREATE_PRODUCTS)
    }
}

/**
 * 5 -> 6: the Daily tracker records the kind of fast, height, sleep quality, mood and a note.
 * New nullable columns only, so every existing entry is kept as it is.
 */
val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `tracker_entries` ADD COLUMN `fastingType` TEXT")
        db.execSQL("ALTER TABLE `tracker_entries` ADD COLUMN `heightCm` REAL")
        db.execSQL("ALTER TABLE `tracker_entries` ADD COLUMN `sleepQuality` INTEGER")
        db.execSQL("ALTER TABLE `tracker_entries` ADD COLUMN `mood` INTEGER")
        db.execSQL("ALTER TABLE `tracker_entries` ADD COLUMN `note` TEXT")
    }
}

// Same statements Room generates for the entities above (see app/schemas/.../5.json).
private const val SQL_CREATE_RULES = "CREATE TABLE IF NOT EXISTS `halal_rules` (`id` TEXT NOT NULL, `code` TEXT, `canonicalName` TEXT NOT NULL, `category` TEXT NOT NULL, `aliasesJson` TEXT NOT NULL, `defaultStatus` TEXT NOT NULL, `madhabOverridesJson` TEXT NOT NULL, `haramModifiersJson` TEXT NOT NULL, `safeModifiersJson` TEXT NOT NULL, `veganResolvesToHalal` INTEGER NOT NULL, `toxicityLevel` TEXT NOT NULL, `regulatoryStatusJson` TEXT NOT NULL, `explanation` TEXT NOT NULL, `source` TEXT NOT NULL, `doubtModifiersJson` TEXT NOT NULL, `origin` TEXT, `functionalClass` TEXT, `namesJson` TEXT NOT NULL, `explanationKey` TEXT NOT NULL, PRIMARY KEY(`id`))"
private const val SQL_CREATE_OVERRIDES = "CREATE TABLE IF NOT EXISTS `user_rule_overrides` (`ruleId` TEXT NOT NULL, `customStatus` TEXT NOT NULL, `updatedAt` INTEGER NOT NULL, PRIMARY KEY(`ruleId`))"
private const val SQL_CREATE_CERTIFIERS = "CREATE TABLE IF NOT EXISTS `halal_certifiers` (`id` TEXT NOT NULL, `name` TEXT NOT NULL, `acronym` TEXT NOT NULL, `country` TEXT NOT NULL, `region` TEXT NOT NULL, `websiteUrl` TEXT, `description` TEXT NOT NULL, `offTagsJson` TEXT NOT NULL, PRIMARY KEY(`id`))"
private const val SQL_CREATE_PRODUCTS = "CREATE TABLE IF NOT EXISTS `cached_products` (`barcode` TEXT NOT NULL, `productName` TEXT, `brands` TEXT, `imageUrl` TEXT, `rawIngredientsText` TEXT, `additivesTagsJson` TEXT NOT NULL, `labelsTagsJson` TEXT NOT NULL, `analysisTagsJson` TEXT NOT NULL, `tracesTagsJson` TEXT NOT NULL, `cachedAt` INTEGER NOT NULL, `allergensTagsJson` TEXT NOT NULL, `ingredientsTagsJson` TEXT NOT NULL, `categoriesTagsJson` TEXT NOT NULL, `quantity` TEXT, `lang` TEXT NOT NULL, PRIMARY KEY(`barcode`))"
private const val SQL_CREATE_HISTORY = "CREATE TABLE IF NOT EXISTS `scan_history` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `scanType` TEXT NOT NULL, `barcode` TEXT, `productName` TEXT NOT NULL, `verdict` TEXT NOT NULL, `confidence` TEXT NOT NULL, `madhabUsed` TEXT NOT NULL, `resultJson` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)"

// ====================================================================== history details

/** Extra data of a history entry, stored as JSON in [ScanHistoryEntity.resultJson]. */
data class HistoryDetails(
    val brand: String = "",
    val imageUrl: String = "",
    val ingredientsText: String = "",
    /** "E120 Carmine, Gelatine" – short list of the problematic items. */
    val flaggedSummary: String = "",
    val sourceType: String = "",
    val traceWarnings: List<String> = emptyList(),
) {
    fun toJson(): String = JSONObject().apply {
        put("brand", brand)
        put("imageUrl", imageUrl)
        put("ingredientsText", ingredientsText)
        put("flagged", flaggedSummary)
        put("sourceType", sourceType)
        put("traceWarnings", org.json.JSONArray(traceWarnings))
    }.toString()

    companion object {
        fun parse(json: String): HistoryDetails = runCatching {
            val o = JSONObject(json)
            val traces = o.optJSONArray("traceWarnings")
            HistoryDetails(
                brand = o.optString("brand"),
                imageUrl = o.optString("imageUrl"),
                ingredientsText = o.optString("ingredientsText"),
                flaggedSummary = o.optString("flagged"),
                sourceType = o.optString("sourceType"),
                traceWarnings = if (traces == null) emptyList() else (0 until traces.length()).map { traces.optString(it) },
            )
        }.getOrDefault(HistoryDetails())
    }
}

/** History verdict as the status shown by badges and filters. */
val ScanHistoryEntity.status: HalalStatus
    get() = when (verdict) {
        "HALAL", "HALAL_CERTIFIED" -> HalalStatus.HALAL
        "MUSHBOOH" -> HalalStatus.MUSHBOOH
        "HARAM" -> HalalStatus.HARAM
        else -> HalalStatus.UNKNOWN
    }
