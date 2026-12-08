package com.marutiinfosoft.halalfoodchecker.data

import android.content.Context
import com.marutiinfosoft.halalfoodchecker.core.LocaleHelper
import com.marutiinfosoft.halalfoodchecker.core.appVersion
import com.marutiinfosoft.halalfoodchecker.data.api.OpenFoodFactsClient
import com.marutiinfosoft.halalfoodchecker.data.engine.EngineConfig
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalAnalysisResult
import com.marutiinfosoft.halalfoodchecker.data.engine.ProductData
import com.marutiinfosoft.halalfoodchecker.data.engine.RuleStatus
import com.marutiinfosoft.halalfoodchecker.data.engine.SourceType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/** Single entry point of the data layer for the screens. */
class Repository(context: Context, val prefs: Prefs) {
    private val appContext = context.applicationContext
    private val db = AppDatabase.create(appContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val rulesStore = HalalRulesStore(appContext, db, prefs)
    val analysisUseCase = HalalAnalysisUseCase(rulesStore)
    private val products = ProductRepository(
        dao = db.products(),
        api = OpenFoodFactsClient(userAgent(appContext)),
        analysis = analysisUseCase,
        language = { LocaleHelper.current(prefs.language) },
    )

    init {
        rulesStore.start(scope)
        scope.launch { runCatching { products.prune() } }
    }

    // ---------------------------------------------------------------- user rules and configuration

    /** The user's own rules, keyed by rule id. */
    val overrides: StateFlow<Map<String, RuleStatus>> = db.overrides().observeAll()
        .map { list -> list.mapNotNull { o -> RuleStatus.parse(o.customStatus)?.let { o.ruleId to it } }.toMap() }
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    /** The user's own additive statuses keyed by E-code ("E471"), for the additive screens. */
    val customStatuses: StateFlow<Map<String, HalalStatus>> = overrides
        .map { map -> map.filterKeys { CODE_ID.matches(it) }.entries.associate { (id, s) -> "E" + id.drop(1) to s.toHalalStatus() } }
        .stateIn(scope, SharingStarted.Eagerly, emptyMap())

    /** Everything that changes a verdict: school, criteria answers and user rules. */
    val analysisConfig: StateFlow<EngineConfig> = combine(prefs.madhab, prefs.criteria, overrides) { madhab, criteria, own ->
        HalalAnalysisUseCase.config(madhab, criteria, own)
    }.stateIn(scope, SharingStarted.Eagerly, HalalAnalysisUseCase.config(prefs.madhab.value, prefs.criteria.value, emptyMap()))

    fun setCustomStatus(code: String, status: HalalStatus?) {
        val ruleId = code.lowercase()
        scope.launch {
            val ruleStatus = status?.toRuleStatus()
            if (ruleStatus == null) db.overrides().delete(ruleId)
            else db.overrides().upsert(UserRuleOverrideEntity(ruleId, ruleStatus.name))
        }
    }

    val certifiers: Flow<List<HalalCertifierEntity>> = db.certifiers().observeAll()

    // ---------------------------------------------------------------- products and analysis

    /** Barcode lookup (cache, then Open Food Facts, then OCR fallback). Call only for a scanned/submitted code. */
    suspend fun lookup(barcode: String): LookupOutcome = products.lookup(barcode, analysisConfig.value)

    suspend fun analyze(data: ProductData, source: SourceType, config: EngineConfig = analysisConfig.value): Analysis =
        Analysis.from(analysisUseCase.analyze(data, source, config))

    suspend fun analyzeText(text: String, config: EngineConfig = analysisConfig.value): Analysis =
        Analysis.from(analysisUseCase.analyzeText(text, config))

    // ---------------------------------------------------------------- history

    val history: Flow<List<ScanHistoryEntity>> = db.history().observeAll()

    init {
        // History badges follow the user's current school, criteria and own rules, like the result screen.
        scope.launch {
            analysisConfig.collectLatest { config ->
                delay(HISTORY_REFRESH_DELAY_MS)
                runCatching { refreshHistoryVerdicts(config) }
            }
        }
    }

    /** Re-analyses saved scans from the cached product data or the saved ingredient text. */
    private suspend fun refreshHistoryVerdicts(config: EngineConfig) = withContext(Dispatchers.IO) {
        for (item in db.history().getAll()) {
            val details = HistoryDetails.parse(item.resultJson)
            val result = when {
                item.barcode != null -> products.cachedData(item.barcode)?.let { analysisUseCase.analyze(it, SourceType.BARCODE_CACHE, config) }
                details.ingredientsText.isNotBlank() -> analysisUseCase.analyzeText(details.ingredientsText, config)
                else -> null
            } ?: continue
            val madhab = result.appliedMadhab?.name ?: "GENERAL"
            val flagged = result.flaggedSummary()
            if (result.verdict.name == item.verdict && result.confidence.name == item.confidence &&
                madhab == item.madhabUsed && flagged == details.flaggedSummary
            ) continue
            db.history().updateVerdict(
                item.id, result.verdict.name, result.confidence.name, madhab,
                details.copy(flaggedSummary = flagged, traceWarnings = result.traceWarnings).toJson(),
            )
        }
    }

    suspend fun historyItem(id: Long) = db.history().get(id)

    /** Saves a scan in the history (honouring the "number of items to save" setting) and updates the counters. */
    suspend fun recordScan(
        type: ScanType,
        barcode: String?,
        name: String,
        brand: String,
        imageUrl: String,
        ingredientsText: String,
        result: HalalAnalysisResult,
    ) = withContext(Dispatchers.IO) {
        val analysis = Analysis.from(result)
        // Re-scanning a product moves it to the top of the history instead of duplicating it,
        // and it is only counted once in the home statistics.
        val seenBefore = barcode != null && db.history().countBarcode(barcode) > 0
        if (!seenBefore) prefs.countScan(analysis.status)
        if (barcode != null) db.history().deleteBarcode(barcode)
        val limit = prefs.historyLimit.value
        if (limit <= 0) return@withContext
        val details = HistoryDetails(
            brand = brand,
            imageUrl = imageUrl,
            ingredientsText = ingredientsText.take(4000),
            flaggedSummary = result.flaggedSummary(),
            sourceType = result.sourceType.name,
            traceWarnings = result.traceWarnings,
        )
        db.history().insert(
            ScanHistoryEntity(
                scanType = type.name,
                barcode = barcode,
                productName = name,
                verdict = result.verdict.name,
                confidence = result.confidence.name,
                madhabUsed = result.appliedMadhab?.name ?: "GENERAL",
                resultJson = details.toJson(),
            )
        )
        db.history().trim(limit)
    }

    suspend fun deleteHistory(id: Long) = withContext(Dispatchers.IO) { db.history().delete(id) }
    suspend fun clearHistory() = withContext(Dispatchers.IO) { db.history().clear() }
    suspend fun trimHistory(limit: Int) = withContext(Dispatchers.IO) {
        if (limit <= 0) db.history().clear() else db.history().trim(limit)
    }

    // ---------------------------------------------------------------- tracker

    fun trackerRange(from: LocalDate, to: LocalDate): Flow<List<TrackerEntry>> =
        db.tracker().observeRange(from.toString(), to.toString())

    suspend fun saveTracker(entry: TrackerEntry) = withContext(Dispatchers.IO) {
        if (entry.isEmpty) db.tracker().delete(entry.date) else db.tracker().upsert(entry)
    }

    suspend fun deleteTrackerDay(date: LocalDate) = withContext(Dispatchers.IO) { db.tracker().delete(date.toString()) }

    /** The saved day, or an empty one; plus the last known height and weight to start a new day with. */
    suspend fun trackerDay(date: LocalDate): TrackerDay = withContext(Dispatchers.IO) {
        val iso = date.toString()
        TrackerDay(
            entry = db.tracker().get(iso) ?: TrackerEntry(iso),
            lastHeightCm = db.tracker().lastHeight(iso) ?: db.tracker().latestHeight(),
            lastWeightKg = db.tracker().lastWeightBefore(iso) ?: db.tracker().latestWeight(),
        )
    }

    data class TrackerDay(val entry: TrackerEntry, val lastHeightCm: Double?, val lastWeightKg: Double?)

    private companion object {
        val CODE_ID = Regex("""e\d{3,4}[a-z]?""")
        const val HISTORY_REFRESH_DELAY_MS = 400L

        /** "HalalTagFood/1.3 (https://play.google.com/store/apps/details?id=...)" as Open Food Facts requests. */
        fun userAgent(context: Context): String =
            "HalalTagFood/${appVersion(context).ifBlank { "1" }} (https://play.google.com/store/apps/details?id=${context.packageName})"
    }
}
