package com.marutiinfosoft.halalfoodchecker.data

import com.marutiinfosoft.halalfoodchecker.data.engine.EngineConfig
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalAnalysisResult
import com.marutiinfosoft.halalfoodchecker.data.engine.Madhab
import com.marutiinfosoft.halalfoodchecker.data.engine.ProductData
import com.marutiinfosoft.halalfoodchecker.data.engine.RuleStatus
import com.marutiinfosoft.halalfoodchecker.data.engine.SourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Runs the decision engine with the user's school, criteria choices and own rules. */
class HalalAnalysisUseCase(private val rules: HalalRulesStore) {

    suspend fun analyze(data: ProductData, source: SourceType, config: EngineConfig): HalalAnalysisResult =
        withContext(Dispatchers.Default) {
            val attribution = if (source == SourceType.OCR) null else HalalAnalysisResult.OFF_ATTRIBUTION
            rules.engine().analyze(data, source, config, attribution)
        }

    suspend fun analyzeText(text: String, config: EngineConfig): HalalAnalysisResult =
        analyze(ProductData(ingredientsText = text), SourceType.OCR, config)

    companion object {
        /** Rules governed by the three onboarding criteria (vinegar, enzymes, alcohol-based vanilla). */
        val CRITERIA_RULES: Map<CriteriaIngredient, List<String>> = mapOf(
            CriteriaIngredient.VINEGAR to listOf("vinegar"),
            CriteriaIngredient.ENZYME to listOf(
                "rennet", "enzymes", "cheese", "whey", "pepsin", "trypsin", "lipase", "transglutaminase",
                "protease", "phospholipase", "catalase", "animal_rennet_cheese",
            ),
            CriteriaIngredient.VANILLA to listOf("vanilla_extract"),
        )

        /**
         * Builds the engine configuration. Criteria answers other than "Mushbooh" (the default) act as user
         * rules for the matching ingredients; rules the user set individually take precedence.
         */
        fun config(
            madhab: Madhab?,
            criteria: Map<CriteriaIngredient, HalalStatus>,
            overrides: Map<String, RuleStatus>,
        ): EngineConfig {
            val fromCriteria = buildMap {
                criteria.forEach { (item, status) ->
                    if (status == HalalStatus.MUSHBOOH) return@forEach
                    val ruleStatus = status.toRuleStatus() ?: return@forEach
                    CRITERIA_RULES[item]?.forEach { put(it, ruleStatus) }
                }
            }
            return EngineConfig(madhab, fromCriteria + overrides)
        }
    }
}
