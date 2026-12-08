package com.marutiinfosoft.halalfoodchecker.data

import com.marutiinfosoft.halalfoodchecker.data.engine.AnalysisItem
import com.marutiinfosoft.halalfoodchecker.data.engine.ConfidenceLevel
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalAnalysisResult
import com.marutiinfosoft.halalfoodchecker.data.engine.Madhab
import com.marutiinfosoft.halalfoodchecker.data.engine.OverallVerdict
import com.marutiinfosoft.halalfoodchecker.data.engine.ReasonCode
import com.marutiinfosoft.halalfoodchecker.data.engine.Resolution
import com.marutiinfosoft.halalfoodchecker.data.engine.RuleStatus
import com.marutiinfosoft.halalfoodchecker.data.engine.SourceType

/** One ingredient or additive shown in a result screen. */
data class Finding(
    val code: String?,
    val name: String,
    val status: HalalStatus,
    val reason: String,
    /** True when the status comes from the user's own rule. */
    val userDefined: Boolean = false,
    val ruleId: String = "",
    /** True when the status was changed by context (source stated, vegan product, school, user rule). */
    val resolved: Boolean = false,
    /** True when found in Open Food Facts tags rather than in the ingredient text. */
    val fromTags: Boolean = false,
    val reasonCode: ReasonCode = ReasonCode.EXPLANATION,
    val reasonArg: String = "",
    /** Key of the translated short explanation (see ui/components/Localization.kt). */
    val explanationKey: String = "",
    /** Full English explanation, shown when the app is in English. */
    val explanation: String = "",
    val names: Map<String, String> = emptyMap(),
) {
    fun displayName(language: String): String = names[language]?.takeIf { it.isNotBlank() } ?: name
}

/** What the result screens display: the engine result mapped to the app's status vocabulary. */
data class Analysis(
    val status: HalalStatus,
    val verdict: OverallVerdict,
    val confidence: ConfidenceLevel,
    val findings: List<Finding>,
    val certifiedHalal: Boolean,
    val vegan: Boolean,
    val hasData: Boolean,
    val traceWarnings: List<String> = emptyList(),
    val madhab: Madhab? = null,
    val sourceType: SourceType = SourceType.OCR,
    val attribution: String? = null,
) {
    val flagged: List<Finding> get() = findings.filter { it.status == HalalStatus.HARAM || it.status == HalalStatus.MUSHBOOH }

    companion object {
        fun from(result: HalalAnalysisResult): Analysis = Analysis(
            status = when (result.verdict) {
                OverallVerdict.HALAL_CERTIFIED, OverallVerdict.HALAL -> HalalStatus.HALAL
                OverallVerdict.MUSHBOOH -> HalalStatus.MUSHBOOH
                OverallVerdict.HARAM -> HalalStatus.HARAM
                OverallVerdict.INSUFFICIENT_DATA -> HalalStatus.UNKNOWN
            },
            verdict = result.verdict,
            confidence = result.confidence,
            // Problems first, then resolved items and recognised additive codes; plain Halal foods are left out.
            findings = result.allItems.filter { it.isNotable }.map { it.toFinding() },
            certifiedHalal = result.isCertifiedHalal,
            vegan = result.isVegan,
            hasData = result.hasIngredientData,
            traceWarnings = result.traceWarnings,
            madhab = result.appliedMadhab,
            sourceType = result.sourceType,
            attribution = result.attributionText,
        )

        private fun AnalysisItem.toFinding() = Finding(
            code = code,
            name = name,
            status = status.toHalalStatus(),
            reason = reason,
            userDefined = resolution == Resolution.USER_OVERRIDE,
            ruleId = ruleId,
            resolved = resolution != Resolution.DEFAULT && resolution != Resolution.PRODUCT_CATEGORY,
            fromTags = !foundInText,
            reasonCode = reasonCode,
            reasonArg = reasonArg,
            explanationKey = explanationKey,
            explanation = explanation,
            names = names,
        )
    }
}

/** Short text saved in the history ("E120 Carmine, Gelatine"). */
fun HalalAnalysisResult.flaggedSummary(): String =
    flaggedItems.filter { it.status != RuleStatus.HALAL }.joinToString(", ") { f -> f.code?.let { "$it ${f.name}" } ?: f.name }
