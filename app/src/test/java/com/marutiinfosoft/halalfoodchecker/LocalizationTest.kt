package com.marutiinfosoft.halalfoodchecker

import com.marutiinfosoft.halalfoodchecker.core.LocaleHelper
import com.marutiinfosoft.halalfoodchecker.data.content.ContentLocalizer
import com.marutiinfosoft.halalfoodchecker.data.content.HealthTips
import com.marutiinfosoft.halalfoodchecker.data.content.ProphetFoods
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalRulesParser
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class LocalizationTest {

    /** English source of every translatable article text, including certification body descriptions. */
    private fun englishCatalog(): Map<String, String> {
        val certifiers = HalalRulesParser.parseCertifiers(File("src/main/assets/halal_certifiers.json").readText()).certifiers
        return ContentLocalizer.englishCatalog() + certifiers.filter { it.description.isNotBlank() }.associate { "cert.${it.id}.description" to it.description }
    }

    @Test fun writeEnglishCatalog() {
        val catalog = englishCatalog()
        assertTrue(catalog.size > 100)
        File("build/content_en.json").writeText(JSONObject(catalog as Map<*, *>).toString(1))
    }

    @Test fun everyLanguageHasEveryArticleText() {
        val keys = englishCatalog().keys
        val missing = LocaleHelper.supported.map { it.first }.filter { it != "en" }.associateWith { lang ->
            val file = File("src/main/assets/i18n/content_$lang.json")
            if (!file.exists()) return@associateWith keys.size
            val map = ContentLocalizer.parse(file.readText())
            keys.count { map[it].isNullOrBlank() }
        }.filterValues { it > 0 }
        assertEquals("missing article translations per language: $missing", emptyMap<String, Int>(), missing)
    }

    @Test fun translationsKeepPlaceholdersAndAreUsed() {
        val en = englishCatalog()
        LocaleHelper.supported.map { it.first }.filter { it != "en" }.forEach { lang ->
            val file = File("src/main/assets/i18n/content_$lang.json")
            if (!file.exists()) return@forEach
            val map = ContentLocalizer.parse(file.readText())
            map.forEach { (k, v) ->
                assertTrue("$lang: unknown key $k", en.containsKey(k))
                // Only real format placeholders matter: a literal percent sign may be written "٪" in Arabic script.
                assertEquals("$lang/$k: %s placeholders", placeholders(en.getValue(k)), placeholders(v))
            }
            // The localizer really applies the file.
            ContentLocalizer.install(lang, map)
            assertEquals(map["pf.dates.name"], ProphetFoods.byId("dates")?.name)
            assertTrue(HealthTips.all().first { it.id == "e471" }.title == map["tip.e471.title"])
        }
        ContentLocalizer.install("en", emptyMap())
    }

    private fun placeholders(text: String) = Regex("%(\\d+\\$)?s").findAll(text).count()
}
