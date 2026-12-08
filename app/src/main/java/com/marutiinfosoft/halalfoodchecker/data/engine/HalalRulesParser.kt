package com.marutiinfosoft.halalfoodchecker.data.engine

import org.json.JSONArray
import org.json.JSONObject

data class CertifierInfo(
    val id: String,
    val name: String,
    val acronym: String,
    val country: String,
    val region: String,
    val websiteUrl: String?,
    val description: String,
    /** Open Food Facts label tags that identify this certifier. */
    val offTags: List<String>,
)

/** Reads the bundled rule and certifier files. Also converts the JSON columns stored in Room. */
object HalalRulesParser {

    data class RulesFile(val version: Int, val rules: List<HalalRule>)
    data class CertifiersFile(val version: Int, val certifiers: List<CertifierInfo>)

    fun parseRules(json: String): RulesFile {
        val root = JSONObject(json)
        val arr = root.getJSONArray("rules")
        return RulesFile(root.optInt("version", 1), (0 until arr.length()).map { ruleFromJson(arr.getJSONObject(it)) })
    }

    fun parseCertifiers(json: String): CertifiersFile {
        val root = JSONObject(json)
        val arr = root.getJSONArray("certifiers")
        return CertifiersFile(root.optInt("version", 1), (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            CertifierInfo(
                id = o.getString("id"),
                name = o.getString("name"),
                acronym = o.optString("acronym"),
                country = o.optString("country"),
                region = o.optString("region"),
                websiteUrl = o.optStringOrNull("websiteUrl"),
                description = o.optString("description"),
                offTags = o.optJSONArray("offTags").toStringList(),
            )
        })
    }

    fun ruleFromJson(o: JSONObject) = HalalRule(
        id = o.getString("id"),
        code = o.optStringOrNull("code"),
        canonicalName = o.getString("canonicalName"),
        category = RuleCategory.parse(o.optString("category")),
        aliases = o.optJSONObject("aliases").toListMap(),
        defaultStatus = RuleStatus.parse(o.optString("defaultStatus")) ?: RuleStatus.MUSHBOOH,
        madhabOverrides = o.optJSONObject("madhabOverrides").toStringMap()
            .mapNotNull { (k, v) -> Madhab.parse(k)?.let { m -> RuleStatus.parse(v)?.let { m to it } } }.toMap(),
        haramModifiers = o.optJSONArray("haramModifiers").toStringList(),
        doubtModifiers = o.optJSONArray("doubtModifiers").toStringList(),
        safeModifiers = o.optJSONArray("safeModifiers").toStringList(),
        veganResolvesToHalal = o.optBoolean("veganResolvesToHalal", false),
        toxicityLevel = ToxicityLevel.parse(o.optString("toxicityLevel")),
        regulatoryStatus = o.optJSONObject("regulatoryStatus").toStringMap(),
        explanation = o.optString("explanation"),
        source = o.optString("source"),
        origin = o.optStringOrNull("origin"),
        functionalClass = o.optStringOrNull("functionalClass"),
        names = o.optJSONObject("names").toStringMap(),
        explanationKey = o.optString("explanationKey"),
    )

    // ------------------------------------------------------------ JSON column helpers (Room)

    fun listToJson(list: List<String>): String = JSONArray(list).toString()
    fun listFromJson(json: String?): List<String> =
        if (json.isNullOrBlank()) emptyList() else runCatching { JSONArray(json).toStringList() }.getOrDefault(emptyList())

    fun mapToJson(map: Map<String, String>): String = JSONObject(map as Map<*, *>).toString()
    fun mapFromJson(json: String?): Map<String, String> =
        if (json.isNullOrBlank()) emptyMap() else runCatching { JSONObject(json).toStringMap() }.getOrDefault(emptyMap())

    fun listMapToJson(map: Map<String, List<String>>): String =
        JSONObject().apply { map.forEach { (k, v) -> put(k, JSONArray(v)) } }.toString()
    fun listMapFromJson(json: String?): Map<String, List<String>> =
        if (json.isNullOrBlank()) emptyMap() else runCatching { JSONObject(json).toListMap() }.getOrDefault(emptyMap())

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() && it != "null" }

    private fun JSONArray?.toStringList(): List<String> =
        if (this == null) emptyList() else (0 until length()).mapNotNull { optString(it).takeIf { s -> s.isNotBlank() } }

    private fun JSONObject?.toStringMap(): Map<String, String> {
        if (this == null) return emptyMap()
        val out = LinkedHashMap<String, String>()
        keys().forEach { k -> if (!isNull(k)) out[k] = optString(k) }
        return out
    }

    private fun JSONObject?.toListMap(): Map<String, List<String>> {
        if (this == null) return emptyMap()
        val out = LinkedHashMap<String, List<String>>()
        keys().forEach { k -> out[k] = optJSONArray(k).toStringList() }
        return out
    }
}
