package com.marutiinfosoft.halalfoodchecker.data.content

enum class FoodSource { PROPHET, QURAN, TRADITION }
enum class Benefit { ENERGY, DIGESTION, HEART, IMMUNITY }

/** A reference from the Quran or the hadith collections. Texts are short paraphrases, not translations. */
data class Reference(val title: String, val badge: String, val text: String)

data class ProphetFood(
    val id: String,
    val name: String,
    val arabic: String,
    val emoji: String,
    val summary: String,
    val sources: Set<FoodSource>,
    val benefits: Set<Benefit>,
    val mainBenefits: List<String>,
    val references: List<Reference>,
    val description: String,
    val howToInclude: List<String>,
)

object ProphetFoods {
    private const val SAHIH = "Sahih"
    private const val QURAN = "Quran"
    private const val HADITH = "Hadith"

    private val base = listOf(
        ProphetFood(
            "dates", "Dates", "تمر", "🌴", "Natural energy, fiber and minerals",
            setOf(FoodSource.PROPHET, FoodSource.QURAN, FoodSource.TRADITION),
            setOf(Benefit.ENERGY, Benefit.DIGESTION, Benefit.HEART),
            listOf(
                "A quick, natural source of energy from their carbohydrates.",
                "They provide fiber, which supports regular digestion.",
                "They provide potassium, a mineral important for muscle and heart function.",
                "Fiber and natural sugars together help you feel full.",
            ),
            listOf(
                Reference("Jami at-Tirmidhi 696", HADITH, "Anas ibn Malik reported that the Messenger of Allah ﷺ broke his fast with fresh dates; if there were none, with dried dates, and if there were none, with a few sips of water."),
                Reference("Quran 19:25", QURAN, "Maryam was told to shake the trunk of the palm tree so that fresh, ripe dates would fall for her."),
            ),
            "Dates are sweet, energy-dense fruits. They provide carbohydrates, fiber, potassium, magnesium and antioxidant compounds. They are practical before and after fasting, but they are rich in natural sugars, so portions matter.",
            listOf("To break the fast", "As a snack", "In smoothies"),
        ),
        ProphetFood(
            "honey", "Honey", "عسل", "🍯", "Natural carbohydrates and antioxidant compounds",
            setOf(FoodSource.PROPHET, FoodSource.QURAN, FoodSource.TRADITION),
            setOf(Benefit.ENERGY, Benefit.IMMUNITY),
            listOf(
                "Its natural sugars give the body quick energy.",
                "It contains antioxidant compounds; the amount depends on the flowers the bees visited.",
                "A small amount can replace refined sugar when sweetening food.",
            ),
            listOf(
                Reference("Sahih al-Bukhari 5431", SAHIH, "Aisha reported that the Messenger of Allah ﷺ liked sweet things and honey."),
                Reference("Quran 16:68-69", QURAN, "The Quran describes the drink of varied colours that comes from the bellies of bees, in which there is healing for people."),
            ),
            "Honey is made by bees from flower nectar. It is mostly glucose and fructose with water and small amounts of phenolic compounds. It is a valued traditional food but still a concentrated sugar, so enjoy it in moderation. Do not give honey to babies under one year old.",
            listOf("With yogurt", "In warm drinks", "In recipes"),
        ),
        ProphetFood(
            "milk", "Milk", "لبن", "🥛", "Protein, calcium and vitamin B12",
            setOf(FoodSource.PROPHET, FoodSource.QURAN),
            setOf(Benefit.ENERGY),
            listOf(
                "Provides complete protein for muscles.",
                "Rich in calcium and phosphorus for bones and teeth.",
                "A natural source of vitamin B12 and iodine.",
            ),
            listOf(
                Reference("Quran 16:66", QURAN, "Allah gives people pure milk to drink from what is in the bellies of cattle, between digested food and blood, pleasant for those who drink it."),
                Reference("Sahih al-Bukhari", SAHIH, "On the Night Journey the Prophet ﷺ was offered a vessel of milk and a vessel of wine and chose the milk; he was told he had chosen the natural way (fitrah)."),
            ),
            "Milk is a nourishing drink that provides protein, fats, calcium and several vitamins. People who are lactose intolerant can choose fermented products such as yogurt.",
            listOf("As a drink", "With dates", "In porridge"),
        ),
        ProphetFood(
            "barley", "Barley", "شعير", "🌾", "Whole grain rich in fiber and beta-glucans",
            setOf(FoodSource.PROPHET, FoodSource.TRADITION),
            setOf(Benefit.ENERGY, Benefit.DIGESTION, Benefit.HEART),
            listOf(
                "Its beta-glucan fiber helps keep cholesterol in a healthy range.",
                "Slow-release carbohydrates give lasting energy.",
                "Rich in fiber, which supports digestion.",
            ),
            listOf(
                Reference("Sahih al-Bukhari", SAHIH, "Aisha reported that the family of Muhammad ﷺ did not eat their fill of barley bread for two consecutive days until he passed away."),
            ),
            "Barley is one of the oldest cultivated grains. Whole (hulled) barley keeps its bran and is a good source of fiber, B vitamins and minerals.",
            listOf("In soups", "As porridge", "Instead of rice"),
        ),
        ProphetFood(
            "talbina", "Talbina", "تلبينة", "🥣", "Traditional barley-based preparation",
            setOf(FoodSource.PROPHET, FoodSource.TRADITION),
            setOf(Benefit.DIGESTION, Benefit.HEART),
            listOf(
                "A gentle, easy-to-digest food when you are unwell.",
                "Barley fiber supports digestion and heart health.",
                "Warm and comforting.",
            ),
            listOf(
                Reference("Sahih al-Bukhari 5417", SAHIH, "Aisha used to recommend talbina for the sick and for those grieving, saying she heard the Messenger of Allah ﷺ say that talbina soothes the heart of the sick person and relieves some of his sadness."),
            ),
            "Talbina is a soft porridge made by cooking barley flour in milk or water, often sweetened with honey. Its name comes from laban (milk) because of its white colour.",
            listOf("Warm with honey", "For breakfast", "When unwell"),
        ),
        ProphetFood(
            "barley_bread", "Barley bread", "خبز الشعير", "🍞", "The everyday bread of the Prophetic table",
            setOf(FoodSource.PROPHET, FoodSource.TRADITION),
            setOf(Benefit.DIGESTION),
            listOf(
                "More fiber than white wheat bread.",
                "Helps you feel full for longer.",
                "Provides B vitamins and minerals.",
            ),
            listOf(
                Reference("Sahih al-Bukhari", SAHIH, "Several narrations describe barley bread as the usual bread in the house of the Prophet ﷺ, often eaten with vinegar, olive oil or dates."),
            ),
            "Bread made fully or partly with barley flour. It is denser than wheat bread and has a nutty taste.",
            listOf("With olive oil", "With soup", "For breakfast"),
        ),
        ProphetFood(
            "pumpkin", "Pumpkin (gourd)", "دباء", "🎃", "Fiber, carotenoids and low energy density",
            setOf(FoodSource.PROPHET),
            setOf(Benefit.IMMUNITY, Benefit.DIGESTION),
            listOf(
                "Rich in beta-carotene, which the body turns into vitamin A.",
                "Low in calories and high in water.",
                "Provides fiber and potassium.",
            ),
            listOf(
                Reference("Sahih al-Bukhari 5379", SAHIH, "Anas ibn Malik saw the Messenger of Allah ﷺ looking for the pieces of gourd around the dish, and he has loved gourd ever since."),
            ),
            "The Prophet ﷺ was fond of gourd (dubba). Pumpkins and other squashes are a light, colourful vegetable for soups and stews.",
            listOf("In soups", "Roasted", "In stews"),
        ),
        ProphetFood(
            "cucumber", "Cucumber", "قثاء", "🥒", "Hydrating, light and refreshing",
            setOf(FoodSource.PROPHET, FoodSource.QURAN),
            setOf(Benefit.DIGESTION),
            listOf(
                "About 95% water, so it helps hydration.",
                "Very low in calories.",
                "Provides vitamin K and potassium.",
            ),
            listOf(
                Reference("Sahih al-Bukhari 5440", SAHIH, "Abdullah ibn Ja'far saw the Messenger of Allah ﷺ eating fresh dates with cucumber."),
                Reference("Quran 2:61", QURAN, "Cucumbers are mentioned among the produce of the earth requested by the Children of Israel."),
            ),
            "Cucumber is a cooling vegetable. Eating it with dates, as the Prophet ﷺ did, balances its coolness with the warmth of the dates.",
            listOf("With dates", "In salads", "In yogurt"),
        ),
        ProphetFood(
            "melon", "Melon", "بطيخ", "🍈", "Hydrating and refreshing fruit",
            setOf(FoodSource.PROPHET),
            setOf(Benefit.IMMUNITY),
            listOf(
                "High water content for hydration.",
                "Provides vitamin C and beta-carotene.",
                "Naturally sweet but relatively low in calories.",
            ),
            listOf(
                Reference("Sunan Abi Dawud 3836", HADITH, "The Prophet ﷺ ate melon with fresh dates and said that the heat of one counters the coolness of the other."),
            ),
            "In Arabic, batikh refers to melon and watermelon. Both are refreshing summer fruits.",
            listOf("Fresh", "With dates", "In fruit salads"),
        ),
        ProphetFood(
            "watermelon", "Watermelon", "بطيخ أحمر", "🍉", "Very hydrating and refreshing fruit",
            setOf(FoodSource.PROPHET),
            setOf(Benefit.IMMUNITY, Benefit.HEART),
            listOf(
                "More than 90% water.",
                "Contains lycopene, a red antioxidant pigment.",
                "Provides vitamin C.",
            ),
            listOf(
                Reference("Sunan Abi Dawud 3836", HADITH, "The Prophet ﷺ ate melon (batikh) with fresh dates."),
            ),
            "Watermelon is ideal on hot days and after fasting to help rehydrate.",
            listOf("Fresh", "In juices", "With dates"),
        ),
        ProphetFood(
            "vinegar", "Vinegar", "خل", "🍶", "Acidic condiment with very few calories",
            setOf(FoodSource.PROPHET),
            setOf(Benefit.DIGESTION),
            listOf(
                "Adds flavour with almost no calories.",
                "Can help reduce the rise in blood sugar after a starchy meal.",
                "A traditional preservative for vegetables.",
            ),
            listOf(
                Reference("Sahih Muslim 2051", SAHIH, "The Messenger of Allah ﷺ said: What an excellent condiment vinegar is."),
            ),
            "Vinegar is made by fermenting sugars into alcohol and then into acetic acid. Scholars differ about vinegar made from wine; you can set your own criterion in My additives preferences.",
            listOf("In dressings", "With bread", "For pickles"),
        ),
        ProphetFood(
            "olive_oil", "Olive oil", "زيت الزيتون", "🫒", "Unsaturated fats and polyphenols",
            setOf(FoodSource.PROPHET, FoodSource.QURAN, FoodSource.TRADITION),
            setOf(Benefit.HEART),
            listOf(
                "Rich in monounsaturated fat, which supports heart health.",
                "Extra virgin oil contains polyphenols with antioxidant activity.",
                "Helps the body absorb fat-soluble vitamins.",
            ),
            listOf(
                Reference("Jami at-Tirmidhi", HADITH, "The Prophet ﷺ said: Eat olive oil and anoint yourselves with it, for it comes from a blessed tree."),
                Reference("Quran 24:35", QURAN, "The light of Allah is compared to a lamp lit from a blessed olive tree whose oil almost glows by itself."),
            ),
            "Olive oil is the basis of the Mediterranean diet. Extra virgin olive oil is the least processed and keeps the most flavour and polyphenols.",
            listOf("On salads", "With bread", "For cooking"),
        ),
        ProphetFood(
            "olives", "Olives", "زيتون", "🫒", "Fruit of the olive tree, rich in healthy fats",
            setOf(FoodSource.QURAN),
            setOf(Benefit.HEART),
            listOf(
                "Provide monounsaturated fats and vitamin E.",
                "A savoury snack with fiber.",
                "Often high in salt, so rinse brined olives.",
            ),
            listOf(
                Reference("Quran 95:1", QURAN, "Allah swears by the fig and the olive."),
                Reference("Quran 6:99", QURAN, "Olives and pomegranates are mentioned among the fruits that grow from the rain Allah sends."),
            ),
            "The olive tree is mentioned several times in the Quran and is described as blessed.",
            listOf("As a snack", "In salads", "With bread"),
        ),
        ProphetFood(
            "black_seed", "Black seed", "حبة البركة", "⚫", "Aromatic seed with a prominent place in the Sunnah",
            setOf(FoodSource.PROPHET, FoodSource.TRADITION),
            setOf(Benefit.IMMUNITY),
            listOf(
                "Contains thymoquinone, which is being studied for its effects.",
                "Adds a peppery, onion-like flavour.",
                "A little goes a long way.",
            ),
            listOf(
                Reference("Sahih al-Bukhari 5688", SAHIH, "The Prophet ﷺ said that the black seed is a healing for every disease except death."),
            ),
            "Black seed (Nigella sativa) is used as a spice on bread and in cooking, and as an oil. It is not a substitute for medical treatment.",
            listOf("On bread", "With honey", "In cooking"),
        ),
        ProphetFood(
            "lamb", "Lamb", "لحم الضأن", "🍖", "Protein, iron and vitamin B12",
            setOf(FoodSource.PROPHET),
            setOf(Benefit.ENERGY),
            listOf(
                "High-quality protein.",
                "Easily absorbed iron and zinc.",
                "A source of vitamin B12.",
            ),
            listOf(
                Reference("Sahih al-Bukhari", SAHIH, "Narrations mention that the Prophet ﷺ liked the shoulder (foreleg) of lamb."),
            ),
            "Meat is only Halal when the animal is slaughtered according to Islamic rules. Choose lean cuts and eat red meat in moderation.",
            listOf("Grilled", "In stews", "With rice"),
        ),
        ProphetFood(
            "figs", "Figs", "تين", "🟣", "Fiber, carbohydrates and minerals",
            setOf(FoodSource.QURAN),
            setOf(Benefit.DIGESTION, Benefit.ENERGY),
            listOf(
                "Very rich in fiber, especially when dried.",
                "Provide calcium, potassium and magnesium.",
                "Naturally sweet energy.",
            ),
            listOf(Reference("Quran 95:1", QURAN, "Allah swears by the fig and the olive.")),
            "Fresh figs are in season at the end of summer; dried figs are available all year.",
            listOf("Fresh", "Dried as a snack", "With yogurt"),
        ),
        ProphetFood(
            "pomegranate", "Pomegranate", "رمان", "🔴", "Polyphenols, fiber and vitamin C",
            setOf(FoodSource.QURAN),
            setOf(Benefit.HEART, Benefit.IMMUNITY),
            listOf(
                "Rich in polyphenols with antioxidant activity.",
                "The seeds provide fiber and vitamin C.",
                "Refreshing as a juice.",
            ),
            listOf(Reference("Quran 55:68", QURAN, "In the two gardens are fruits, date palms and pomegranates.")),
            "Pomegranate is mentioned three times in the Quran. Its season is autumn and early winter.",
            listOf("Fresh seeds", "In salads", "As juice"),
        ),
        ProphetFood(
            "grapes", "Grapes / raisins", "عنب", "🍇", "Fruit rich in water, carbohydrates and polyphenols",
            setOf(FoodSource.QURAN),
            setOf(Benefit.ENERGY, Benefit.HEART),
            listOf(
                "Quick energy from natural sugars.",
                "Dark grapes contain polyphenols.",
                "Raisins are a convenient dried snack.",
            ),
            listOf(Reference("Quran 6:99", QURAN, "Gardens of grapes are mentioned among the blessings that grow from the rain.")),
            "Grapes are mentioned many times in the Quran. Raisins are dried grapes and are more concentrated in sugar.",
            listOf("Fresh", "Raisins as a snack", "In salads"),
        ),
        ProphetFood(
            "cheese", "Cheese", "جبن", "🧀", "Protein and calcium in a concentrated food",
            setOf(FoodSource.PROPHET),
            setOf(Benefit.ENERGY),
            listOf(
                "Concentrated protein and calcium.",
                "Fermented cheeses are often low in lactose.",
                "Often high in salt and fat, so keep portions moderate.",
            ),
            listOf(Reference("Sunan Abi Dawud", HADITH, "A cheese was brought to the Prophet ﷺ during the expedition of Tabuk; he said Bismillah and cut it.")),
            "The halal status of cheese depends on the rennet used. Look for microbial or vegetable rennet, or Halal certification.",
            listOf("With bread", "In salads", "With olives"),
        ),
        ProphetFood(
            "zamzam", "Zamzam water", "ماء زمزم", "💧", "Blessed water from the well in Makkah",
            setOf(FoodSource.PROPHET, FoodSource.TRADITION),
            setOf(Benefit.IMMUNITY),
            listOf(
                "Natural mineral water.",
                "Drunk with intention and supplication.",
                "Keeps you hydrated.",
            ),
            listOf(
                Reference("Sahih Muslim", SAHIH, "The Prophet ﷺ said about Zamzam: It is blessed, and it is food that nourishes."),
                Reference("Sunan Ibn Majah 3062", HADITH, "The water of Zamzam is for whatever it is drunk for."),
            ),
            "Zamzam is the well near the Kaaba in Makkah. It is customary to drink it facing the Qiblah and to make supplication.",
            listOf("Facing the Qiblah", "With supplication", "In small sips"),
        ),
        ProphetFood(
            "ginger", "Ginger", "زنجبيل", "🫚", "Aromatic root mentioned in the Quran",
            setOf(FoodSource.QURAN),
            setOf(Benefit.DIGESTION, Benefit.IMMUNITY),
            listOf(
                "Can help ease nausea.",
                "Adds warmth and flavour without calories.",
                "Contains gingerol, an active compound.",
            ),
            listOf(Reference("Quran 76:17", QURAN, "The people of Paradise are given a cup mixed with ginger.")),
            "Ginger root is used fresh, dried or ground in drinks and cooking.",
            listOf("In tea", "In cooking", "With honey"),
        ),
        ProphetFood(
            "truffles", "Mushrooms / truffles", "كمأة", "🍄", "The desert truffle mentioned in the hadith",
            setOf(FoodSource.PROPHET),
            setOf(Benefit.IMMUNITY),
            listOf(
                "Low in calories.",
                "Provide protein, fiber and minerals.",
                "Mushrooms are one of the few plant-type foods with vitamin D.",
            ),
            listOf(Reference("Sahih al-Bukhari 5708", SAHIH, "The Prophet ﷺ said truffles are a kind of manna and their water is a cure for the eyes.")),
            "Desert truffles (kam'a) grow in the sands of the Middle East after rain. Never use the water on the eyes without medical advice.",
            listOf("Grilled", "In rice dishes", "In soups"),
        ),
        ProphetFood(
            "tharid", "Tharid", "ثريد", "🍲", "Traditional dish of bread, broth and meat",
            setOf(FoodSource.PROPHET),
            setOf(Benefit.ENERGY),
            listOf(
                "A complete, nourishing meal.",
                "Bread soaked in broth is easy to digest.",
                "Combines protein, carbohydrates and vegetables.",
            ),
            listOf(Reference("Sahih al-Bukhari", SAHIH, "The Prophet ﷺ said the superiority of Aisha over other women is like the superiority of tharid over other food.")),
            "Tharid is made of pieces of bread soaked in a meat and vegetable broth. It was one of the favourite dishes of the Prophet ﷺ.",
            listOf("For lunch", "In Ramadan", "With vegetables"),
        ),
    )

    /** Foods in the current app language. */
    val all: List<ProphetFood> get() = base.map { it.localized() }

    fun byId(id: String) = base.firstOrNull { it.id == id }?.localized()

    private fun badgeKey(badge: String) = "pf.badge." + slug(badge)

    private fun ProphetFood.localized() = copy(
        name = tr("pf.$id.name", name),
        summary = tr("pf.$id.summary", summary),
        mainBenefits = mainBenefits.mapIndexed { i, s -> tr("pf.$id.benefit.$i", s) },
        references = references.mapIndexed { i, r ->
            r.copy(title = tr("pf.$id.ref.$i.title", r.title), badge = tr(badgeKey(r.badge), r.badge), text = tr("pf.$id.ref.$i.text", r.text))
        },
        description = tr("pf.$id.description", description),
        howToInclude = howToInclude.mapIndexed { i, s -> tr("pf.$id.how.$i", s) },
    )

    internal fun entries(): List<Pair<String, String>> = buildList {
        listOf(SAHIH, QURAN, HADITH).forEach { add(badgeKey(it) to it) }
        base.forEach { f ->
            add("pf.${f.id}.name" to f.name)
            add("pf.${f.id}.summary" to f.summary)
            f.mainBenefits.forEachIndexed { i, s -> add("pf.${f.id}.benefit.$i" to s) }
            f.references.forEachIndexed { i, r ->
                add("pf.${f.id}.ref.$i.title" to r.title)
                add("pf.${f.id}.ref.$i.text" to r.text)
            }
            add("pf.${f.id}.description" to f.description)
            f.howToInclude.forEachIndexed { i, s -> add("pf.${f.id}.how.$i" to s) }
        }
    }
}
