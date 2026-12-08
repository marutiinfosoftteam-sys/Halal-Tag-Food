package com.marutiinfosoft.halalfoodchecker.data.content

import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

data class HealthTip(
    val id: String,
    val date: LocalDate,
    val emoji: String,
    val title: String,
    val body: String,
)

object HealthTips {

    private val fixed = listOf(
        HealthTip("e621", LocalDate.of(2026, 11, 26), "🍜", "E621: monosodium glutamate (MSG)",
            "E621, monosodium glutamate or MSG, is used to give food a savoury \"umami\" taste. You will find it in stock cubes, instant noodles, crisps, sauces and ready meals.\n\n" +
                "Today MSG is produced by fermenting sugars from plants such as sugar cane, beet or corn, so it is generally considered Halal.\n\n" +
                "Some people report headaches or flushing after eating large amounts. If you are sensitive, check labels for E620–E625 and for \"yeast extract\", which also contains natural glutamate."),
        HealthTip("e1103", LocalDate.of(2026, 11, 23), "🍫", "E1103: an additive that is usually Halal",
            "E1103, invertase, is an enzyme that splits sucrose into glucose and fructose. It keeps the soft centres of chocolates and fondants creamy.\n\n" +
                "Invertase is normally obtained from yeast, so it is considered Halal.\n\n" +
                "Remember that the other ingredients of the same sweet, such as gelatine or alcohol-based flavourings, still need checking."),
        HealthTip("e406", LocalDate.of(2026, 11, 20), "🍮", "E406: agar comes from algae",
            "E406, agar, is a gelling agent extracted from red seaweed. It sets at room temperature and stays firm when warm.\n\n" +
                "Because it is of plant origin, agar is Halal and is the most common substitute for gelatine in desserts, jellies and sweets.\n\n" +
                "When a jelly sweet lists agar, pectin (E440) or carrageenan (E407) instead of gelatine, it is a good sign."),
        HealthTip("no_animal", LocalDate.of(2026, 11, 17), "🌱", "Does \"no animal ingredients\" mean Halal?",
            "A product may state that it contains no ingredients of animal origin. That rules out pork, gelatine and animal fats, but it does not guarantee that the product is Halal.\n\n" +
                "Vegan products can still contain alcohol, for example in flavourings, vanilla extract or as a solvent. Wine-based vinegars and some fermented products can also be questionable.\n\n" +
                "Use the ingredients scanner to check for alcohol and set your own criteria for vinegar and vanilla extract in My additives preferences."),
        HealthTip("medicines", LocalDate.of(2026, 11, 14), "💊", "Medicines and vitamins: what to look for",
            "Many capsules and soft gels are made from gelatine, which is usually of pork origin. Some syrups contain alcohol as a solvent.\n\n" +
                "Ask your pharmacist for alternatives such as tablets, vegetable (HPMC) capsules or alcohol-free syrups. Many supplements are also available with Halal certification.\n\n" +
                "Never stop or change a prescribed medicine without talking to your doctor. In cases of necessity, scholars allow what is needed for treatment."),
        HealthTip("vanilla", LocalDate.of(2026, 11, 11), "🍦", "Why can natural vanilla extract be a problem?",
            "Natural vanilla extract seems like a simple ingredient, but it is made by soaking vanilla beans in alcohol. By law, pure vanilla extract often contains a significant amount of ethanol.\n\n" +
                "Some scholars allow it because the alcohol is a processing aid used in tiny amounts; others avoid it. That is why the app lets you choose the status of ALV (natural vanilla extract).\n\n" +
                "Alternatives: vanilla powder, vanilla bean paste without alcohol, or vanillin."),
        HealthTip("cosmetics", LocalDate.of(2026, 11, 8), "💄", "Halal beauty products",
            "What we put on our skin matters too. Cosmetics can contain carmine (E120) in lipsticks, animal-derived collagen, keratin or glycerin, and alcohol.\n\n" +
                "Look for products with Halal certification or check the ingredient list for carmine, CI 75470, collagen, placenta extracts and ethanol.\n\n" +
                "For prayer, nail polish that does not let water through prevents a valid wudu; \"breathable\" polishes are a debated alternative."),
        HealthTip("pork_free", LocalDate.of(2026, 10, 30), "🏷️", "Pork-free does not automatically mean Halal",
            "When a product says \"pork-free\", it is easy to think it is automatically Halal. But meat from cattle or poultry is only Halal when the animal was slaughtered according to Islamic rules.\n\n" +
                "Pork-free products can also contain alcohol, wine, beer batter or questionable additives such as E471 from animal fat.\n\n" +
                "For meat products, look for a recognised Halal certification logo."),
        HealthTip("e415", LocalDate.of(2026, 10, 27), "🥫", "E415: xanthan gum comes from fermentation",
            "E415, xanthan gum, is a thickener and stabiliser used in sauces, dressings, gluten-free baking and ice cream.\n\n" +
                "It is produced by fermenting sugars with the bacterium Xanthomonas campestris, so it is considered Halal.\n\n" +
                "It is used in very small amounts and is well tolerated by most people."),
        HealthTip("fast_food", LocalDate.of(2026, 10, 24), "🍕", "Fast food or restaurant?",
            "We do not always cook at home. When you eat out, ask whether the meat is Halal certified and whether the same oil or grill is used for pork products.\n\n" +
                "Watch out for sauces with wine, beer-battered fish, bacon bits on salads and desserts with gelatine.\n\n" +
                "Vegetarian or seafood options are often a safer choice when Halal meat is not available."),
        HealthTip("e270", LocalDate.of(2026, 10, 21), "🧪", "E270: lactic acid does not have to come from milk",
            "E270, lactic acid, regulates acidity and preserves food. Despite its name, it is usually produced by fermenting sugars from corn or beet, not from milk.\n\n" +
                "It is considered Halal and is also suitable for people with a milk allergy.\n\n" +
                "Its salts, lactates (E325–E327), are also generally Halal."),
        HealthTip("travel", LocalDate.of(2026, 10, 18), "✈️", "Travelling or on holiday?",
            "Finding Halal food away from home can be a challenge. Before you travel, look for Halal restaurants and shops near your accommodation.\n\n" +
                "In the supermarket, scan barcodes to check products quickly. If a product is not in the database, scan its ingredient list instead; the scanner recognises keywords in several languages.\n\n" +
                "Pack a few snacks such as dates, nuts and dried fruit for the journey."),
        HealthTip("e471", LocalDate.of(2026, 10, 15), "🧈", "E471: why it is doubtful",
            "E471, mono- and diglycerides of fatty acids, is one of the most common emulsifiers in bread, margarine, ice cream and biscuits.\n\n" +
                "It can be made from vegetable oils or from animal fats, including pork fat, and the label rarely says which.\n\n" +
                "If the product is certified vegan or Halal, the E471 is of acceptable origin. Otherwise it is classified as Mushbooh (doubtful)."),
        HealthTip("e120", LocalDate.of(2026, 10, 12), "🐞", "E120: the red colour made from insects",
            "E120, carmine or cochineal, is a red colour obtained from crushed cochineal insects. It gives a pink or red colour to yogurts, sweets, drinks and cosmetics.\n\n" +
                "Most scholars consider it Haram, so the app classifies it as Haram.\n\n" +
                "Red colours of plant origin include beetroot red (E162), paprika extract (E160c) and anthocyanins (E163)."),
    )

    private const val SEASONAL_TITLE = "Seasonal fruit and vegetables in %s"
    private const val SEASONAL_INTRO = "Eating fruit and vegetables in season means more flavour, better prices and food that has travelled less. Here is what is in season in %s."
    private const val SEASONAL_FRUIT = "Fruit:"
    private const val SEASONAL_VEGETABLES = "Vegetables:"
    private const val SEASONAL_OUTRO = "Fresh produce is naturally Halal. Remember to check the additives of processed foods and to prefer natural foods that Allah has provided us. 🤲"

    /** A tip about the produce in season this month, generated from the seasonal calendar. */
    private fun seasonal(today: LocalDate): HealthTip {
        val month = today.monthValue
        val locale = Locale.forLanguageTag(ContentLocalizer.language)
        val monthName = today.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
        val fruits = SeasonalFoods.forMonth(month).filter { it.type == ProduceType.FRUIT }
        val vegetables = SeasonalFoods.forMonth(month).filter { it.type == ProduceType.VEGETABLE }
        val body = buildString {
            append(tr("tip.seasonal.intro", SEASONAL_INTRO).replace("%s", monthName))
            append("\n\n")
            append(tr("tip.seasonal.fruit", SEASONAL_FRUIT)).append("\n")
            fruits.forEach { append("✔ ${it.name} ${it.emoji}\n") }
            append("\n").append(tr("tip.seasonal.vegetables", SEASONAL_VEGETABLES)).append("\n")
            vegetables.forEach { append("✔ ${it.name} ${it.emoji}\n") }
            append("\n").append(tr("tip.seasonal.outro", SEASONAL_OUTRO))
        }
        val title = tr("tip.seasonal.title", SEASONAL_TITLE).replace("%s", monthName)
        return HealthTip("seasonal_$month", today.withDayOfMonth(1), "🍊", title, body)
    }

    private fun HealthTip.localized() = copy(title = tr("tip.$id.title", title), body = tr("tip.$id.body", body))

    /** Tips in the current app language, newest first. */
    fun all(today: LocalDate = LocalDate.now()): List<HealthTip> =
        (fixed.map { it.localized() } + seasonal(today)).sortedByDescending { it.date }

    fun byId(id: String, today: LocalDate = LocalDate.now()) = all(today).firstOrNull { it.id == id }

    internal fun entries(): List<Pair<String, String>> = buildList {
        fixed.forEach { add("tip.${it.id}.title" to it.title); add("tip.${it.id}.body" to it.body) }
        add("tip.seasonal.title" to SEASONAL_TITLE)
        add("tip.seasonal.intro" to SEASONAL_INTRO)
        add("tip.seasonal.fruit" to SEASONAL_FRUIT)
        add("tip.seasonal.vegetables" to SEASONAL_VEGETABLES)
        add("tip.seasonal.outro" to SEASONAL_OUTRO)
    }
}
