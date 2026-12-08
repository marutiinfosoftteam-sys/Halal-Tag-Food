package com.marutiinfosoft.halalfoodchecker

import com.marutiinfosoft.halalfoodchecker.data.engine.ConfidenceLevel
import com.marutiinfosoft.halalfoodchecker.data.engine.EngineConfig
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalDecisionEngine
import com.marutiinfosoft.halalfoodchecker.data.engine.HalalRulesParser
import com.marutiinfosoft.halalfoodchecker.data.engine.Madhab
import com.marutiinfosoft.halalfoodchecker.data.engine.OverallVerdict
import com.marutiinfosoft.halalfoodchecker.data.engine.ProductData
import com.marutiinfosoft.halalfoodchecker.data.engine.Resolution
import com.marutiinfosoft.halalfoodchecker.data.engine.RuleStatus
import com.marutiinfosoft.halalfoodchecker.data.engine.SourceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HalalDecisionEngineTest {

    companion object {
        private val rulesFile = HalalRulesParser.parseRules(File("src/main/assets/halal_rules.json").readText())
        private val certifiers = HalalRulesParser.parseCertifiers(File("src/main/assets/halal_certifiers.json").readText())
        val engine = HalalDecisionEngine(rulesFile.rules, certifiers.certifiers.flatMap { it.offTags }.toSet())
    }

    private fun text(t: String, madhab: Madhab? = null, overrides: Map<String, RuleStatus> = emptyMap()) =
        engine.analyzeText(t, EngineConfig(madhab, overrides))

    private fun product(
        t: String,
        labels: List<String> = emptyList(),
        analysis: List<String> = emptyList(),
        additives: List<String> = emptyList(),
        categories: List<String> = emptyList(),
        traces: List<String> = emptyList(),
        madhab: Madhab? = null,
    ) = engine.analyze(
        ProductData(ingredientsText = t, labelsTags = labels, analysisTags = analysis, additivesTags = additives, categoriesTags = categories, tracesTags = traces),
        SourceType.BARCODE_API,
        EngineConfig(madhab),
    )

    // ------------------------------------------------------------------ data files

    @Test fun rulesFileCoversENumbersAndIngredients() {
        val rules = rulesFile.rules
        assertTrue("E-numbers", rules.count { it.code != null } >= 250)
        assertTrue("non-E ingredients", rules.count { it.code == null } >= 150)
        assertEquals(rules.size, rules.map { it.id }.toSet().size)
        assertNotNull(engine.ruleForCode("E100"))
        assertNotNull(engine.ruleForCode("E1521"))
        assertTrue(rules.all { it.aliases.isNotEmpty() || it.code != null })
        assertTrue(certifiers.certifiers.size >= 15)
        listOf("IFANCA", "HMC", "HFA", "JAKIM", "MUI", "ESMA", "SFDA", "ISWA").forEach { a ->
            assertTrue(a, certifiers.certifiers.any { it.acronym == a })
        }
        assertTrue(certifiers.certifiers.any { it.name.startsWith("Halal Control") })
    }

    // ------------------------------------------------------------------ Stage 5: word boundaries

    @Test fun wordBoundariesPreventFalseMatches() {
        // "ham" inside champignons/graham, "pig" inside pigment, "rum" inside "rumpsteak spice", "gin" inside "ginger".
        val r = text("Champignons, paprika pigment, graham flour, ginger, rumex, porcini mushrooms")
        assertEquals(OverallVerdict.HALAL, r.verdict)
        assertTrue(r.flaggedItems.none { it.status != RuleStatus.HALAL })
        assertEquals(OverallVerdict.HARAM, text("salt, ham, pepper").verdict)
    }

    @Test fun longestPhraseWins() {
        val r = text("Tomatoes, red wine vinegar, salt")
        assertEquals(listOf("vinegar"), r.allItems.filter { it.category.name == "FLAVORING" || it.category.name == "ALCOHOL" }.map { it.ruleId })
        assertEquals(OverallVerdict.MUSHBOOH, r.verdict)
    }

    // ------------------------------------------------------------------ Stage 4: negations and masks

    @Test fun negationsAreMasked() {
        assertEquals(OverallVerdict.HALAL, text("sugar, alcohol-free vanilla extract, cocoa butter").verdict)
        val gel = text("sugar, pork-free gelatin")
        assertTrue(gel.allItems.none { it.ruleId == "pork" })
        val g = gel.allItems.single { it.ruleId == "e441" }
        assertEquals(RuleStatus.MUSHBOOH, g.status)
        assertEquals(Resolution.DOUBT_MODIFIER, g.resolution)
        assertEquals(OverallVerdict.HALAL, text("water, sugar, ginger ale flavour, root beer extract, buttermilk, peanut butter").verdict)
        assertEquals(OverallVerdict.HALAL, text("Malzgetränk alkoholfrei: Wasser, Gerstenmalz, Hopfen").verdict)
        assertEquals(OverallVerdict.HALAL, text("cocoa mass, cane sugar, bourbon vanilla").verdict)
    }

    // ------------------------------------------------------------------ Stage 4/6: nested brackets

    @Test fun nestedParenthesesKeepTheirContext() {
        val r = text("Wheat flour, Emulsifier (E471 (vegetable origin)), salt")
        val e471 = r.allItems.single { it.code == "E471" }
        assertEquals(RuleStatus.HALAL, e471.status)
        assertEquals(Resolution.SAFE_MODIFIER, e471.resolution)
        assertTrue(e471.reason.startsWith("Verified safe/plant source"))
        assertEquals(OverallVerdict.HALAL, r.verdict)
        // A neighbour in the same bracket list must not lend its source to E471.
        val list = text("Emulsifiers (soya lecithin, E471), sugar")
        assertEquals(RuleStatus.MUSHBOOH, list.allItems.single { it.code == "E471" }.status)
        assertEquals(RuleStatus.HARAM, text("Emulsifier: E471 (from pork fat)").allItems.single { it.code == "E471" }.status)
    }

    // ------------------------------------------------------------------ Stage 3/6: vegan

    @Test fun veganResolvesAnimalDoubtsButNeverAlcohol() {
        val ok = product("oat flour, sugar, E471", analysis = listOf("en:vegan", "en:palm-oil-free"))
        assertEquals(OverallVerdict.HALAL, ok.verdict)
        assertEquals(Resolution.VEGAN, ok.allItems.single { it.code == "E471" }.resolution)
        assertEquals("Product is certified/tagged Vegan — plant-derived", ok.allItems.single { it.code == "E471" }.reason)

        val wine = product("sugar, marsala wine, cocoa", analysis = listOf("en:vegan"))
        assertEquals(OverallVerdict.HARAM, wine.verdict)
        val vanilla = product("sugar, vanilla extract", analysis = listOf("en:vegan"))
        assertEquals(OverallVerdict.MUSHBOOH, vanilla.verdict)
    }

    // ------------------------------------------------------------------ Stage 1: OCR repair

    @Test fun ocrTyposInENumbersAreRepaired() {
        val r = text("Sugar, E 471, colour E-120, E44l, thickener INS 422, E.330, E12O")
        val codes = r.allItems.mapNotNull { it.code }.toSet()
        assertTrue(codes.toString(), codes.containsAll(listOf("E471", "E120", "E441", "E422", "E330")))
        assertEquals(OverallVerdict.HARAM, r.verdict)
        assertEquals("e471", HalalDecisionEngine.repairCodes("e47l").trim())
        assertEquals("e471", HalalDecisionEngine.repairCodes("E47I".lowercase()).trim())
        assertEquals("e120", HalalDecisionEngine.repairCodes("e12o").trim())
        assertEquals("e322", HalalDecisionEngine.repairCodes("e322i").trim())
        assertEquals("e160a", HalalDecisionEngine.repairCodes("e160a").trim())
        // Not a code: too few real digits, or out of range.
        assertEquals("elio", HalalDecisionEngine.repairCodes("elio"))
        assertEquals("e 2024", HalalDecisionEngine.repairCodes("e 2024"))
    }

    @Test fun indianInsAndNumberedClasses() {
        val r = text("Wheat flour, edible vegetable oil, emulsifiers (471, 322(i)), raising agent (500(ii)), colour (150d), cocoa 120 g")
        val codes = r.allItems.mapNotNull { it.code }.toSet()
        assertTrue(codes.toString(), codes.containsAll(listOf("E471", "E322", "E500", "E150d")))
        assertFalse(codes.contains("E120"))
        assertEquals(OverallVerdict.MUSHBOOH, r.verdict)
    }

    // ------------------------------------------------------------------ Stage 5: languages

    @Test fun multiLanguagePorkGelatine() {
        listOf("Zucker, Schweinegelatine, Säuerungsmittel", "Sucre, gélatine de porc, arômes", "سكر، جيلاتين خنزير، ملح", "şeker, domuz jelatini").forEach {
            val r = text(it)
            assertEquals(it, OverallVerdict.HARAM, r.verdict)
            assertEquals(it, ConfidenceLevel.HIGH, r.confidence)
        }
        assertEquals(OverallVerdict.MUSHBOOH, text("Zucker, Gelatine (Rind)").verdict)
        assertEquals(OverallVerdict.MUSHBOOH, text("sugar, beef gelatine").verdict)
        assertEquals(OverallVerdict.HALAL, text("sugar, fish gelatine").verdict)
        assertEquals(OverallVerdict.HARAM, text("glucose syrup, sugar, gelatine").verdict)
    }

    // ------------------------------------------------------------------ Stage 2: traces

    @Test fun tracesAreWarningsOnly() {
        val r = text("Wheat, sugar. May contain traces of alcohol")
        assertEquals(OverallVerdict.HALAL, r.verdict)
        assertEquals(listOf("alcohol"), r.traceWarnings)
        val f = text("Rice flour, salt. Made in a facility that also processes pork and shellfish.\nKann Spuren von Gelatine enthalten.")
        assertEquals(OverallVerdict.HALAL, f.verdict)
        assertTrue(f.traceWarnings.isNotEmpty())
        val tags = product("sugar, cocoa", traces = listOf("en:milk", "en:nuts"))
        assertEquals(listOf("milk", "nuts"), tags.traceWarnings)
    }

    @Test fun noiseLinesAreIgnored() {
        val r = text("Ingredients: sugar, water\nNutrition facts per 100 g: Energy 1500 kJ / 360 kcal, fat 2 g\nStore in a cool dry place. Best before: see lid")
        assertEquals(OverallVerdict.HALAL, r.verdict)
        assertTrue(r.allItems.none { it.code != null })
    }

    // ------------------------------------------------------------------ Stage 7: madhab

    @Test fun madhabOverridesShrimp() {
        val t = "rice, shrimp, salt"
        assertEquals(OverallVerdict.MUSHBOOH, text(t, Madhab.HANAFI).verdict)
        assertEquals(OverallVerdict.HALAL, text(t, Madhab.SHAFII).verdict)
        assertEquals(OverallVerdict.HALAL, text(t).verdict)
        assertEquals(OverallVerdict.HARAM, text("rice, crab, salt", Madhab.JAFARI).verdict)
        assertEquals(Resolution.MADHAB, text(t, Madhab.HANAFI).allItems.single { it.ruleId == "shrimp" }.resolution)
    }

    @Test fun madhabOverridesCarmine() {
        assertEquals(OverallVerdict.HARAM, text("sugar, E120", Madhab.HANAFI).verdict)
        assertEquals(OverallVerdict.MUSHBOOH, text("sugar, E120", Madhab.MALIKI).verdict)
        assertEquals(OverallVerdict.MUSHBOOH, text("sugar, shellac", Madhab.HANAFI).verdict)
        assertEquals(OverallVerdict.HALAL, text("sugar, E904", Madhab.MALIKI).verdict)
    }

    // ------------------------------------------------------------------ Stage 7: user rules

    @Test fun userOverridesComeLast() {
        val t = "flour, emulsifier (E471), water"
        assertEquals(OverallVerdict.MUSHBOOH, text(t).verdict)
        val custom = text(t, overrides = mapOf("e471" to RuleStatus.HALAL))
        assertEquals(OverallVerdict.HALAL, custom.verdict)
        val item = custom.allItems.single { it.code == "E471" }
        assertEquals(Resolution.USER_OVERRIDE, item.resolution)
        assertEquals("Custom user rule", item.reason)
        // Beats the madhab override too.
        assertEquals(OverallVerdict.HARAM, text("rice, shrimp", Madhab.SHAFII, mapOf("shrimp" to RuleStatus.HARAM)).verdict)
        // But never hides an explicitly stated pork source.
        assertEquals(OverallVerdict.HARAM, text("E471 (pork)", overrides = mapOf("e471" to RuleStatus.HALAL)).verdict)
    }

    // ------------------------------------------------------------------ Stage 8: verdict

    @Test fun certifiedTagCannotOverrideHaramIngredient() {
        val r = product("pork, salt, spices", labels = listOf("en:halal"))
        assertEquals(OverallVerdict.HARAM, r.verdict)
        assertTrue(r.isCertifiedHalal)
        val ok = product("chicken, salt, E471", labels = listOf("en:halal-certified"))
        assertEquals(OverallVerdict.HALAL_CERTIFIED, ok.verdict)
        assertEquals(ConfidenceLevel.HIGH, ok.confidence)
        assertEquals(OverallVerdict.HALAL_CERTIFIED, product("chicken", labels = listOf("en:jakim")).verdict)
    }

    @Test fun insufficientData() {
        assertEquals(OverallVerdict.INSUFFICIENT_DATA, text("").verdict)
        assertEquals(OverallVerdict.INSUFFICIENT_DATA, product("", additives = listOf("en:e330")).verdict)
        assertEquals(OverallVerdict.HARAM, product("", additives = listOf("en:e120")).verdict)
        assertEquals(OverallVerdict.HARAM, product("", categories = listOf("en:beverages", "en:alcoholic-beverages", "en:wines")).verdict)
        assertEquals(OverallVerdict.HALAL, product("water, barley malt, hops", categories = listOf("en:beers", "en:non-alcoholic-beers")).verdict)
        assertEquals(ConfidenceLevel.LOW, text("").confidence)
    }

    @Test fun duplicatesKeepStrictestOccurrence() {
        val r = product("sugar, gelatine (beef), glucose, gelatine", additives = listOf("en:e441"))
        val gel = r.allItems.filter { it.ruleId == "e441" }
        assertEquals(1, gel.size)
        assertEquals(RuleStatus.HARAM, gel.single().status)
        // Flagged items are ordered Haram, Mushbooh, then resolved Halal.
        val mixed = text("pork, E471, E322 (sunflower), shrimp")
        val ranks = mixed.flaggedItems.map { it.status.rank }
        assertEquals(ranks.sortedDescending(), ranks)
    }

    @Test fun realProductsBehaveSensibly() {
        // Nutella (Open Food Facts text).
        val nutella = product(
            "Sugar, palm oil, hazelnuts 13%, skimmed milk powder 8.7%, fat-reduced cocoa 7.4%, emulsifier: lecithins (soya), vanillin.",
            additives = listOf("en:e322", "en:e322i"),
        )
        assertEquals(OverallVerdict.HALAL, nutella.verdict)
        // Haribo Goldbears (German).
        val haribo = product("Glukosesirup, Zucker, Gelatine, Dextrose, Säuerungsmittel: Citronensäure, Fruchtsaftkonzentrat, Überzugsmittel: Bienenwachs, Carnaubawachs", additives = listOf("en:e330", "en:e901", "en:e903"))
        assertEquals(OverallVerdict.HARAM, haribo.verdict)
        // Coca-Cola: natural flavourings are doubtful.
        val coke = product("Carbonated water, sugar, colour (caramel E150d), acid (phosphoric acid), natural flavourings including caffeine")
        assertEquals(OverallVerdict.MUSHBOOH, coke.verdict)
        assertNull(coke.allItems.firstOrNull { it.ruleId == "e120" })
    }

    /** Ingredient lists printed in each of the app's newer languages are analysed, not only English. */
    @Test fun everyAppLanguageDetectsPork() {
        val haram = mapOf(
            "ru" to "Сахар, свинина, соль",
            "ja" to "砂糖、豚肉、食塩",
            "zh" to "白砂糖，猪肉，食盐",
            "hi" to "चीनी, सूअर का मांस, नमक",
            "pt" to "Açúcar, carne de porco, sal",
            "nl" to "Suiker, varkensvlees, zout",
            "bn" to "চিনি, শূকরের মাংস, লবণ",
            "id" to "Gula, daging babi, garam",
            "ur" to "چینی، سور کا گوشت، نمک",
            "ms" to "Gula, daging babi, garam",
            "sw" to "Sukari, nyama ya nguruwe, chumvi",
            "sq" to "Sheqer, mish derri, kripë",
            "fa" to "شکر، گوشت خوک، نمک",
            "ha" to "Sukari, naman alade, gishiri",
        )
        haram.forEach { (lang, t) ->
            val r = text(t)
            assertEquals("$lang: $t", OverallVerdict.HARAM, r.verdict)
            val pork = r.allItems.first { it.ruleId == "pork" }
            assertTrue("$lang has a localized name", pork.displayName(lang) != pork.name)
        }
        listOf("Сахар, вода, соль", "砂糖、水、食塩", "Açúcar, água, sal", "Gula, air, garam").forEach {
            assertEquals(it, OverallVerdict.HALAL, text(it).verdict)
        }
        // "alcohol-free" is a negation, not an ingredient.
        listOf("Сок яблочный, без алкоголя", "Suco de maçã, sem álcool", "Sari apel, tanpa alkohol").forEach {
            assertEquals(it, OverallVerdict.HALAL, text(it).verdict)
        }
        assertEquals(OverallVerdict.HARAM, text("Сок, алкоголь, сахар").verdict)
    }

    @Test fun gelatineAndItsStatedSourceInEveryScript() {
        listOf("砂糖、ゼラチン、香料", "白砂糖，明胶", "Сахар, желатин", "चीनी, जिलेटिन", "চিনি, জেলাটিন", "Gula, gelatin", "شکر، ژلاتین",
            "چینی، جیلاٹن", "Sukari, jelatini", "Sheqer, xhelatinë", "Sukari, jelatin").forEach {
            assertEquals(it, OverallVerdict.HARAM, text(it).verdict)
        }
        assertEquals(OverallVerdict.HALAL, text("砂糖、魚ゼラチン").verdict)
        assertEquals(OverallVerdict.MUSHBOOH, text("砂糖、牛ゼラチン").verdict)
        assertEquals(OverallVerdict.MUSHBOOH, text("Сахар, желатин говяжий").verdict)
        assertEquals(OverallVerdict.HALAL, text("Gula, gelatin ikan").verdict)
        // E441 is gelatine on labels; the taxonomy's other meaning (a rapeseed oil) must not be read as gelatine.
        assertEquals(OverallVerdict.HALAL, text("Sucre, huile de colza superglycérinée hydrogénée").verdict)
        // Doubtful additives are named in the user's language.
        val e471 = text("Sugar, E471").allItems.first { it.code == "E471" }
        listOf("ja", "zh", "hi", "bn", "ur", "fa", "sw", "ha").forEach { assertTrue(it, e471.displayName(it) != e471.name) }
    }

    /** Haribo Croco 8691216018211 as Open Food Facts returns it: E428 tag plus "beef-gelatin" and its parents. */
    @Test fun statedHalalBeefGelatineIsNotOverruledByTagsOrParents() {
        val r = engine.analyze(
            ProductData(
                ingredientsText = "Sirop de glucose, sucre dextrose; gélatine bovine halal; acidifiant: acide citrique; " +
                    "concentrés de fruit et de plantes: carthame, patate douce, carotte, radis, cassis, hibiscus, citron pomme, " +
                    "spiruline, arômes, agents d'enrobage: cire d'abeille blanche et jaune, cire de carnauba; sirop de sucre inverti.",
                labelsTags = listOf("en:halal"),
                analysisTags = listOf("en:palm-oil-free", "en:non-vegan", "en:non-vegetarian"),
                additivesTags = listOf("en:e330", "en:e428", "en:e901", "en:e903"),
                ingredientsTags = listOf("en:glucose-syrup", "en:beef-gelatin", "en:animal", "en:beef", "en:e428", "en:acid", "en:e903", "en:e330", "en:e901"),
            ),
            SourceType.BARCODE_API,
        )
        assertEquals(OverallVerdict.HALAL_CERTIFIED, r.verdict)
        assertEquals(ConfidenceLevel.HIGH, r.confidence)
        assertNull("no context-free E441 from the E428 tag", r.allItems.firstOrNull { it.ruleId == "e441" })
        assertNull("'beef' is only a parent tag of beef-gelatin", r.allItems.firstOrNull { it.ruleId == "beef" })
        assertEquals(RuleStatus.HALAL, r.allItems.first { it.ruleId == "beef_gelatin" }.status)

        // Without "halal" the stated beef source is doubtful, not Haram (the E428 tag adds nothing new).
        assertEquals(OverallVerdict.MUSHBOOH, product("sucre, gélatine bovine", additives = listOf("en:e428")).verdict)
        // A bare gelatine tag with no stated source keeps the strict default.
        assertEquals(OverallVerdict.HARAM, product("sucre, sirop de glucose", additives = listOf("en:e428")).verdict)
        // A stated pork source stays Haram even with a halal label.
        assertEquals(OverallVerdict.HARAM, product("sucre, gélatine de porc", labels = listOf("en:halal"), additives = listOf("en:e428")).verdict)
    }

    @Test fun alcoholAndVinegar() {
        assertEquals(OverallVerdict.HARAM, text("grape juice, wine, sugar").verdict)
        assertEquals(OverallVerdict.HARAM, text("cream, rum, sugar").verdict)
        assertEquals(OverallVerdict.HARAM, text("Sahne, Zucker, Rum").verdict)
        assertEquals(OverallVerdict.HALAL, text("tomatoes, wine vinegar, salt", Madhab.HANAFI).verdict)
        assertEquals(OverallVerdict.MUSHBOOH, text("tomatoes, vinaigre d'alcool, salt").verdict)
        assertEquals(OverallVerdict.HALAL, text("sorbitol, maltitol, sugar alcohols").verdict)
    }
}
