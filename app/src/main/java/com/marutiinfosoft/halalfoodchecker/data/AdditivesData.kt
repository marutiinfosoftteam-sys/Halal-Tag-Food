package com.marutiinfosoft.halalfoodchecker.data

import com.marutiinfosoft.halalfoodchecker.data.engine.HalalRule
import com.marutiinfosoft.halalfoodchecker.data.engine.RuleStatus
import com.marutiinfosoft.halalfoodchecker.data.engine.ToxicityLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Additive catalogue shown in the Additives screens. It is built from the E-number rules of the
 * halal_rules table (assets/halal_rules.json), so the list and the decision engine always agree.
 */
object AdditivesData {

    private val _state = MutableStateFlow<List<Additive>>(emptyList())
    /** Emits the catalogue once the rules have been loaded. */
    val state: StateFlow<List<Additive>> = _state.asStateFlow()
    val all: List<Additive> get() = _state.value

    @Volatile private var byCode: Map<String, Additive> = emptyMap()

    fun install(rules: List<HalalRule>) {
        val list = rules.filter { it.code != null }.map { it.toAdditive() }.sortedWith(compareBy({ codeNumber(it.code) }, { it.code }))
        byCode = list.associateBy { it.code.uppercase() }
        _state.value = list
    }

    /** Normalises "e-471", "E 471", "en:e322i", "E160a(ii)" to the catalogue code. */
    fun normalize(raw: String): String? {
        val m = Regex("""[eE]\s?-?\s?(\d{3,4})\s?([a-zA-Z]?)""").find(raw) ?: return null
        val digits = m.groupValues[1]
        val letter = m.groupValues[2].lowercase()
        // Roman numeral suffixes used by Open Food Facts (e322i, e471ii...) are not part of the code.
        val withLetter = if (letter.isNotEmpty() && letter != "i" && letter != "v") "E$digits$letter" else null
        return when {
            withLetter != null && byCode.containsKey(withLetter.uppercase()) -> withLetter
            else -> "E$digits"
        }
    }

    fun find(code: String): Additive? {
        val key = code.uppercase()
        return byCode[key] ?: byCode[key.trimEnd { it.isLetter() && it != 'E' }]
            ?: byCode.values.firstOrNull { it.code.uppercase().startsWith(key) && it.code.length == key.length + 1 }
    }

    fun categoryName(code: String): String = when (code) {
        "C" -> "Colour"
        "P" -> "Preservative"
        "A" -> "Antioxidant"
        "T" -> "Thickener / stabiliser"
        "E" -> "Emulsifier"
        "R" -> "Acidity regulator"
        "K" -> "Anti-caking agent"
        "F" -> "Flavour enhancer"
        "G" -> "Glazing agent / gas"
        "S" -> "Sweetener"
        "M" -> "Modified starch"
        else -> "Other"
    }

    private fun codeNumber(code: String) = code.drop(1).takeWhile { it.isDigit() }.toIntOrNull() ?: 0

    private fun HalalRule.toAdditive() = Additive(
        code = code!!,
        name = canonicalName,
        category = functionalClass ?: "O",
        status = defaultStatus.toHalalStatus(),
        origin = Origin.entries.firstOrNull { it.name == origin } ?: when (category.name) {
            "ALCOHOL" -> Origin.ALCOHOL
            "INSECT" -> Origin.INSECTS
            else -> Origin.SYNTHETIC
        },
        toxicity = when (toxicityLevel) {
            ToxicityLevel.NONE -> 1
            ToxicityLevel.LOW -> 2
            ToxicityLevel.MEDIUM -> 3
            ToxicityLevel.HIGH -> if (regulatoryStatus["EU"] == "NOT_AUTHORISED") 5 else 4
        },
        note = explanation,
        ruleId = id,
        regulatory = regulatoryStatus,
        names = names,
        explanationKey = explanationKey,
    )
}

fun RuleStatus.toHalalStatus(): HalalStatus = when (this) {
    RuleStatus.HALAL -> HalalStatus.HALAL
    RuleStatus.MUSHBOOH -> HalalStatus.MUSHBOOH
    RuleStatus.HARAM -> HalalStatus.HARAM
}

fun HalalStatus.toRuleStatus(): RuleStatus? = when (this) {
    HalalStatus.HALAL -> RuleStatus.HALAL
    HalalStatus.MUSHBOOH -> RuleStatus.MUSHBOOH
    HalalStatus.HARAM -> RuleStatus.HARAM
    HalalStatus.UNKNOWN -> null
}
