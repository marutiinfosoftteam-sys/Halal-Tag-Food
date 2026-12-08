package com.marutiinfosoft.halalfoodchecker.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.marutiinfosoft.halalfoodchecker.data.engine.Madhab
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class LiquidUnit { LITRE, FL_OZ }
enum class WeightUnit { KG, LB }
enum class WeekStart(val isoDay: Int) { MONDAY(1), SATURDAY(6), SUNDAY(7) }

/** App settings and user choices, persisted in SharedPreferences and exposed as StateFlows. */
class Prefs(context: Context) {
    private val sp: SharedPreferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private fun <T> state(read: () -> T) = MutableStateFlow(read())

    private val _onboardingDone = state { sp.getBoolean(K_ONBOARDING, false) }
    val onboardingDone: StateFlow<Boolean> = _onboardingDone.asStateFlow()

    /** BCP-47 language tag, or "" to follow the device language. */
    val language: String get() = sp.getString(K_LANGUAGE, "") ?: ""

    private val _criteria = state {
        CriteriaIngredient.entries.associateWith {
            HalalStatus.parse(sp.getString(K_CRITERIA + it.name, HalalStatus.MUSHBOOH.name))
        }
    }
    val criteria: StateFlow<Map<CriteriaIngredient, HalalStatus>> = _criteria.asStateFlow()

    private val _madhab = state { Madhab.parse(sp.getString(K_MADHAB, null)) }
    /** School of jurisprudence used by the Halal engine; null = general (majority) view. */
    val madhab: StateFlow<Madhab?> = _madhab.asStateFlow()

    /** Versions of the bundled rule / certifier files already copied into the database. */
    var rulesVersion: Int
        get() = sp.getInt(K_RULES_VERSION, 0)
        set(value) = sp.edit { putInt(K_RULES_VERSION, value) }
    var certifiersVersion: Int
        get() = sp.getInt(K_CERT_VERSION, 0)
        set(value) = sp.edit { putInt(K_CERT_VERSION, value) }

    private val _historyLimit = state { sp.getInt(K_HISTORY_LIMIT, 50) }
    val historyLimit: StateFlow<Int> = _historyLimit.asStateFlow()

    private val _theme = state { enumValue(sp.getString(K_THEME, null), ThemeMode.SYSTEM) }
    val theme: StateFlow<ThemeMode> = _theme.asStateFlow()

    private val _tipNotifications = state { sp.getBoolean(K_TIPS, true) }
    val tipNotifications: StateFlow<Boolean> = _tipNotifications.asStateFlow()

    private val _liquidUnit = state { enumValue(sp.getString(K_LIQUID, null), LiquidUnit.LITRE) }
    val liquidUnit: StateFlow<LiquidUnit> = _liquidUnit.asStateFlow()

    private val _weightUnit = state { enumValue(sp.getString(K_WEIGHT, null), WeightUnit.KG) }
    val weightUnit: StateFlow<WeightUnit> = _weightUnit.asStateFlow()

    private val _weekStart = state { enumValue(sp.getString(K_WEEK, null), WeekStart.MONDAY) }
    val weekStart: StateFlow<WeekStart> = _weekStart.asStateFlow()

    private val _email = state { sp.getString(K_EMAIL, "") ?: "" }
    val email: StateFlow<String> = _email.asStateFlow()

    private val _counters = state {
        ScanCounters(sp.getInt(K_HALAL_COUNT, 0), sp.getInt(K_HARAM_COUNT, 0), sp.getInt(K_MUSHBOOH_COUNT, 0))
    }
    val counters: StateFlow<ScanCounters> = _counters.asStateFlow()

    private val _adFreeUntilMs = state { sp.getLong(K_AD_FREE_UNTIL, 0L) }
    /** Epoch-millis deadline until which banner ads stay hidden (10-minute ad-free pass). */
    val adFreeUntilMs: StateFlow<Long> = _adFreeUntilMs.asStateFlow()

    fun setOnboardingDone() {
        sp.edit { putBoolean(K_ONBOARDING, true) }
        _onboardingDone.value = true
    }

    fun setLanguage(tag: String) = sp.edit(commit = true) { putString(K_LANGUAGE, tag) }

    fun setCriteria(item: CriteriaIngredient, status: HalalStatus) {
        sp.edit { putString(K_CRITERIA + item.name, status.name) }
        _criteria.value = _criteria.value + (item to status)
    }

    fun setMadhab(value: Madhab?) {
        sp.edit { putString(K_MADHAB, value?.name) }
        _madhab.value = value
    }

    /**
     * Additive statuses saved by version 1.1 (before user rules moved into the database).
     * Returns them once and removes them from the preferences.
     */
    fun takeLegacyCustomStatuses(): Map<String, HalalStatus> {
        val raw = sp.getString(K_CUSTOM, null) ?: return emptyMap()
        sp.edit { remove(K_CUSTOM) }
        return decodeMap(raw)
    }

    fun setHistoryLimit(limit: Int) {
        sp.edit { putInt(K_HISTORY_LIMIT, limit) }
        _historyLimit.value = limit
    }

    fun setTheme(mode: ThemeMode) {
        sp.edit { putString(K_THEME, mode.name) }
        _theme.value = mode
    }

    fun setTipNotifications(enabled: Boolean) {
        sp.edit { putBoolean(K_TIPS, enabled) }
        _tipNotifications.value = enabled
    }

    fun setLiquidUnit(unit: LiquidUnit) {
        sp.edit { putString(K_LIQUID, unit.name) }
        _liquidUnit.value = unit
    }

    fun setWeightUnit(unit: WeightUnit) {
        sp.edit { putString(K_WEIGHT, unit.name) }
        _weightUnit.value = unit
    }

    fun setWeekStart(start: WeekStart) {
        sp.edit { putString(K_WEEK, start.name) }
        _weekStart.value = start
    }

    fun setEmail(value: String) {
        sp.edit { putString(K_EMAIL, value.trim()) }
        _email.value = value.trim()
    }

    /** Weight (kg) and height (cm) the user last entered in the Daily tracker; null until they enter one. */
    val lastWeightKg: Double? get() = sp.getString(K_LAST_WEIGHT, null)?.toDoubleOrNull()
    val lastHeightCm: Double? get() = sp.getString(K_LAST_HEIGHT, null)?.toDoubleOrNull()
    fun setLastWeightKg(kg: Double) = sp.edit { putString(K_LAST_WEIGHT, kg.toString()) }
    fun setLastHeightCm(cm: Double) = sp.edit { putString(K_LAST_HEIGHT, cm.toString()) }

    fun countScan(status: HalalStatus) {
        val c = _counters.value
        val updated = when (status) {
            HalalStatus.HALAL -> c.copy(halal = c.halal + 1)
            HalalStatus.HARAM -> c.copy(haram = c.haram + 1)
            HalalStatus.MUSHBOOH -> c.copy(mushbooh = c.mushbooh + 1)
            HalalStatus.UNKNOWN -> return
        }
        sp.edit {
            putInt(K_HALAL_COUNT, updated.halal)
            putInt(K_HARAM_COUNT, updated.haram)
            putInt(K_MUSHBOOH_COUNT, updated.mushbooh)
        }
        _counters.value = updated
    }

    /** Grants a 10-minute ad-free window starting at [nowMs] and returns the expiration timestamp. */
    fun activateAdFree10Minutes(nowMs: Long = System.currentTimeMillis()): Long {
        val until = nowMs + TEN_MINUTES_AD_FREE_MS
        sp.edit { putLong(K_AD_FREE_UNTIL, until) }
        _adFreeUntilMs.value = until
        return until
    }

    /** Clears the active ad-free window so ads show normally again. */
    fun clearAdFree() {
        sp.edit { remove(K_AD_FREE_UNTIL) }
        _adFreeUntilMs.value = 0L
    }

    private inline fun <reified E : Enum<E>> enumValue(name: String?, default: E): E =
        enumValues<E>().firstOrNull { it.name == name } ?: default

    private fun decodeMap(raw: String): Map<String, HalalStatus> =
        raw.split(';').mapNotNull { part ->
            val kv = part.split('=')
            if (kv.size == 2 && kv[0].isNotBlank()) kv[0] to HalalStatus.parse(kv[1]) else null
        }.toMap()

    companion object {
        const val TEN_MINUTES_AD_FREE_MS = 10L * 60_000L

        /** Remaining whole seconds (ceiled, 0..600) in an ad-free window, or 0 if expired. */
        fun remainingAdFreeSeconds(untilMs: Long, nowMs: Long = System.currentTimeMillis()): Long {
            val diff = untilMs - nowMs
            return if (diff <= 0L) 0L else ((diff + 999L) / 1000L).coerceAtMost(TEN_MINUTES_AD_FREE_MS / 1000L)
        }

        private const val K_ONBOARDING = "onboarding_done"
        private const val K_LANGUAGE = "language"
        private const val K_CRITERIA = "criteria_"
        private const val K_CUSTOM = "custom_statuses"
        private const val K_MADHAB = "madhab"
        private const val K_RULES_VERSION = "rules_version"
        private const val K_CERT_VERSION = "certifiers_version"
        private const val K_HISTORY_LIMIT = "history_limit"
        private const val K_THEME = "theme"
        private const val K_TIPS = "tip_notifications"
        private const val K_LIQUID = "liquid_unit"
        private const val K_WEIGHT = "weight_unit"
        private const val K_WEEK = "week_start"
        private const val K_EMAIL = "email"
        private const val K_LAST_WEIGHT = "tracker_last_weight_kg"
        private const val K_LAST_HEIGHT = "tracker_last_height_cm"
        private const val K_HALAL_COUNT = "count_halal"
        private const val K_HARAM_COUNT = "count_haram"
        private const val K_MUSHBOOH_COUNT = "count_mushbooh"
        private const val K_AD_FREE_UNTIL = "ad_free_until_ms"
    }
}

data class ScanCounters(val halal: Int, val haram: Int, val mushbooh: Int)
