package com.marutiinfosoft.halalfoodchecker.data.engine

/** Status of a single ingredient or additive. */
enum class RuleStatus {
    HALAL, MUSHBOOH, HARAM;

    val rank: Int get() = ordinal

    companion object {
        fun parse(value: String?): RuleStatus? = entries.firstOrNull { it.name.equals(value?.trim(), ignoreCase = true) }
        fun strictest(a: RuleStatus, b: RuleStatus): RuleStatus = if (a.rank >= b.rank) a else b
    }
}

enum class RuleCategory { ADDITIVE, MEAT, ALCOHOL, DAIRY_ENZYME, SEAFOOD, INSECT, FLAVORING;
    companion object { fun parse(v: String?) = entries.firstOrNull { it.name == v } ?: ADDITIVE }
}

/** Schools of Islamic jurisprudence whose rulings differ for some ingredients. */
enum class Madhab { HANAFI, SHAFII, MALIKI, HANBALI, JAFARI;
    companion object { fun parse(v: String?) = entries.firstOrNull { it.name.equals(v, ignoreCase = true) } }
}

enum class ToxicityLevel { NONE, LOW, MEDIUM, HIGH;
    companion object { fun parse(v: String?) = entries.firstOrNull { it.name == v } ?: NONE }
}

enum class OverallVerdict { HALAL_CERTIFIED, HALAL, MUSHBOOH, HARAM, INSUFFICIENT_DATA }

enum class ConfidenceLevel { HIGH, MEDIUM, LOW }

enum class SourceType { BARCODE_CACHE, BARCODE_API, OCR }

/**
 * Text shown for an item, as a code the app turns into a sentence in the user's language.
 * [AnalysisItem.reasonArg] holds the variable part (the stated source, the school, the category).
 */
enum class ReasonCode { EXPLANATION, HARAM_SOURCE, DOUBT_SOURCE, SAFE_SOURCE, VEGAN, VEGETARIAN, MADHAB, USER_RULE, CATEGORY }

/** Why an item ended up with its status. */
enum class Resolution { DEFAULT, HARAM_MODIFIER, DOUBT_MODIFIER, SAFE_MODIFIER, VEGAN, MADHAB, USER_OVERRIDE, PRODUCT_CATEGORY }

/** One entry of assets/halal_rules.json (and of the halal_rules table). */
data class HalalRule(
    val id: String,
    val code: String?,
    val canonicalName: String,
    val category: RuleCategory,
    /** Language code to alternative names; all languages are matched. */
    val aliases: Map<String, List<String>>,
    val defaultStatus: RuleStatus,
    val madhabOverrides: Map<Madhab, RuleStatus> = emptyMap(),
    /** Words near the ingredient that make it Haram ("gelatine (pork)"). */
    val haramModifiers: List<String> = emptyList(),
    /** Words near the ingredient that make it doubtful rather than Haram ("gelatine (beef)"). */
    val doubtModifiers: List<String> = emptyList(),
    /** Words near the ingredient that prove a permissible source ("E471 (vegetable)"). */
    val safeModifiers: List<String> = emptyList(),
    val veganResolvesToHalal: Boolean = false,
    val toxicityLevel: ToxicityLevel = ToxicityLevel.NONE,
    /** Region (EU, US, AU, GCC) to status such as APPROVED or NOT_AUTHORISED. */
    val regulatoryStatus: Map<String, String> = emptyMap(),
    val explanation: String = "",
    val source: String = "",
    /** Usual origin (PORK, ANIMAL, INSECTS, ALCOHOL, VEGETABLE, PETROLEUM, SYNTHETIC, MINERAL), for the additive list. */
    val origin: String? = null,
    /** Additive class letter used by the additive list (C colour, P preservative...). */
    val functionalClass: String? = null,
    /** Display name per language code ("fr" -> "Gélatine"); English is [canonicalName]. */
    val names: Map<String, String> = emptyMap(),
    /** Key of the short, translated explanation shown in languages other than English. */
    val explanationKey: String = "",
) {
    fun displayName(language: String): String = names[language]?.takeIf { it.isNotBlank() } ?: canonicalName
}

/** Data about a product that the engine analyses (from Open Food Facts, the cache or OCR). */
data class ProductData(
    val barcode: String? = null,
    val productName: String = "",
    val brands: String = "",
    val imageUrl: String = "",
    val ingredientsText: String = "",
    val additivesTags: List<String> = emptyList(),
    val labelsTags: List<String> = emptyList(),
    val analysisTags: List<String> = emptyList(),
    val allergensTags: List<String> = emptyList(),
    val tracesTags: List<String> = emptyList(),
    val ingredientsTags: List<String> = emptyList(),
    val categoriesTags: List<String> = emptyList(),
)

data class EngineConfig(
    /** Null = general (majority) view without school-specific overrides. */
    val madhab: Madhab? = null,
    /** Rule id to the status the user chose; applied last. */
    val userOverrides: Map<String, RuleStatus> = emptyMap(),
)

data class AnalysisItem(
    val ruleId: String,
    val code: String?,
    val name: String,
    val category: RuleCategory,
    val status: RuleStatus,
    val defaultStatus: RuleStatus,
    val resolution: Resolution,
    val reason: String,
    /** The text that matched ("gélatine de porc", "E 471"); empty for product-level tags. */
    val matchedText: String,
    val explanation: String,
    /** False when the item comes from Open Food Facts tags rather than the ingredient text. */
    val foundInText: Boolean,
    val reasonCode: ReasonCode = ReasonCode.EXPLANATION,
    /** Modifier word, school name or category key used by [reasonCode]. */
    val reasonArg: String = "",
    val explanationKey: String = "",
    /** Display name per language (see [HalalRule.names]). */
    val names: Map<String, String> = emptyMap(),
) {
    fun displayName(language: String): String = names[language]?.takeIf { it.isNotBlank() } ?: name

    /** Items shown to the user: everything that is not plainly Halal, plus Halal items whose status was resolved. */
    val isNotable: Boolean get() = status != RuleStatus.HALAL || resolution != Resolution.DEFAULT || code != null
}

data class HalalAnalysisResult(
    val verdict: OverallVerdict,
    val confidence: ConfidenceLevel,
    val productName: String,
    val brands: String,
    val imageUrl: String,
    val sourceType: SourceType,
    /** HARAM, then MUSHBOOH, then resolved HALAL items. */
    val flaggedItems: List<AnalysisItem>,
    /** Every recognised ingredient, including plain Halal ones. */
    val allItems: List<AnalysisItem>,
    val traceWarnings: List<String>,
    val appliedMadhab: Madhab?,
    val isCertifiedHalal: Boolean,
    val isVegan: Boolean,
    val isVegetarian: Boolean,
    val hasIngredientData: Boolean,
    val disclaimerText: String = DISCLAIMER,
    val attributionText: String? = null,
) {
    companion object {
        const val DISCLAIMER = "This result is an automatic analysis of the ingredient list and may be incomplete. " +
            "Check the label, look for a trusted Halal certificate and ask a scholar when in doubt."
        const val OFF_ATTRIBUTION = "Product data from Open Food Facts (ODbL)"
    }
}
