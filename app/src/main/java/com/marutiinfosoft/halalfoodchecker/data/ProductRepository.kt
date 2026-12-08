package com.marutiinfosoft.halalfoodchecker.data

import com.marutiinfosoft.halalfoodchecker.data.api.OffResult
import com.marutiinfosoft.halalfoodchecker.data.api.OpenFoodFactsClient
import com.marutiinfosoft.halalfoodchecker.data.api.SlidingWindowRateLimiter
import com.marutiinfosoft.halalfoodchecker.data.engine.EngineConfig
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalAnalysisResult
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalRulesParser
import com.marutiinfosoft.halalfoodchecker.data.engine.OverallVerdict
import com.marutiinfosoft.halalfoodchecker.data.engine.ProductData
import com.marutiinfosoft.halalfoodchecker.data.engine.SourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Product shown on the result screen. */
data class Product(
    val barcode: String,
    val name: String,
    val brand: String,
    val imageUrl: String,
    val quantity: String,
    val ingredientsText: String,
    /** True when the data comes from the on-device cache. */
    val fromCache: Boolean,
    val cachedAt: Long,
    /** Everything the decision engine needs. */
    val data: ProductData,
)

enum class FallbackReason { OFFLINE, NOT_FOUND, RATE_LIMITED, SERVICE_UNAVAILABLE, NO_INGREDIENT_DATA }

sealed interface LookupOutcome {
    data class Found(val product: Product, val result: HalalAnalysisResult, val sourceType: SourceType) : LookupOutcome

    /** No usable data: the result screen offers "Scan Ingredient Label (Offline OCR)" in one tap. */
    data class NeedsOcrFallback(val barcode: String, val productNameIfAny: String?, val reason: FallbackReason) : LookupOutcome
}

/**
 * Three-tier product lookup:
 *  1. Room cache (normalised barcode) younger than 30 days: answered without network.
 *  2. Open Food Facts API v3, at most 12 calls per minute; usable answers are cached.
 *  3. Otherwise [LookupOutcome.NeedsOcrFallback] (offline, not found, rate limited, server error, no ingredients).
 *     An older cached copy is used instead when the network fails.
 */
class ProductRepository(
    private val dao: CachedProductDao,
    private val api: OpenFoodFactsClient,
    private val analysis: HalalAnalysisUseCase,
    private val language: () -> String,
    private val limiter: SlidingWindowRateLimiter = SlidingWindowRateLimiter(maxCalls = 12, windowMillis = 60_000),
    private val clock: () -> Long = System::currentTimeMillis,
) {
    suspend fun lookup(rawBarcode: String, config: EngineConfig): LookupOutcome = withContext(Dispatchers.IO) {
        val candidates = Barcodes.lookupCandidates(rawBarcode)
        val digits = rawBarcode.filter { it.isDigit() }
        if (candidates.isEmpty()) return@withContext LookupOutcome.NeedsOcrFallback(digits, null, FallbackReason.NOT_FOUND)

        val lang = language()

        // ---- Tier 1: cache (fresh, and fetched in the current app language)
        val cached = candidates.map { Barcodes.normalize(it) }.distinct().firstNotNullOfOrNull { dao.get(it) }
        if (cached != null && clock() - cached.cachedAt < MAX_CACHE_AGE_MS && cached.lang == lang) {
            return@withContext found(cached.toProduct(fromCache = true), SourceType.BARCODE_CACHE, config)
        }

        // ---- Tier 2: Open Food Facts
        var reason = FallbackReason.NOT_FOUND
        var nameIfAny: String? = cached?.productName
        loop@ for (code in candidates) {
            if (!limiter.tryAcquire()) { reason = FallbackReason.RATE_LIMITED; break }
            var answer = api.fetch(code, lang)
            if (answer is OffResult.Offline && limiter.tryAcquire()) {
                delay(RETRY_DELAY_MS) // one retry for a weak signal in a shop
                answer = api.fetch(code, lang)
            }
            when (answer) {
                is OffResult.Success -> {
                    val product = answer.product
                    val entity = product.toEntity(clock(), lang)
                    val result = analysis.analyze(product.data, SourceType.BARCODE_API, config)
                    if (isUsable(product.data, result)) {
                        dao.put(entity)
                        return@withContext LookupOutcome.Found(entity.toProduct(fromCache = false), result, SourceType.BARCODE_API)
                    }
                    nameIfAny = product.data.productName.ifBlank { nameIfAny }
                    reason = FallbackReason.NO_INGREDIENT_DATA
                    break@loop
                }
                OffResult.NotFound -> continue@loop
                OffResult.RateLimited -> { reason = FallbackReason.RATE_LIMITED; break@loop }
                is OffResult.ServiceError -> { reason = FallbackReason.SERVICE_UNAVAILABLE; break@loop }
                is OffResult.Offline -> { reason = FallbackReason.OFFLINE; break@loop }
            }
        }

        // An older copy (or one in another language) is better than nothing when the network failed.
        if (cached != null && reason != FallbackReason.NOT_FOUND) {
            return@withContext found(cached.toProduct(fromCache = true), SourceType.BARCODE_CACHE, config)
        }
        LookupOutcome.NeedsOcrFallback(Barcodes.normalize(candidates.first()), nameIfAny?.takeIf { it.isNotBlank() }, reason)
    }

    /** The cached data of a product, whatever its age, or null when it is not cached. */
    suspend fun cachedData(barcode: String): ProductData? = withContext(Dispatchers.IO) {
        dao.get(Barcodes.normalize(barcode))?.toProduct(fromCache = true)?.data
    }

    /** Removes cached products older than [maxAgeMs] (kept small; called at start-up). */
    suspend fun prune(maxAgeMs: Long = 4 * MAX_CACHE_AGE_MS) = withContext(Dispatchers.IO) { dao.deleteOlderThan(clock() - maxAgeMs) }

    private suspend fun found(product: Product, source: SourceType, config: EngineConfig) =
        LookupOutcome.Found(product, analysis.analyze(product.data, source, config), source)

    private fun isUsable(data: ProductData, result: HalalAnalysisResult) =
        data.ingredientsText.isNotBlank() || data.additivesTags.isNotEmpty() || result.verdict != OverallVerdict.INSUFFICIENT_DATA

    companion object {
        const val MAX_CACHE_AGE_MS = 30L * 24 * 60 * 60 * 1000
        private const val RETRY_DELAY_MS = 600L
    }
}

private fun com.marutiinfosoft.halalfoodchecker.data.api.OffProduct.toEntity(now: Long, lang: String) = CachedProductEntity(
    barcode = Barcodes.normalize(code),
    productName = data.productName.ifBlank { null },
    brands = data.brands.ifBlank { null },
    imageUrl = data.imageUrl.ifBlank { null },
    rawIngredientsText = data.ingredientsText.ifBlank { null },
    additivesTagsJson = HalalRulesParser.listToJson(data.additivesTags),
    labelsTagsJson = HalalRulesParser.listToJson(data.labelsTags),
    analysisTagsJson = HalalRulesParser.listToJson(data.analysisTags),
    tracesTagsJson = HalalRulesParser.listToJson(data.tracesTags),
    cachedAt = now,
    allergensTagsJson = HalalRulesParser.listToJson(data.allergensTags),
    ingredientsTagsJson = HalalRulesParser.listToJson(data.ingredientsTags),
    categoriesTagsJson = HalalRulesParser.listToJson(data.categoriesTags),
    quantity = quantity.ifBlank { null },
    lang = lang,
)

private fun CachedProductEntity.toProduct(fromCache: Boolean): Product {
    val data = ProductData(
        barcode = barcode,
        productName = productName.orEmpty(),
        brands = brands.orEmpty(),
        imageUrl = imageUrl.orEmpty(),
        ingredientsText = rawIngredientsText.orEmpty(),
        additivesTags = HalalRulesParser.listFromJson(additivesTagsJson),
        labelsTags = HalalRulesParser.listFromJson(labelsTagsJson),
        analysisTags = HalalRulesParser.listFromJson(analysisTagsJson),
        allergensTags = HalalRulesParser.listFromJson(allergensTagsJson),
        tracesTags = HalalRulesParser.listFromJson(tracesTagsJson),
        ingredientsTags = HalalRulesParser.listFromJson(ingredientsTagsJson),
        categoriesTags = HalalRulesParser.listFromJson(categoriesTagsJson),
    )
    return Product(
        barcode = barcode,
        name = data.productName,
        brand = data.brands,
        imageUrl = data.imageUrl,
        quantity = quantity.orEmpty(),
        ingredientsText = data.ingredientsText,
        fromCache = fromCache,
        cachedAt = cachedAt,
        data = data,
    )
}
