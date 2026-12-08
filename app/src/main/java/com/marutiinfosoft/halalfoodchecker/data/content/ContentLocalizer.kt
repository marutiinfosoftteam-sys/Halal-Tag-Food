package com.marutiinfosoft.halalfoodchecker.data.content

import android.content.Context
import org.json.JSONObject

/**
 * Translations of the app's articles (Foods of the Prophet, health tips, seasonal foods, sources,
 * certification bodies). English lives in the Kotlin content objects; every other language has
 * assets/i18n/content_<lang>.json mapping a stable key ("pf.dates.summary") to the translated text.
 * A missing key falls back to English, so a language can never break a screen.
 */
object ContentLocalizer {
    @Volatile private var lang: String = "en"
    @Volatile private var map: Map<String, String> = emptyMap()
    @Volatile private var loader: ((String) -> String?)? = null

    /** Called at start-up and whenever the app language changes. */
    fun init(context: Context, language: String) {
        val assets = context.applicationContext.assets
        loader = { l -> runCatching { assets.open("i18n/content_$l.json").bufferedReader().use { it.readText() } }.getOrNull() }
        setLanguage(language)
    }

    /** For unit tests: supply translations directly. */
    fun install(language: String, translations: Map<String, String>) {
        lang = language
        map = translations
    }

    @Synchronized
    fun setLanguage(language: String) {
        if (language == lang && (map.isNotEmpty() || language == "en")) return
        lang = language
        map = if (language == "en") emptyMap() else loader?.invoke(language)?.let(::parse).orEmpty()
    }

    val language: String get() = lang

    fun t(key: String, english: String): String = map[key]?.takeIf { it.isNotBlank() } ?: english

    fun parse(json: String): Map<String, String> {
        val o = JSONObject(json)
        val out = HashMap<String, String>(o.length() * 2)
        o.keys().forEach { k -> out[k] = o.optString(k) }
        return out
    }

    /** Every translatable English text with its key (the source for the translation files). */
    fun englishCatalog(): Map<String, String> = LinkedHashMap<String, String>().apply {
        ProphetFoods.entries().forEach { (k, v) -> put(k, v) }
        HealthTips.entries().forEach { (k, v) -> put(k, v) }
        SeasonalFoods.entries().forEach { (k, v) -> put(k, v) }
        InfoSources.entries().forEach { (k, v) -> put(k, v) }
    }
}

/** Short alias used by the content objects. */
internal fun tr(key: String, english: String) = ContentLocalizer.t(key, english)

/** Key-safe form of an English name ("Persimmon (khaki)" -> "persimmon_khaki"). */
internal fun slug(text: String) = text.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
