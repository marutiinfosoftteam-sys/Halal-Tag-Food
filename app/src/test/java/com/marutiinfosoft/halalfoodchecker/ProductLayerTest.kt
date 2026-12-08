package com.marutiinfosoft.halalfoodchecker

import com.marutiinfosoft.halalfoodchecker.data.Barcodes
import com.marutiinfosoft.halalfoodchecker.data.CriteriaIngredient
import com.marutiinfosoft.halalfoodchecker.data.HalalAnalysisUseCase
import com.marutiinfosoft.halalfoodchecker.data.HalalStatus
import com.marutiinfosoft.halalfoodchecker.data.Prefs
import com.marutiinfosoft.halalfoodchecker.data.api.OffResult
import com.marutiinfosoft.halalfoodchecker.data.api.OpenFoodFactsClient
import com.marutiinfosoft.halalfoodchecker.data.api.SlidingWindowRateLimiter
import com.marutiinfosoft.halalfoodchecker.data.engine.Madhab
import com.marutiinfosoft.halalfoodchecker.data.engine.RuleStatus
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class ProductLayerTest {

    // ------------------------------------------------------------------ rate limiter

    @Test fun rateLimiterAllowsTwelvePerSlidingMinute() {
        var now = 0L
        val limiter = SlidingWindowRateLimiter(maxCalls = 12, windowMillis = 60_000) { now }
        repeat(12) { assertTrue(limiter.tryAcquire()); now += 1_000 }
        assertFalse(limiter.tryAcquire())
        assertEquals(48_000, limiter.millisUntilNextPermit()) // now = 12 s, first call expires at 60 s
        now = 60_000 // first call (t=0) leaves the window
        assertTrue(limiter.tryAcquire())
        assertFalse(limiter.tryAcquire())
        now = 61_000
        assertTrue(limiter.tryAcquire())
    }

    // ------------------------------------------------------------------ barcodes

    @Test fun barcodeNormalisationAndCandidates() {
        assertEquals("0049000028911", Barcodes.normalize("049000028911"))
        assertEquals("0049000028911", Barcodes.normalize("00049000028911"))
        assertEquals("3017624010701", Barcodes.normalize("3017624010701"))
        assertEquals("96385074", Barcodes.normalize("96385074"))
        assertEquals(listOf("049000028911", "0049000028911"), Barcodes.lookupCandidates("049000028911"))
        assertEquals(listOf("04252614", "042100005264"), Barcodes.lookupCandidates("04252614"))
        assertTrue(Barcodes.lookupCandidates("123").isEmpty())
        assertTrue(Barcodes.hasValidCheckDigit("4001686301265"))
        assertFalse(Barcodes.hasValidCheckDigit("4001686301266"))
        assertEquals("042100005264", Barcodes.upcEToUpcA("04252614"))
    }

    // ------------------------------------------------------------------ Open Food Facts v3

    private val found = """{"code":"3017624010701","errors":[],"product":{"code":"3017624010701","product_name":"Nutella","brands":"Ferrero,Nutella",
        "image_front_small_url":"https://img/small.jpg","ingredients_text":"Sucre, huile de palme","ingredients_text_en":"Sugar, palm oil, hazelnuts 13%, skimmed milk powder",
        "additives_tags":["en:e322","en:e322i"],"labels_tags":["en:no-gluten"],"ingredients_analysis_tags":["en:palm-oil","en:non-vegan"],"traces_tags":[],"quantity":"400 g","lang":"fr"},
        "result":{"id":"product_found"},"status":"success","warnings":[]}"""

    @Test fun parsesV3Success() {
        val r = OpenFoodFactsClient.parse(found, "3017624010701", "en")
        assertTrue(r is OffResult.Success)
        val p = (r as OffResult.Success).product
        assertEquals("3017624010701", p.code)
        assertEquals("Nutella", p.data.productName)
        assertEquals("Ferrero", p.data.brands)
        assertEquals("400 g", p.quantity)
        // The English text is a complete translation, so it is preferred for an English user.
        assertTrue(p.data.ingredientsText.startsWith("Sugar"))
        assertEquals(listOf("en:e322", "en:e322i"), p.data.additivesTags)
        // A French user gets the label's own text.
        assertTrue((OpenFoodFactsClient.parse(found, "3017624010701", "fr") as OffResult.Success).product.data.ingredientsText.startsWith("Sucre"))
        // Without a Japanese text, a Japanese user reads the English one rather than the French label.
        assertTrue((OpenFoodFactsClient.parse(found, "3017624010701", "ja") as OffResult.Success).product.data.ingredientsText.startsWith("Sugar"))
    }

    @Test fun parsesV3NotFoundAndRejectsHtml() {
        val notFound = """{"code":"0000000000000","errors":[{"message":{"id":"product_not_found"}}],"result":{"id":"product_not_found"},"status":"failure"}"""
        assertEquals(OffResult.NotFound, OpenFoodFactsClient.parse(notFound, "0000000000000", "en"))
        assertEquals(null, OpenFoodFactsClient.parse("<html><body>Page temporarily unavailable</body></html>", "1", "en"))
    }

    private fun clientAnswering(code: Int, body: String, contentType: String = "application/json", seen: MutableList<String>? = null) =
        OpenFoodFactsClient(
            userAgent = "HalalFoodChecker/1.2 (https://example.org)",
            client = OkHttpClient.Builder().addInterceptor(Interceptor { chain ->
                seen?.add(chain.request().header("User-Agent").orEmpty())
                seen?.add(chain.request().url.toString())
                Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code).message("x")
                    .body(body.toResponseBody(contentType.toMediaType())).build()
            }).build(),
        )

    @Test fun clientMapsHttpStatusesAndSendsUserAgent() {
        val seen = mutableListOf<String>()
        val ok = clientAnswering(200, found, seen = seen).fetch("3017624010701", "en")
        assertTrue(ok is OffResult.Success)
        assertEquals("HalalFoodChecker/1.2 (https://example.org)", seen[0])
        assertTrue(seen[1], seen[1].startsWith("https://world.openfoodfacts.org/api/v3/product/3017624010701?fields="))
        assertTrue(seen[1].contains("additives_tags") && seen[1].contains("ingredients_analysis_tags") && seen[1].contains("traces_tags"))

        assertEquals(OffResult.NotFound, clientAnswering(404, """{"status":"failure","result":{"id":"product_not_found"}}""").fetch("1", "en"))
        assertEquals(OffResult.RateLimited, clientAnswering(429, "").fetch("1", "en"))
        assertEquals(OffResult.ServiceError(503), clientAnswering(503, "<html>busy</html>", "text/html").fetch("1", "en"))
        assertEquals(OffResult.ServiceError(200), clientAnswering(200, "<html>Page temporarily unavailable</html>", "text/html").fetch("1", "en"))

        val offline = OpenFoodFactsClient("UA", client = OkHttpClient.Builder().addInterceptor(Interceptor { throw IOException("no network") }).build())
        assertTrue(offline.fetch("1", "en") is OffResult.Offline)
    }

    // ------------------------------------------------------------------ configuration

    @Test fun criteriaBecomeRulesButOwnRulesWin() {
        val criteria = mapOf(
            CriteriaIngredient.VINEGAR to HalalStatus.HALAL,
            CriteriaIngredient.ENZYME to HalalStatus.MUSHBOOH,
            CriteriaIngredient.VANILLA to HalalStatus.HARAM,
        )
        val config = HalalAnalysisUseCase.config(Madhab.HANAFI, criteria, mapOf("vinegar" to RuleStatus.HARAM))
        assertEquals(Madhab.HANAFI, config.madhab)
        assertEquals(RuleStatus.HARAM, config.userOverrides["vinegar"])
        assertEquals(RuleStatus.HARAM, config.userOverrides["vanilla_extract"])
        // "Mushbooh" is the default answer and adds no rule.
        assertFalse(config.userOverrides.containsKey("rennet"))
    }

    @Test fun adFreeRemainingSecondsRoundsAndExpiresCleanly() {
        val now = 1_000_000L
        val until = now + Prefs.TEN_MINUTES_AD_FREE_MS
        assertEquals(600L, Prefs.remainingAdFreeSeconds(until, now))
        assertEquals(599L, Prefs.remainingAdFreeSeconds(until, now + 1_000L))
        assertEquals(1L, Prefs.remainingAdFreeSeconds(until, until - 1L))
        assertEquals(0L, Prefs.remainingAdFreeSeconds(until, until))
        assertEquals(0L, Prefs.remainingAdFreeSeconds(until, until + 5_000L))
        assertEquals(0L, Prefs.remainingAdFreeSeconds(0L, now))
    }
}
