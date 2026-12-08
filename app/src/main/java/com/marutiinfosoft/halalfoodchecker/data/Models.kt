package com.marutiinfosoft.halalfoodchecker.data

enum class HalalStatus {
    HALAL, MUSHBOOH, HARAM, UNKNOWN;

    companion object {
        fun parse(value: String?): HalalStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: UNKNOWN

        /** The most restrictive of two statuses (Haram > Mushbooh > Halal > Unknown). */
        fun worst(a: HalalStatus, b: HalalStatus): HalalStatus = if (a.rank >= b.rank) a else b
    }

    val rank: Int
        get() = when (this) {
            UNKNOWN -> 0
            HALAL -> 1
            MUSHBOOH -> 2
            HARAM -> 3
        }
}

/** Where an additive usually comes from. Shown as an icon in lists and in the Guide legend. */
enum class Origin(val emoji: String) {
    PORK("🐖"),
    ANIMAL("🐄"),
    INSECTS("🐞"),
    ALCOHOL("🍷"),
    VEGETABLE("🌿"),
    PETROLEUM("🛢️"),
    SYNTHETIC("⚗️"),
    MINERAL("🧂");
}

/** Toxicity scale used by the additive list (1 = no or little toxicity ... 5 = very toxic). */
object Toxicity {
    const val MIN = 1
    const val MAX = 5
}

data class Additive(
    val code: String,
    val name: String,
    val category: String,
    val status: HalalStatus,
    val origin: Origin,
    val toxicity: Int,
    val note: String = "",
    /** Id of the halal_rules row this additive comes from (used for user overrides). */
    val ruleId: String = code.lowercase(),
    /** Region (EU, US...) to authorisation status. */
    val regulatory: Map<String, String> = emptyMap(),
    /** Name per app language (from Open Food Facts); [name] is English. */
    val names: Map<String, String> = emptyMap(),
    /** Key of the translated short description. */
    val explanationKey: String = "",
)

/** The three ingredients whose ruling differs between schools; users choose their own status. */
enum class CriteriaIngredient(val shortCode: String) {
    VINEGAR("VIN"),
    ENZYME("ENZ"),
    VANILLA("ALV"),
}

/** How a history entry was produced. */
enum class ScanType { BARCODE, OCR, MANUAL }
