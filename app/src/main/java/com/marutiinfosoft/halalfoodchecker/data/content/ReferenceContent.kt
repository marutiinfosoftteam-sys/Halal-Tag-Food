package com.marutiinfosoft.halalfoodchecker.data.content

enum class ProduceType { FRUIT, VEGETABLE }

/** A fruit or vegetable and the months (1-12) in which it is in season in the northern hemisphere. */
data class SeasonalItem(
    val name: String,
    val emoji: String,
    val type: ProduceType,
    val months: Set<Int>,
    val note: String,
)

object SeasonalFoods {
    private fun m(vararg months: Int) = months.toSet()
    private val all12 = (1..12).toSet()

    private val base = listOf(
        SeasonalItem("Persimmon (khaki)", "🟠", ProduceType.FRUIT, m(10, 11, 12, 1), "Rich in beta-carotene and fiber."),
        SeasonalItem("Custard apple", "🍏", ProduceType.FRUIT, m(10, 11, 12, 1, 2), "Creamy and sweet; a source of vitamin C."),
        SeasonalItem("Raspberry", "🍓", ProduceType.FRUIT, m(6, 7, 8, 9, 10), "Very high in fiber for a fruit."),
        SeasonalItem("Kiwi", "🥝", ProduceType.FRUIT, m(11, 12, 1, 2, 3, 4), "One kiwi covers most of your daily vitamin C."),
        SeasonalItem("Lemon", "🍋", ProduceType.FRUIT, m(11, 12, 1, 2, 3, 4, 5), "Adds flavour and vitamin C to water and dishes."),
        SeasonalItem("Tangerine", "🍊", ProduceType.FRUIT, m(11, 12, 1, 2), "Easy to peel; a handy winter snack."),
        SeasonalItem("Orange", "🍊", ProduceType.FRUIT, m(11, 12, 1, 2, 3, 4), "Vitamin C and fiber, best eaten whole."),
        SeasonalItem("Apple", "🍎", ProduceType.FRUIT, m(8, 9, 10, 11, 12, 1, 2), "Keeps well; the peel holds most of the fiber."),
        SeasonalItem("Pear", "🍐", ProduceType.FRUIT, m(8, 9, 10, 11, 12, 1), "Juicy and rich in soluble fiber."),
        SeasonalItem("Banana", "🍌", ProduceType.FRUIT, all12, "Quick energy and potassium."),
        SeasonalItem("Pineapple", "🍍", ProduceType.FRUIT, m(12, 1, 2, 3, 4), "Contains bromelain, an enzyme that breaks down protein."),
        SeasonalItem("Pomegranate", "🔴", ProduceType.FRUIT, m(9, 10, 11, 12), "Mentioned in the Quran; rich in polyphenols."),
        SeasonalItem("Grapes", "🍇", ProduceType.FRUIT, m(8, 9, 10), "Dark grapes are rich in polyphenols."),
        SeasonalItem("Fig", "🟣", ProduceType.FRUIT, m(8, 9), "Very rich in fiber."),
        SeasonalItem("Strawberry", "🍓", ProduceType.FRUIT, m(3, 4, 5, 6), "More vitamin C than an orange, weight for weight."),
        SeasonalItem("Cherry", "🍒", ProduceType.FRUIT, m(5, 6, 7), "Short season; enjoy them fresh."),
        SeasonalItem("Apricot", "🟠", ProduceType.FRUIT, m(6, 7), "Good source of beta-carotene."),
        SeasonalItem("Peach", "🍑", ProduceType.FRUIT, m(6, 7, 8, 9), "Juicy summer fruit."),
        SeasonalItem("Melon", "🍈", ProduceType.FRUIT, m(6, 7, 8, 9), "Hydrating; eaten by the Prophet ﷺ with dates."),
        SeasonalItem("Watermelon", "🍉", ProduceType.FRUIT, m(6, 7, 8, 9), "More than 90% water."),
        SeasonalItem("Mango", "🥭", ProduceType.FRUIT, m(5, 6, 7, 8, 9), "Rich in vitamins A and C."),
        SeasonalItem("Avocado", "🥑", ProduceType.FRUIT, m(11, 12, 1, 2, 3, 4, 5), "Healthy fats and potassium."),
        SeasonalItem("Blueberries", "🫐", ProduceType.FRUIT, m(6, 7, 8, 9), "Rich in anthocyanins."),
        SeasonalItem("Dates", "🌴", ProduceType.FRUIT, m(8, 9, 10, 11), "Fresh dates are harvested at the end of summer."),
        SeasonalItem("Artichoke", "🌿", ProduceType.VEGETABLE, m(11, 12, 1, 2, 3, 4, 5), "High in fiber and inulin."),
        SeasonalItem("Celery", "🥬", ProduceType.VEGETABLE, m(9, 10, 11, 12, 1, 2, 3), "Crunchy and very low in calories."),
        SeasonalItem("Eggplant", "🍆", ProduceType.VEGETABLE, m(6, 7, 8, 9, 10), "Its skin contains antioxidant pigments."),
        SeasonalItem("Broccoli", "🥦", ProduceType.VEGETABLE, m(10, 11, 12, 1, 2, 3), "Vitamin C, vitamin K and fiber."),
        SeasonalItem("Zucchini", "🥒", ProduceType.VEGETABLE, m(5, 6, 7, 8, 9, 10), "Light and versatile."),
        SeasonalItem("Pumpkin", "🎃", ProduceType.VEGETABLE, m(9, 10, 11, 12, 1), "Beta-carotene and fiber."),
        SeasonalItem("Thistle (cardoon)", "🌿", ProduceType.VEGETABLE, m(11, 12, 1, 2), "A traditional winter vegetable."),
        SeasonalItem("Onion", "🧅", ProduceType.VEGETABLE, all12, "Base of many dishes; contains quercetin."),
        SeasonalItem("Red cabbage", "🥬", ProduceType.VEGETABLE, m(10, 11, 12, 1, 2, 3), "Rich in anthocyanins."),
        SeasonalItem("Cauliflower", "🥦", ProduceType.VEGETABLE, m(10, 11, 12, 1, 2, 3, 4), "Vitamin C and fiber."),
        SeasonalItem("Lettuce", "🥬", ProduceType.VEGETABLE, all12, "Hydrating salad base."),
        SeasonalItem("Spinach", "🥬", ProduceType.VEGETABLE, m(10, 11, 12, 1, 2, 3, 4, 5), "Folate, iron and vitamin K."),
        SeasonalItem("Carrot", "🥕", ProduceType.VEGETABLE, all12, "Rich in beta-carotene."),
        SeasonalItem("Leek", "🌱", ProduceType.VEGETABLE, m(10, 11, 12, 1, 2, 3), "Mild onion flavour for soups."),
        SeasonalItem("Garlic", "🧄", ProduceType.VEGETABLE, m(6, 7, 8, 9, 10, 11, 12), "Strong flavour; contains allicin."),
        SeasonalItem("Potato", "🥔", ProduceType.VEGETABLE, all12, "Energy and potassium; keep the skin on."),
        SeasonalItem("Sweet potato", "🍠", ProduceType.VEGETABLE, m(10, 11, 12, 1, 2), "Beta-carotene and fiber."),
        SeasonalItem("Tomato", "🍅", ProduceType.VEGETABLE, m(6, 7, 8, 9), "Lycopene, especially when cooked."),
        SeasonalItem("Bell pepper", "🫑", ProduceType.VEGETABLE, m(7, 8, 9, 10), "Red peppers are very rich in vitamin C."),
        SeasonalItem("Cucumber", "🥒", ProduceType.VEGETABLE, m(5, 6, 7, 8, 9), "Cooling and hydrating."),
        SeasonalItem("Corn", "🌽", ProduceType.VEGETABLE, m(7, 8, 9), "Sweet summer vegetable."),
        SeasonalItem("Asparagus", "🌱", ProduceType.VEGETABLE, m(3, 4, 5, 6), "Folate and fiber."),
        SeasonalItem("Peas", "🫛", ProduceType.VEGETABLE, m(4, 5, 6), "Plant protein and fiber."),
        SeasonalItem("Green beans", "🫛", ProduceType.VEGETABLE, m(6, 7, 8, 9), "Fiber and vitamin K."),
        SeasonalItem("Mushrooms", "🍄", ProduceType.VEGETABLE, m(9, 10, 11), "One of the few foods with vitamin D."),
        SeasonalItem("Radish", "🌱", ProduceType.VEGETABLE, m(3, 4, 5, 6, 9, 10), "Crunchy and peppery."),
        SeasonalItem("Beetroot", "🟣", ProduceType.VEGETABLE, m(7, 8, 9, 10, 11, 12), "Natural nitrates and folate."),
    )

    val all: List<SeasonalItem> get() = base.map { it.localized() }

    fun forMonth(month: Int) = all.filter { month in it.months }

    private fun SeasonalItem.localized() = copy(
        name = tr("season.${slug(name)}.name", name),
        note = tr("season.${slug(name)}.note", note),
    )

    internal fun entries(): List<Pair<String, String>> = base.flatMap { s ->
        listOf("season.${slug(s.name)}.name" to s.name, "season.${slug(s.name)}.note" to s.note)
    }
}

object CertificationBodies {
    private val flags = mapOf(
        "Malaysia" to "🇲🇾", "Indonesia" to "🇮🇩", "Singapore" to "🇸🇬", "Thailand" to "🇹🇭", "Pakistan" to "🇵🇰", "India" to "🇮🇳",
        "United States" to "🇺🇸", "Canada" to "🇨🇦", "United Kingdom" to "🇬🇧", "Germany" to "🇩🇪", "Belgium" to "🇧🇪",
        "France" to "🇫🇷", "Spain" to "🇪🇸", "Türkiye" to "🇹🇷", "United Arab Emirates" to "🇦🇪", "Saudi Arabia" to "🇸🇦",
        "South Africa" to "🇿🇦", "Australia" to "🇦🇺", "Netherlands" to "🇳🇱", "Japan" to "🇯🇵", "China" to "🇨🇳",
        "Ukraine" to "🇺🇦", "Réunion" to "🇷🇪",
    )

    fun flagFor(country: String): String = flags[country] ?: "🌍"

    private val iso = mapOf(
        "Malaysia" to "MY", "Indonesia" to "ID", "Singapore" to "SG", "Thailand" to "TH", "Pakistan" to "PK", "India" to "IN",
        "United States" to "US", "Canada" to "CA", "United Kingdom" to "GB", "Germany" to "DE", "Belgium" to "BE",
        "France" to "FR", "Spain" to "ES", "Türkiye" to "TR", "United Arab Emirates" to "AE", "Saudi Arabia" to "SA",
        "South Africa" to "ZA", "Australia" to "AU", "Netherlands" to "NL", "Japan" to "JP", "China" to "CN",
        "Ukraine" to "UA", "Réunion" to "RE",
    )

    /** Country name in the app language (from the system's locale data). */
    fun countryName(country: String, language: String): String =
        iso[country]?.let { java.util.Locale("", it).getDisplayCountry(java.util.Locale.forLanguageTag(language)) }?.takeIf { it.isNotBlank() } ?: country

    /** Description of a certification body in the app language. */
    fun description(id: String, english: String): String = tr("cert.$id.description", english)
}

data class InfoSource(val name: String, val fullName: String, val website: String, val emoji: String)

object InfoSources {
    private val base = listOf(
        InfoSource("JECFA", "Joint FAO/WHO Expert Committee on Food Additives", "https://www.who.int/groups/joint-fao-who-expert-committee-on-food-additives-(jecfa)", "🌐"),
        InfoSource("EFSA", "European Food Safety Authority", "https://www.efsa.europa.eu", "🇪🇺"),
        InfoSource("FSANZ", "Food Standards Australia New Zealand", "https://www.foodstandards.gov.au", "🇦🇺"),
        InfoSource("FSA", "Food Standards Agency (UK)", "https://www.food.gov.uk", "🇬🇧"),
        InfoSource("FDA", "U.S. Food and Drug Administration", "https://www.fda.gov", "🇺🇸"),
        InfoSource("WHO", "World Health Organization", "https://www.who.int", "🌍"),
        InfoSource("Open Food Facts", "The free food products database (barcode data)", "https://world.openfoodfacts.org", "🥫"),
    )

    val all: List<InfoSource> get() = base.map { it.copy(fullName = tr("source.${slug(it.name)}.fullName", it.fullName)) }

    internal fun entries(): List<Pair<String, String>> = base.map { "source.${slug(it.name)}.fullName" to it.fullName }
}
