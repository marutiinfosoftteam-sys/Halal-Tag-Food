package com.marutiinfosoft.halalfoodchecker.data.engine

import java.text.Normalizer
import java.util.Locale

/**
 * Pure-Kotlin Halal decision engine (no Android dependencies, fully unit-testable).
 *
 * Pipeline:
 *  1. Normalise (NFKC, lower case, punctuation), repair OCR mistakes in E-numbers, drop label noise.
 *  2. Isolate "may contain / traces of" statements: they become warnings and never change the verdict.
 *  3. Product flags: certified Halal, vegan, vegetarian (from Open Food Facts labels / analysis tags).
 *  4. Mask phrases that look like problems but are not ("cocoa butter", "alcohol-free", "root beer").
 *  5. Longest-first, word-boundary matching of every rule alias and E-number; one item per rule.
 *  6. Context (same clause, +-5 words): Haram source, doubtful source, safe source, vegan product.
 *  7. School (madhab) overrides, then the user's own rules.
 *  8. Overall verdict and confidence.
 */
class HalalDecisionEngine(
    rules: List<HalalRule>,
    /** Open Food Facts label tags of known certification bodies (in addition to any "halal" label). */
    private val certifierTags: Set<String> = emptySet(),
) {
    val rules: List<HalalRule> = rules
    private val byId: Map<String, HalalRule> = rules.associateBy { it.id }
    private val byCode: Map<String, HalalRule> = rules.filter { it.code != null }.associateBy { it.code!!.uppercase(Locale.ROOT) }

    private class AliasEntry(val tokens: List<String>, val rule: HalalRule)
    private class Modifier(val tokens: List<String>, val text: String)
    private class RuleModifiers(val haram: List<Modifier>, val doubt: List<Modifier>, val safe: List<Modifier>)

    /** First token to every alias starting with it, longest first. */
    private val aliasIndex: Map<String, List<AliasEntry>>
    private val modifiers = HashMap<String, RuleModifiers>()

    init {
        val index = HashMap<String, MutableList<AliasEntry>>()
        for (rule in rules) {
            val names = rule.aliases.values.flatten() + listOfNotNull(rule.code) + rule.canonicalName.takeIf { rule.code == null }.let { listOfNotNull(it) }
            for (name in names.toSet()) {
                val tokens = tokenize(mask(normalizeBasic(name))).map { it.text }
                if (tokens.isEmpty()) continue
                index.getOrPut(tokens[0]) { mutableListOf() }.add(AliasEntry(tokens, rule))
            }
            fun mods(list: List<String>) = list.mapNotNull { m ->
                val t = tokenize(mask(normalizeBasic(m))).map { it.text }
                if (t.isEmpty()) null else Modifier(t, m)
            }
            modifiers[rule.id] = RuleModifiers(mods(rule.haramModifiers), mods(rule.doubtModifiers), mods(rule.safeModifiers))
        }
        aliasIndex = index.mapValues { (_, v) -> v.sortedByDescending { it.tokens.size } }
    }

    fun rule(id: String): HalalRule? = byId[id]
    fun ruleForCode(code: String): HalalRule? = findCode(code)

    // =====================================================================================
    // Public API
    // =====================================================================================

    fun analyzeText(text: String, config: EngineConfig = EngineConfig(), sourceType: SourceType = SourceType.OCR) =
        analyze(ProductData(ingredientsText = text), sourceType, config)

    fun analyze(product: ProductData, sourceType: SourceType, config: EngineConfig = EngineConfig(), attribution: String? = null): HalalAnalysisResult {
        // ---- Stage 1: normalisation, OCR repair and noise removal
        var text = normalizeBasic(product.ingredientsText)
        text = stripNoise(text)
        text = repairCodes(text)
        text = expandNumberedClasses(text)

        // ---- Stage 2: trace statements
        val traceWarnings = LinkedHashSet<String>()
        text = isolateTraces(text, traceWarnings)
        product.tracesTags.forEach { tag -> tagLabel(tag)?.let { traceWarnings += it } }

        // ---- Stage 3: product-level flags
        val labels = (product.labelsTags + product.analysisTags).map { it.lowercase(Locale.ROOT) }.toSet()
        val certified = labels.any { isHalalLabel(it) || it in certifierTags }
        val vegan = "en:vegan" in labels && "en:non-vegan" !in labels
        val vegetarian = vegan || ("en:vegetarian" in labels && "en:non-vegetarian" !in labels)

        // ---- Stage 4: false-positive masking, then tokenisation with clause structure
        text = mask(text)
        val tokens = tokenize(text)
        val hasIngredientData = tokens.count { t -> t.text.any { it.isLetter() } } >= 2

        // ---- Stage 5: matching
        val found = ArrayList<AnalysisItem>()
        var i = 0
        while (i < tokens.size) {
            val match = matchAt(text, tokens, i)
            if (match == null) { i++; continue }
            val (entry, length) = match
            val matched = text.substring(tokens[i].start, tokens[i + length - 1].end)
            // ---- Stage 6 + 7 for this occurrence
            found += resolve(entry.rule, text, tokens, i, i + length - 1, matched, vegan, vegetarian, config)
            i += length
        }

        // Additive codes from Open Food Facts that are not written in the text.
        // A code is skipped when the text already names the substance more precisely: "gélatine bovine halal"
        // settles the source, so the bare E428/E441 tag must not add a second, context-free gelatine verdict.
        product.additivesTags.forEach { tag ->
            val rule = findCode(tag) ?: return@forEach
            val specific = SPECIFIC_FORMS[rule.id].orEmpty()
            if (found.none { it.ruleId == rule.id || it.ruleId in specific }) found += resolve(rule, "", emptyList(), -1, -1, "", vegan, vegetarian, config)
        }
        // Open Food Facts ingredient taxonomy (English ids such as "en:pork-gelatin"): catches ingredients
        // written in languages or scripts the alias lists do not cover. Parent tags are skipped.
        ingredientTagRules(product.ingredientsTags).forEach { rule ->
            if (found.none { it.ruleId == rule.id }) found += resolve(rule, "", emptyList(), -1, -1, "", vegan, vegetarian, config)
        }
        // Product categories (wines, beers, hams...) settle the status even without an ingredient list.
        categoryItems(product.categoriesTags, config).forEach { item -> if (found.none { it.ruleId == item.ruleId }) found += item }

        // One item per rule: keep the strictest occurrence.
        val items = found.groupBy { it.ruleId }.values.map { group -> group.maxWith(compareBy<AnalysisItem> { it.status.rank }.thenBy { it.foundInText }) }
            .sortedWith(compareByDescending<AnalysisItem> { it.status.rank }.thenBy { it.resolution == Resolution.DEFAULT })

        // ---- Stage 8: verdict
        val haram = items.any { it.status == RuleStatus.HARAM }
        val doubtful = items.any { it.status == RuleStatus.MUSHBOOH }
        val anyData = hasIngredientData || product.additivesTags.isNotEmpty() || items.isNotEmpty()
        val verdict = when {
            haram -> OverallVerdict.HARAM
            certified -> OverallVerdict.HALAL_CERTIFIED
            doubtful -> OverallVerdict.MUSHBOOH
            !hasIngredientData -> OverallVerdict.INSUFFICIENT_DATA
            else -> OverallVerdict.HALAL
        }
        val confidence = when (verdict) {
            OverallVerdict.HARAM -> if (items.any { it.status == RuleStatus.HARAM && (it.foundInText || it.resolution == Resolution.PRODUCT_CATEGORY) }) ConfidenceLevel.HIGH else ConfidenceLevel.MEDIUM
            OverallVerdict.HALAL_CERTIFIED -> ConfidenceLevel.HIGH
            OverallVerdict.MUSHBOOH -> ConfidenceLevel.MEDIUM
            OverallVerdict.HALAL -> when {
                tokens.size < 3 -> ConfidenceLevel.LOW
                sourceType == SourceType.OCR -> ConfidenceLevel.MEDIUM
                vegan || vegetarian -> ConfidenceLevel.HIGH
                else -> ConfidenceLevel.MEDIUM
            }
            OverallVerdict.INSUFFICIENT_DATA -> ConfidenceLevel.LOW
        }
        return HalalAnalysisResult(
            verdict = if (!anyData && !certified) OverallVerdict.INSUFFICIENT_DATA else verdict,
            confidence = confidence,
            productName = product.productName,
            brands = product.brands,
            imageUrl = product.imageUrl,
            sourceType = sourceType,
            flaggedItems = items.filter { it.status != RuleStatus.HALAL || it.resolution != Resolution.DEFAULT },
            allItems = items,
            traceWarnings = traceWarnings.toList(),
            appliedMadhab = config.madhab,
            isCertifiedHalal = certified,
            isVegan = vegan,
            isVegetarian = vegetarian,
            hasIngredientData = hasIngredientData,
            attributionText = attribution,
        )
    }

    // =====================================================================================
    // Stage 6 + 7: context and overrides for one occurrence
    // =====================================================================================

    private fun resolve(
        rule: HalalRule,
        text: String,
        tokens: List<Token>,
        first: Int,
        last: Int,
        matched: String,
        vegan: Boolean,
        vegetarian: Boolean,
        config: EngineConfig,
    ): AnalysisItem {
        val mods = modifiers.getValue(rule.id)
        val context = if (first >= 0) contextTokens(text, tokens, first, last) else emptyList()
        var status = rule.defaultStatus
        var resolution = Resolution.DEFAULT
        var reason = rule.explanation.ifBlank { defaultReason(rule) }
        var code = ReasonCode.EXPLANATION
        var arg = ""

        val haramHit = findModifier(context, mods.haram)
        val doubtHit = if (haramHit == null) findModifier(context, mods.doubt) else null
        val safeHit = if (haramHit == null && doubtHit == null) findModifier(context, mods.safe) else null
        when {
            haramHit != null -> {
                status = RuleStatus.HARAM; resolution = Resolution.HARAM_MODIFIER
                reason = "Explicit haram source detected: $haramHit"
                code = ReasonCode.HARAM_SOURCE; arg = haramHit
            }
            doubtHit != null -> {
                status = RuleStatus.MUSHBOOH; resolution = Resolution.DOUBT_MODIFIER
                reason = "Source stated: $doubtHit. Halal only if the animal was slaughtered according to Islamic rules."
                code = ReasonCode.DOUBT_SOURCE; arg = doubtHit
            }
            safeHit != null -> {
                status = RuleStatus.HALAL; resolution = Resolution.SAFE_MODIFIER
                reason = "Verified safe/plant source: $safeHit"
                code = ReasonCode.SAFE_SOURCE; arg = safeHit
            }
            rule.defaultStatus == RuleStatus.MUSHBOOH && rule.veganResolvesToHalal && vegan -> {
                status = RuleStatus.HALAL; resolution = Resolution.VEGAN
                reason = "Product is certified/tagged Vegan — plant-derived"
                code = ReasonCode.VEGAN
            }
            rule.defaultStatus == RuleStatus.MUSHBOOH && rule.veganResolvesToHalal && vegetarian && rule.category != RuleCategory.MEAT -> {
                status = RuleStatus.HALAL; resolution = Resolution.VEGAN
                reason = "Product is tagged Vegetarian — not from slaughtered animals"
                code = ReasonCode.VEGETARIAN
            }
        }

        // Stage 7a: school-specific ruling, unless the context already settled the source.
        if (resolution == Resolution.DEFAULT && config.madhab != null) {
            rule.madhabOverrides[config.madhab]?.let { m ->
                if (m != status) {
                    status = m; resolution = Resolution.MADHAB
                    reason = "${madhabName(config.madhab)} school: ${statusWord(m)}. ${rule.explanation}".trim()
                    code = ReasonCode.MADHAB; arg = config.madhab.name
                }
            }
        }
        // Stage 7b: the user's own rule always comes last (but cannot hide an explicitly stated pork/alcohol source).
        config.userOverrides[rule.id]?.let { custom ->
            if (resolution != Resolution.HARAM_MODIFIER) {
                status = custom; resolution = Resolution.USER_OVERRIDE
                reason = "Custom user rule"
                code = ReasonCode.USER_RULE
            }
        }

        return AnalysisItem(
            reasonCode = code,
            reasonArg = arg,
            explanationKey = rule.explanationKey,
            names = rule.names,
            ruleId = rule.id,
            code = rule.code,
            name = rule.canonicalName,
            category = rule.category,
            status = status,
            defaultStatus = rule.defaultStatus,
            resolution = resolution,
            reason = reason,
            matchedText = matched,
            explanation = rule.explanation,
            foundInText = first >= 0,
        )
    }

    private fun defaultReason(rule: HalalRule) = when (rule.defaultStatus) {
        RuleStatus.HARAM -> "Not permissible."
        RuleStatus.MUSHBOOH -> "Doubtful: the source is not stated."
        RuleStatus.HALAL -> "Permissible."
    }

    private fun statusWord(s: RuleStatus) = when (s) {
        RuleStatus.HALAL -> "Halal"
        RuleStatus.MUSHBOOH -> "Mushbooh (doubtful)"
        RuleStatus.HARAM -> "Haram"
    }

    private fun madhabName(m: Madhab) = when (m) {
        Madhab.HANAFI -> "Hanafi"
        Madhab.SHAFII -> "Shafi'i"
        Madhab.MALIKI -> "Maliki"
        Madhab.HANBALI -> "Hanbali"
        Madhab.JAFARI -> "Ja'fari"
    }

    private fun findModifier(context: List<String>, list: List<Modifier>): String? {
        if (context.isEmpty()) return null
        for (m in list) {
            val n = m.tokens.size
            for (s in 0..context.size - n) {
                if ((0 until n).all { context[s + it] == m.tokens[it] }) return m.text
            }
        }
        return null
    }

    // =====================================================================================
    // Stage 5: matching
    // =====================================================================================

    private fun matchAt(text: String, tokens: List<Token>, i: Int): Pair<AliasEntry, Int>? {
        val word = tokens[i].text
        aliasIndex[word]?.forEach { entry ->
            val n = entry.tokens.size
            if (i + n > tokens.size) return@forEach
            var ok = true
            for (k in 1 until n) {
                if (tokens[i + k].text != entry.tokens[k] || !joinable(text, tokens[i + k - 1], tokens[i + k])) { ok = false; break }
            }
            if (ok) return (if (entry.rule.code in SAME_AS) AliasEntry(entry.tokens, sameAs(entry.rule)) else entry) to n
        }
        // E-number written in the text but missing a letter variant in the table ("e472" -> E472a...).
        if (CODE_TOKEN.matches(word)) findCode(word)?.let { return AliasEntry(listOf(word), it) to 1 }
        return null
    }

    /** Two tokens belong to one phrase if only spaces, hyphens, apostrophes, "&" or "/" separate them. */
    private fun joinable(text: String, a: Token, b: Token): Boolean {
        val gap = text.substring(a.end, b.start)
        if (gap.isEmpty()) return true
        if (gap.length > 4) return false
        if (gap.all { it == ' ' || it == '-' || it == '\'' || it == '&' || it == '/' }) return true
        // "propane-1,2-diol"
        return gap == "," && a.text.last().isDigit() && b.text.first().isDigit()
    }

    /** "en:e322i", "E 160a", "e471" to the rule of that additive. */
    private fun findCode(raw: String): HalalRule? = findCodeRaw(raw)?.let { sameAs(it) }

    /** Codes that name the same substance as another code (E428 is an old number for gelatine, E441). */
    private fun sameAs(rule: HalalRule): HalalRule = SAME_AS[rule.code]?.let { byCode[it] } ?: rule

    private fun findCodeRaw(raw: String): HalalRule? {
        val m = CODE_IN_TAG.find(raw.lowercase(Locale.ROOT)) ?: return null
        val digits = m.groupValues[1]
        val letter = m.groupValues[2]
        if (letter.isNotEmpty()) byCode["E$digits${letter.uppercase(Locale.ROOT)}"]?.let { return it }
        byCode["E$digits"]?.let { return it }
        // Table has only letter variants (E472a-f): any of them carries the same ruling.
        return byCode.entries.firstOrNull { (k, _) -> k.length == digits.length + 2 && k.startsWith("E$digits") }?.value
    }

    private fun ingredientTagRules(tags: List<String>): List<HalalRule> {
        val bodies = tags.map { it.substringAfter(':') }.filter { it.isNotBlank() && !CODE_TOKEN.matches(it) }.distinct()
        val ruleOf = bodies.associateWith { body ->
            val t = normalizeBasic(body.replace('-', ' '))
            val tokens = tokenize(t)
            if (tokens.isEmpty()) null
            else matchAt(t, tokens, 0)?.let { match -> match.first.rule.takeIf { match.second == tokens.size } }
        }
        // Open Food Facts also lists the parents of an ingredient: "beef-gelatin" comes with "gelatin", "beef" and
        // "animal". A parent is skipped when a more specific tag containing it ("beef-gelatin") has its own rule.
        fun isPartOf(part: String, whole: String) =
            whole != part && (whole.startsWith("$part-") || whole.endsWith("-$part") || whole.contains("-$part-"))
        return bodies.filter { b -> bodies.none { other -> isPartOf(b, other) && ruleOf[other] != null } }
            .mapNotNull { ruleOf[it] }
            .distinctBy { it.id }
    }

    private fun categoryItems(categories: List<String>, config: EngineConfig): List<AnalysisItem> {
        if (categories.isEmpty()) return emptyList()
        val c = categories.map { it.lowercase(Locale.ROOT) }.toSet()
        val nonAlcoholic = c.any { "non-alcoholic" in it || "alcohol-free" in it || "low-alcohol" in it || "dealcoholised" in it || "dealcoholized" in it }
        val out = ArrayList<AnalysisItem>()
        fun add(ruleId: String, categoryKey: String, why: String) {
            val rule = byId[ruleId] ?: return
            var status = rule.defaultStatus
            var resolution = Resolution.PRODUCT_CATEGORY
            var reason = why
            var code = ReasonCode.CATEGORY
            config.userOverrides[rule.id]?.let { status = it; resolution = Resolution.USER_OVERRIDE; reason = "Custom user rule"; code = ReasonCode.USER_RULE }
            out += AnalysisItem(
                rule.id, rule.code, rule.canonicalName, rule.category, status, rule.defaultStatus, resolution, reason, "", rule.explanation, false,
                reasonCode = code, reasonArg = categoryKey, explanationKey = rule.explanationKey, names = rule.names,
            )
        }
        if (!nonAlcoholic) {
            when {
                c.any { it in WINE_CATEGORIES } -> add("wine", "wine", "Product category: wine")
                c.any { it in BEER_CATEGORIES } -> add("beer", "beer", "Product category: beer")
                c.any { it in SPIRIT_CATEGORIES || it == "en:alcoholic-beverages" } -> add("alcohol", "alcohol", "Product category: alcoholic beverage")
            }
        }
        if (c.any { it in PORK_CATEGORIES }) add("pork", "pork", "Product category: pork product")
        else if (c.any { it in MEAT_CATEGORIES }) add("meat", "meat", "Product category: meat product")
        return out
    }

    // =====================================================================================
    // Stage 4/6: tokens and clause context
    // =====================================================================================

    private data class Token(val text: String, val start: Int, val end: Int)

    private fun tokenize(text: String): List<Token> {
        val out = ArrayList<Token>()
        var i = 0
        while (i < text.length) {
            if (isCjk(text[i])) {
                // Chinese and Japanese have no spaces: every character is a token, so "豚肉" matches inside "豚肉エキス".
                out += Token(text.substring(i, i + 1), i, i + 1)
                i++
            } else if (isWordChar(text[i])) {
                val s = i
                while (i < text.length && isWordChar(text[i]) && !isCjk(text[i])) i++
                out += Token(text.substring(s, i), s, i)
            } else i++
        }
        return out
    }

    private fun isWordChar(c: Char): Boolean {
        if (Character.isLetterOrDigit(c)) return true
        val type = Character.getType(c)
        // Vowel signs and viramas of Hindi, Bengali, Urdu... are marks, not letters.
        return type == Character.NON_SPACING_MARK.toInt() || type == Character.COMBINING_SPACING_MARK.toInt()
    }

    private fun isCjk(c: Char): Boolean {
        val block = Character.UnicodeBlock.of(c)
        return block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS ||
            block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A ||
            block == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS ||
            block == Character.UnicodeBlock.HIRAGANA ||
            block == Character.UnicodeBlock.KATAKANA ||
            block == Character.UnicodeBlock.KATAKANA_PHONETIC_EXTENSIONS
    }

    /**
     * Words in the same clause as the match (at most 5 on each side). A clause ends at a comma, semicolon,
     * full stop or line break at the same bracket level; nested brackets belong to the clause
     * ("Emulsifier (E471 (vegetable origin))"). When the match fills a whole bracket, the clause around the
     * bracket is used as well ("vegetable emulsifier (E471)").
     */
    private fun contextTokens(text: String, tokens: List<Token>, first: Int, last: Int): List<String> {
        var lo = leftBound(text, tokens[first].start)
        var hi = rightBound(text, tokens[last].end)
        while (lo.second == '(' && hi.second == ')') {
            val outerLo = leftBound(text, lo.first - 1)
            val outerHi = rightBound(text, hi.first + 1)
            lo = outerLo; hi = outerHi
        }
        val left = tokens.subList(0, first).filter { it.start >= lo.first }.takeLast(5).map { it.text }
        val right = tokens.subList(last + 1, tokens.size).filter { it.end <= hi.first }.take(5).map { it.text }
        return left + listOf(SPAN_BREAK) + right
    }

    /** Position just after the clause boundary left of [pos] and the boundary character (null = start of text). */
    private fun leftBound(text: String, pos: Int): Pair<Int, Char?> {
        var level = 0
        var p = pos - 1
        while (p >= 0) {
            val c = text[p]
            when {
                c == ')' -> level++
                c == '(' -> if (level == 0) return (p + 1) to '(' else level--
                level == 0 && isSeparator(text, p) -> return (p + 1) to c
            }
            p--
        }
        return 0 to null
    }

    /** Position of the clause boundary right of [pos] and the boundary character (null = end of text). */
    private fun rightBound(text: String, pos: Int): Pair<Int, Char?> {
        var level = 0
        var p = pos
        while (p < text.length) {
            val c = text[p]
            when {
                c == '(' -> level++
                c == ')' -> if (level == 0) return p to ')' else level--
                level == 0 && isSeparator(text, p) -> return p to c
            }
            p++
        }
        return text.length to null
    }

    private fun isSeparator(text: String, p: Int): Boolean = when (text[p]) {
        ',', '.' -> !(p > 0 && p + 1 < text.length && text[p - 1].isDigit() && text[p + 1].isDigit())
        ';', '\n', '•', '·', '|', '،', '؛' -> true
        else -> false
    }

    companion object {
        private const val SPAN_BREAK = "\u0000"
        private val SAME_AS = mapOf("E428" to "E441")

        /** Rules naming a substance more precisely than an additive code (gelatine of a stated source). */
        private val SPECIFIC_FORMS = mapOf("e441" to setOf("pork_gelatin", "beef_gelatin", "fish_gelatin"))
        private val CODE_TOKEN = Regex("""e\d{3,4}[a-z]?""")
        private val CODE_IN_TAG = Regex("""(?:^|[^a-z])e(\d{3,4})([a-z]?)""")

        /** Persian/Urdu letter forms, applied to text and to every pattern that contains Arabic script. */
        private fun foldLetters(s: String) = s.replace('ي', 'ی').replace('ى', 'ی').replace('ك', 'ک')

        private val NOISE = Regex(
            foldLetters(
                """(?i)(nutrition(al)? (facts|information|values|declaration)|typical values|energy|energie|énergie|\bkcal\b|\bkj\b|best before|best-before|use by|store in a cool|keep in a cool|store in a dry|à conserver|a conserver|mindestens haltbar|kühl und trocken|valeurs nutritionnelles|nährwert|per 100 ?(g|ml)|pour 100 ?(g|ml)|القيمة الغذائية|القيم الغذائية|يحفظ في مكان|تاريخ الانتهاء|""" +
                    """пищевая ценность|энергетическая ценность|ккал|хранить при|informação nutricional|valor energético|conservar em|voedingswaarde|bewaren|informasi nilai gizi|simpan di|maklumat pemakanan|栄養成分表示|賞味期限|保存方法|营养成分表|保质期|贮存条件|पोषण तथ्य|पोषण सूचना|ارزش غذایی|غذائی معلومات|thamani ya lishe|vlerat ushqyese)""",
            ),
        )

        /** "E 471", "E-471", "E.471", "INS 471", "E47l", "E12O", "E44l" -> "e471", "e120", "e441". */
        private val OCR_CODE = Regex("""(?<![\p{L}\p{N}])(e|ins)[\s.\-]{0,2}([0-9lio|]{3,4})([a-z]?)(?![\p{L}\p{N}])""")

        /** "Emulsifiers (471, 322(i))", "Colour (150d)": numbers after an additive class (Indian/Asian labels). */
        private val CLASS_WITH_NUMBERS = Regex(
            """(emulsifi\w*|stabili[sz]\w*|thicken\w*|colou?rs?|colou?ring\w*|preservatives?|antioxidants?|acidity regulat\w*|acidulants?|acids?|raising agents?|leavening agents?|flavou?r enhanc\w*|sweeten\w*|humectants?|gelling agents?|firming agents?|anti ?-?caking agents?|glazing agents?|improvers?)([^()\n]{0,30})\(((?:[^()]|\([^()]*\)){1,80})\)""",
        )
        private val BARE_NUMBER = Regex("""(?<![\d.\p{L}])(\d{3,4})(?:\(?([a-g])\)?(?![\p{L}])|\((?:i{1,3}|iv|v|vi)\))?(?![\d.%])""")

        private val TRACE = Regex(
            foldLetters(
                """(may (also )?contain|can contain|contains? traces? of|traces? of|made in a (factory|facility|plant)|produced in a (factory|facility|plant)|manufactured (in|on) (a )?(factory|facility|plant|equipment|premises)|processed (on|in) (shared )?(equipment|a facility|a factory)|packed in a (factory|facility)|kann spuren( von)?|spuren von|peut contenir( des traces)?|traces éventuelles|traces eventuelles|puede contener( trazas)?|può contenere|eser miktarda|iz miktarda|قد يحتوي على آثار|قد يحتوي على|قد تحتوي على|""" +
                    """может содержать( следы)?|pode conter( vestígios)?|kan sporen( van)?( bevatten)?|(dapat|mungkin|bisa) mengandung|boleh mengandungi|mungkin mengandungi|可能含有|含む場合があります|mund të përmbajë|inaweza kuwa na|ممکن است حاوی|ہو سکتا ہے)""",
            ),
        )

        /** Phrase to replacement; replacements are joined words that match no rule (or a better one). */
        private val MASKS: List<Pair<Regex, String>> = listOf(
            "(cocoa|cacao|kakao|shea|karite|peanut|almond|cashew|nut|apple|seed)[ -]?butter" to " safebutter ",
            "beurre de (cacao|karité)|manteca de cacao|burro di cacao|kakaobutter" to " safebutter ",
            "buttermilk" to " buttermilk ",
            "butterscotch" to " butterscotch ",
            "graham (flour|crackers?)" to " grahamflour ",
            "(champagne|sherry|wine|rice wine|red wine|white wine|cider|malt|spirit|alcohol|brandy|distilled) vinegar" to " vinegar ",
            "ginger[ -]?ale|ginger[ -]?beer|root[ -]?beer|birch[ -]?beer|wine[ -]?gums?" to " softdrink ",
            "cream of tartar|crème de tartre" to " creamoftartar ",
            "bourbon[ -]?vanill[ae]|vanill[ae][ -]?bourbon|bourbon[ -]vainilla|vainilla[ -]bourbon" to " vanilla bean ",
            "sugar[ -]alcohols?|polyols?|cetyl alcohol|stearyl alcohol|cetearyl alcohol" to " sugaralcohol ",
            "(alcohol|alkohol|alcool|alkol)[ -]?(free|frei|libre)|non[ -]?alcoholic|no alcohol|without alcohol|free from alcohol|(?<!\\d)0[.,]0 ?% ?(alcohol|vol|alc)?|alkoholfrei\\w*|sans alcool|sin alcohol|senza alcool|analcolic[ao]|alkolsüz|خال(ي)? من الكحول|بدون كحول" to " alcoholfree ",
            "(pork|porc|schwein|cerdo|maiale|domuz)[ -]?(free|frei)|no pork|without pork|sans porc|sin cerdo|ohne schwein\\w*|domuz içermez|خال(ي)? من الخنزير|بدون خنزير" to " porkfree ",
            "(gelatine?|gélatine|gelatina)[ -]?(free|frei)|without gelatine?|no gelatine?|sans gélatine|ohne gelatine|sin gelatina|senza gelatina|jelatinsiz|بدون جيلاتين|خال(ي)? من الجيلاتين" to " gelatinfree ",
            "(meat|fleisch|viande)[ -]?(free|frei|less)|meatless|vegan (bacon|meat|sausage|burger)|imitation bacon|bacon[ -]flavou?red (bits|chips) \\(vegan\\)|plant[ -]based (meat|burger|sausage)|soy(a)? meat" to " meatfree ",
            "безалкогольн\\w*|без алкоголя|sem álcool|sem alcool|alcoholvrij|alcoholvrije|(tanpa|bebas) alkohol|tanpa alkohol|无酒精|不含酒精|ノンアルコール|アルコールフリー|بدون الکل|الکل نہیں|अल्कोहल मुक्त|शराब रहित|bila pombe|pa alkool" to " alcoholfree ",
            "без свинины|sem porco|varkensvrij|(tanpa|bebas) babi|不含猪肉|豚肉不使用|بدون گوشت خوک|سور کے بغیر|सूअर रहित|bila nguruwe|pa mish derri" to " porkfree ",
            "brewer'?s yeast|beer yeast|levure de bi[eè]re|lievito di birra|bierhefe|levadura de cerveza|bira mayası|ビール酵母|啤酒酵母|пивные дрожжи|levedura de cerveja|biergist|ragi bir" to " yeast ",
            "blood oranges?|sang(ue)? d'arancia|orange sanguine|blutorange\\w*" to " bloodorange ",
            "hot dog buns?|hot dog rolls?" to " bread ",
            "\\bham(burger)? buns?\\b" to " bread ",
        ).map { (p, r) -> Regex(foldLetters(p)) to r }

        private val WINE_CATEGORIES = setOf("en:wines", "en:red-wines", "en:white-wines", "en:rose-wines", "en:sparkling-wines", "en:champagnes", "en:fortified-wines", "en:sake", "en:ciders", "en:meads")
        private val BEER_CATEGORIES = setOf("en:beers", "en:lagers", "en:ales", "en:stouts", "en:pale-ales", "en:wheat-beers", "en:craft-beers")
        private val SPIRIT_CATEGORIES = setOf("en:spirits", "en:whiskies", "en:vodkas", "en:rums", "en:gins", "en:tequilas", "en:brandies", "en:liqueurs", "en:cocktails", "en:aperitifs", "en:distilled-beverages")
        private val PORK_CATEGORIES = setOf("en:pork", "en:pork-meat", "en:hams", "en:pork-hams", "en:cured-hams", "en:prosciutto", "en:bacons", "en:bacon", "en:pork-sausages", "en:pork-rinds", "en:lards")
        private val MEAT_CATEGORIES = setOf("en:meats", "en:prepared-meats", "en:poultries", "en:sausages", "en:dry-sausages", "en:salamis", "en:cold-cuts", "en:beef", "en:chicken", "en:meat-based-products", "en:charcuteries")

        private val HALAL_LABEL = Regex("""(^|[:\-])(halal|halaal|helal)([\-]|$)""")

        fun isHalalLabel(tag: String): Boolean {
            if ("non-halal" in tag || "not-halal" in tag || "no-halal" in tag) return false
            return HALAL_LABEL.containsMatchIn(tag)
        }

        // -------------------------------------------------------------- Stage 1 helpers

        /** NFKC, lower case, unified quotes/dashes/brackets, Arabic diacritics removed, whitespace collapsed (line breaks kept). */
        fun normalizeBasic(raw: String): String {
            var s = Normalizer.normalize(raw, Normalizer.Form.NFKC).lowercase(Locale.ROOT)
            s = s.replace(Regex("[‘’‚‛´`ʼ]"), "'")
                .replace(Regex("[‐-―−­]"), "-")
                .replace('[', '(').replace(']', ')').replace('{', '(').replace('}', ')')
                .replace(Regex("[ً-ْٰـ]"), "") // Arabic tashkeel and tatweel
                .replace(Regex("̇"), "") // dot left by lower-casing Turkish İ
                .replace('_', ' ')
                // Persian and Urdu use their own forms of yeh and kaf; treat them like the Arabic letters.
                .replace('\u064A', '\u06CC').replace('\u0649', '\u06CC').replace('\u0643', '\u06A9')
                // Full-width and CJK punctuation separate ingredients like their Latin equivalents.
                .replace('、', ',').replace('，', ',').replace('；', ';').replace('：', ':').replace('。', '.')
                .replace('（', '(').replace('）', ')').replace('【', '(').replace('】', ')').replace('।', '.')
                .replace(Regex("\r\n?"), "\n")
                .replace(Regex("[\t  ]+"), " ")
            // OCR often breaks lines inside a word with a hyphen: "emulsi-\nfier".
            s = s.replace(Regex("(\\p{L})-\n(\\p{L})"), "$1$2")
            return s
        }

        /** Cuts each line at nutrition tables, storage advice and similar non-ingredient text. */
        fun stripNoise(text: String): String = text.lines().joinToString("\n") { line ->
            val m = NOISE.find(line)
            if (m == null) line else line.substring(0, m.range.first)
        }

        /** Rewrites every E/INS number (with OCR confusions l/I/| -> 1, O -> 0) as "e471". */
        fun repairCodes(text: String): String = OCR_CODE.replace(text) { m ->
            val block = m.groupValues[2]
            val letter = m.groupValues[3]
            val realDigits = block.count { it.isDigit() }
            if (realDigits < 2) return@replace m.value
            val mapped = block.map { c -> when (c) { 'l', 'i', '|' -> '1'; 'o' -> '0'; else -> c } }.joinToString("")
            val number = when {
                block.all { it.isDigit() } -> block
                // Trailing roman numeral after a complete code: "e322i" -> e322.
                block.length == 4 && block.take(3).all { it.isDigit() } && block.last() == 'i' -> block.take(3)
                else -> mapped
            }
            if (number.toInt() !in 100..1599) return@replace m.value
            " e$number${if (letter in listOf("a", "b", "c", "d", "e", "f", "g")) letter else ""} "
        }

        /** "Emulsifiers (471, 322(i))" -> "Emulsifiers (e471, e322)". */
        fun expandNumberedClasses(text: String): String = CLASS_WITH_NUMBERS.replace(text) { m ->
            val inner = BARE_NUMBER.replace(m.groupValues[3]) { n ->
                val num = n.groupValues[1].toInt()
                if (num !in 100..1599) n.value else "e${n.groupValues[1]}${n.groupValues[2]}"
            }
            "${m.groupValues[1]}${m.groupValues[2]}($inner)"
        }

        /** Removes "may contain..." statements up to the end of their sentence and records what they mention. */
        fun isolateTraces(text: String, warnings: MutableSet<String>): String {
            val sb = StringBuilder()
            var pos = 0
            while (true) {
                val m = TRACE.find(text, pos) ?: break
                sb.append(text, pos, m.range.first)
                var end = m.range.last + 1
                while (end < text.length && text[end] != '\n' && !(text[end] == '.' && !(end + 1 < text.length && text[end + 1].isDigit()))) end++
                val statement = text.substring(m.range.last + 1, end)
                statement.split(',', ';', '/', '،')
                    .flatMap { it.split(" and ", " und ", " et ", " y ", " e ", " ve ", " و ") }
                    .map { it.trim(' ', ':', '-', '(', ')', '.') }
                    .map { it.removePrefix("traces of ").removePrefix("traces ").removePrefix("of ").trim() }
                    .filter { it.length in 2..60 && it.any(Char::isLetter) }
                    .forEach { warnings += it }
                sb.append(' ')
                pos = end
            }
            sb.append(text.substring(pos))
            return sb.toString()
        }

        fun mask(text: String): String = MASKS.fold(text) { acc, (re, r) -> re.replace(acc, r) }

        private fun tagLabel(tag: String): String? =
            tag.substringAfter(':').replace('-', ' ').trim().takeIf { it.isNotEmpty() }
    }
}
