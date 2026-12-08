package com.marutiinfosoft.halalfoodchecker.data

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.marutiinfosoft.halalfoodchecker.data.engine.CertifierInfo
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalDecisionEngine
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalRule
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalRulesParser
import com.marutiinfosoft.halalfoodchecker.data.engine.Madhab
import com.marutiinfosoft.halalfoodchecker.data.engine.RuleCategory
import com.marutiinfosoft.halalfoodchecker.data.engine.RuleStatus
import com.marutiinfosoft.halalfoodchecker.data.engine.ToxicityLevel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Keeps the halal_rules and halal_certifiers tables in step with the bundled asset files and builds
 * the decision engine from them. A new asset version replaces the rule tables only; history and the
 * user's own rules are never touched.
 */
class HalalRulesStore(
    private val context: Context,
    private val db: AppDatabase,
    private val prefs: Prefs,
) {
    private val engineReady = CompletableDeferred<HalalDecisionEngine>()

    fun start(scope: CoroutineScope) {
        scope.launch(Dispatchers.IO) {
            val engine = try {
                loadFromDatabase()
            } catch (e: Exception) {
                // Never leave the app without an engine: fall back to the bundled files directly.
                Log.e(TAG, "Rule database unavailable, using bundled rules", e)
                val rules = HalalRulesParser.parseRules(readAsset(RULES_ASSET)).rules
                val certifiers = HalalRulesParser.parseCertifiers(readAsset(CERTIFIERS_ASSET)).certifiers
                AdditivesData.install(rules)
                HalalDecisionEngine(rules, certifiers.flatMap { it.offTags }.toSet())
            }
            engineReady.complete(engine)
        }
    }

    suspend fun engine(): HalalDecisionEngine = engineReady.await()

    private suspend fun loadFromDatabase(): HalalDecisionEngine {
        val rulesVersion = assetVersion(RULES_ASSET)
        if (rulesVersion != prefs.rulesVersion || db.rules().count() == 0) {
            val file = HalalRulesParser.parseRules(readAsset(RULES_ASSET))
            db.withTransaction {
                db.rules().deleteAll()
                db.rules().insertAll(file.rules.map { it.toEntity() })
            }
            prefs.rulesVersion = file.version
        }
        val certVersion = assetVersion(CERTIFIERS_ASSET)
        if (certVersion != prefs.certifiersVersion || db.certifiers().count() == 0) {
            val file = HalalRulesParser.parseCertifiers(readAsset(CERTIFIERS_ASSET))
            db.withTransaction {
                db.certifiers().deleteAll()
                db.certifiers().insertAll(file.certifiers.map { it.toEntity() })
            }
            prefs.certifiersVersion = file.version
        }
        migrateLegacyOverrides()

        val rules = db.rules().getAll().map { it.toRule() }
        val certifierTags = db.certifiers().getAll().flatMap { HalalRulesParser.listFromJson(it.offTagsJson) }.toSet()
        AdditivesData.install(rules)
        return HalalDecisionEngine(rules, certifierTags)
    }

    /** Version 1.1 kept additive statuses in the preferences; move them into user_rule_overrides once. */
    private suspend fun migrateLegacyOverrides() {
        val legacy = prefs.takeLegacyCustomStatuses()
        legacy.forEach { (code, status) ->
            val ruleStatus = status.toRuleStatus() ?: return@forEach
            db.overrides().upsert(UserRuleOverrideEntity(code.lowercase(), ruleStatus.name))
        }
    }

    private fun readAsset(name: String): String = context.assets.open(name).bufferedReader().use { it.readText() }

    /** Reads only the start of the file: the generator writes {"version":N,...} first. */
    private fun assetVersion(name: String): Int {
        val head = context.assets.open(name).use { input ->
            val buf = ByteArray(64)
            val n = input.read(buf)
            if (n <= 0) "" else String(buf, 0, n, Charsets.UTF_8)
        }
        return Regex(""""version"\s*:\s*(\d+)""").find(head)?.groupValues?.get(1)?.toIntOrNull() ?: 0
    }

    companion object {
        private const val TAG = "HalalRulesStore"
        const val RULES_ASSET = "halal_rules.json"
        const val CERTIFIERS_ASSET = "halal_certifiers.json"
    }
}

// ---------------------------------------------------------------- entity <-> model

fun HalalRule.toEntity() = HalalRuleEntity(
    id = id,
    code = code,
    canonicalName = canonicalName,
    category = category.name,
    aliasesJson = HalalRulesParser.listMapToJson(aliases),
    defaultStatus = defaultStatus.name,
    madhabOverridesJson = HalalRulesParser.mapToJson(madhabOverrides.entries.associate { it.key.name to it.value.name }),
    haramModifiersJson = HalalRulesParser.listToJson(haramModifiers),
    safeModifiersJson = HalalRulesParser.listToJson(safeModifiers),
    veganResolvesToHalal = veganResolvesToHalal,
    toxicityLevel = toxicityLevel.name,
    regulatoryStatusJson = HalalRulesParser.mapToJson(regulatoryStatus),
    explanation = explanation,
    source = source,
    doubtModifiersJson = HalalRulesParser.listToJson(doubtModifiers),
    origin = origin,
    functionalClass = functionalClass,
    namesJson = HalalRulesParser.mapToJson(names),
    explanationKey = explanationKey,
)

fun HalalRuleEntity.toRule() = HalalRule(
    id = id,
    code = code,
    canonicalName = canonicalName,
    category = RuleCategory.parse(category),
    aliases = HalalRulesParser.listMapFromJson(aliasesJson),
    defaultStatus = RuleStatus.parse(defaultStatus) ?: RuleStatus.MUSHBOOH,
    madhabOverrides = HalalRulesParser.mapFromJson(madhabOverridesJson)
        .mapNotNull { (k, v) -> Madhab.parse(k)?.let { m -> RuleStatus.parse(v)?.let { m to it } } }.toMap(),
    haramModifiers = HalalRulesParser.listFromJson(haramModifiersJson),
    doubtModifiers = HalalRulesParser.listFromJson(doubtModifiersJson),
    safeModifiers = HalalRulesParser.listFromJson(safeModifiersJson),
    veganResolvesToHalal = veganResolvesToHalal,
    toxicityLevel = ToxicityLevel.parse(toxicityLevel),
    regulatoryStatus = HalalRulesParser.mapFromJson(regulatoryStatusJson),
    explanation = explanation,
    source = source,
    origin = origin,
    functionalClass = functionalClass,
    names = HalalRulesParser.mapFromJson(namesJson),
    explanationKey = explanationKey,
)

fun CertifierInfo.toEntity() = HalalCertifierEntity(
    id = id,
    name = name,
    acronym = acronym,
    country = country,
    region = region,
    websiteUrl = websiteUrl,
    description = description,
    offTagsJson = HalalRulesParser.listToJson(offTags),
)
