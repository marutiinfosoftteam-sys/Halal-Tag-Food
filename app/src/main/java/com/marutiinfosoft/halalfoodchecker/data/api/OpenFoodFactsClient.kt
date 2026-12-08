package com.marutiinfosoft.halalfoodchecker.data.api

import com.marutiinfosoft.halalfoodchecker.data.engine.ProductData
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Adds the User-Agent Open Food Facts asks every app to send: "AppName/Version (contact)". */
class UserAgentInterceptor(private val userAgent: String) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response =
        chain.proceed(chain.request().newBuilder().header("User-Agent", userAgent).build())
}

/** A product as returned by Open Food Facts, plus the display-only fields. */
data class OffProduct(val code: String, val data: ProductData, val quantity: String)

sealed interface OffResult {
    data class Success(val product: OffProduct) : OffResult
    data object NotFound : OffResult
    data object RateLimited : OffResult
    /** Server error, maintenance page or unreadable answer. */
    data class ServiceError(val httpCode: Int) : OffResult
    /** No connection, DNS failure or timeout. */
    data class Offline(val error: IOException) : OffResult
}

/**
 * Open Food Facts product API v3: GET https://world.openfoodfacts.org/api/v3/product/{barcode}.
 * Blocking; call it from a background dispatcher. Never call it while the user is typing: only for a
 * scanned or submitted barcode (the repository enforces the rate limit).
 */
class OpenFoodFactsClient(
    userAgent: String,
    private val baseUrl: String = "https://world.openfoodfacts.org",
    client: OkHttpClient? = null,
) {
    private val http: OkHttpClient = (client?.newBuilder() ?: OkHttpClient.Builder())
        // First, so every other interceptor already sees the header.
        .apply { interceptors().add(0, UserAgentInterceptor(userAgent)) }
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(20, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    fun fetch(barcode: String, lang: String): OffResult {
        val fields = (BASE_FIELDS + listOf("product_name_$lang", "ingredients_text_$lang")).distinct().joinToString(",")
        val request = Request.Builder()
            .url("$baseUrl/api/v3/product/$barcode?fields=$fields")
            .header("Accept", "application/json")
            .get()
            .build()
        return try {
            http.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                when {
                    response.code == 404 -> OffResult.NotFound
                    response.code == 429 -> OffResult.RateLimited
                    response.code !in 200..299 -> OffResult.ServiceError(response.code)
                    else -> parse(body, barcode, lang) ?: OffResult.ServiceError(response.code)
                }
            }
        } catch (e: IOException) {
            OffResult.Offline(e)
        }
    }

    companion object {
        /** Fields requested from the API (spec list plus category/ingredient taxonomy and display fields). */
        val BASE_FIELDS = listOf(
            "code", "product_name", "brands", "image_front_small_url",
            "ingredients_text", "ingredients_text_en", "ingredients_text_de", "ingredients_text_fr", "ingredients_text_ar",
            "additives_tags", "labels_tags", "ingredients_analysis_tags", "allergens_tags", "traces_tags",
            "categories_tags", "ingredients_tags", "product_name_en", "image_front_url", "quantity", "lang",
        )

        /** Parses a v3 answer; null when the body is not a valid API answer (maintenance page, HTML...). */
        fun parse(body: String, requestedCode: String, lang: String): OffResult? {
            val json = runCatching { JSONObject(body) }.getOrNull() ?: return null
            val status = json.optString("status")
            val resultId = json.optJSONObject("result")?.optString("id").orEmpty()
            val p = json.optJSONObject("product")
            if (status == "failure" || resultId == "product_not_found" || p == null) {
                return if (status.isEmpty() && resultId.isEmpty()) null else OffResult.NotFound
            }
            fun str(vararg keys: String) = keys.asSequence()
                .filter { p.has(it) && !p.isNull(it) }
                .map { p.optString(it, "").trim() }
                .firstOrNull { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
                .orEmpty()
            fun list(key: String): List<String> {
                val arr = p.optJSONArray(key) ?: return emptyList()
                return (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() && !it.equals("null", true) }
            }
            val primary = str("ingredients_text")
            // A translation counts only when it is complete enough compared with the label's own text.
            fun complete(t: String) = t.isNotBlank() && (primary.isBlank() || t.length >= primary.length * 0.4)
            val inLang = str("ingredients_text_$lang")
            val english = str("ingredients_text_en")
            // The user's language first, then English as the most widely read fallback, then the label's own language.
            val ingredients = when {
                complete(inLang) -> inLang
                primary.isNotBlank() && str("lang") == lang -> primary
                complete(english) -> english
                primary.isNotBlank() -> primary
                else -> str("ingredients_text_en", "ingredients_text_de", "ingredients_text_fr", "ingredients_text_ar")
            }
            val code = json.optString("code").filter { it.isDigit() }.ifEmpty { p.optString("code").filter { it.isDigit() } }.ifEmpty { requestedCode }
            return OffResult.Success(
                OffProduct(
                    code = code,
                    quantity = str("quantity"),
                    data = ProductData(
                        barcode = code,
                        productName = str("product_name_$lang", "product_name_en", "product_name"),
                        brands = str("brands").split(',').first().trim(),
                        imageUrl = str("image_front_url", "image_front_small_url"),
                        ingredientsText = ingredients,
                        additivesTags = list("additives_tags"),
                        labelsTags = list("labels_tags"),
                        analysisTags = list("ingredients_analysis_tags"),
                        allergensTags = list("allergens_tags"),
                        tracesTags = list("traces_tags"),
                        ingredientsTags = list("ingredients_tags"),
                        categoriesTags = list("categories_tags"),
                    ),
                ),
            )
        }
    }
}
