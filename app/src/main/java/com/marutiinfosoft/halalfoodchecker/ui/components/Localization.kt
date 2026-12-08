package com.marutiinfosoft.halalfoodchecker.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.data.Additive
import com.marutiinfosoft.halalfoodchecker.data.Finding
import com.marutiinfosoft.halalfoodchecker.data.content.ContentLocalizer
import com.marutiinfosoft.halalfoodchecker.data.engine.Madhab
import com.marutiinfosoft.halalfoodchecker.data.engine.ReasonCode

/** Current app language ("en", "fr", "zh"...). */
fun appLanguage(): String = ContentLocalizer.language

/** Translated short explanation for a rule's explanation key (explicit map, so resource shrinking keeps them). */
@StringRes
fun explanationRes(key: String): Int? = when (key) {
    "exp_plant" -> R.string.exp_plant
    "exp_synthetic" -> R.string.exp_synthetic
    "exp_carmine" -> R.string.exp_carmine
    "exp_animal_origin" -> R.string.exp_animal_origin
    "exp_carrier" -> R.string.exp_carrier
    "exp_mineral" -> R.string.exp_mineral
    "exp_petroleum" -> R.string.exp_petroleum
    "exp_wine_byproduct" -> R.string.exp_wine_byproduct
    "exp_gelatine" -> R.string.exp_gelatine
    "exp_bone" -> R.string.exp_bone
    "exp_nucleotides" -> R.string.exp_nucleotides
    "exp_bee" -> R.string.exp_bee
    "exp_shellac" -> R.string.exp_shellac
    "exp_animal_ok" -> R.string.exp_animal_ok
    "exp_alcohol" -> R.string.exp_alcohol
    "exp_pork" -> R.string.exp_pork
    "exp_blood" -> R.string.exp_blood
    "exp_forbidden_animal" -> R.string.exp_forbidden_animal
    "exp_meat" -> R.string.exp_meat
    "exp_beef_gelatine" -> R.string.exp_beef_gelatine
    "exp_fish_gelatine" -> R.string.exp_fish_gelatine
    "exp_generic_haram" -> R.string.exp_generic_haram
    "exp_fish" -> R.string.exp_fish
    "exp_seafood_schools" -> R.string.exp_seafood_schools
    "exp_insect" -> R.string.exp_insect
    "exp_rennet" -> R.string.exp_rennet
    "exp_dairy" -> R.string.exp_dairy
    "exp_enzyme" -> R.string.exp_enzyme
    "exp_flavouring" -> R.string.exp_flavouring
    "exp_fermented" -> R.string.exp_fermented
    "exp_soy_sauce" -> R.string.exp_soy_sauce
    "exp_vinegar" -> R.string.exp_vinegar
    "exp_vanilla" -> R.string.exp_vanilla
    "exp_permissible" -> R.string.exp_permissible
    else -> null
}

/** Explanation in the app language: the detailed English text in English, the translated summary otherwise. */
@Composable
fun localizedExplanation(key: String, english: String): String {
    val res = explanationRes(key)
    return if (appLanguage() == "en" && english.isNotBlank() || res == null) english else stringResource(res)
}

/** The sentence shown under an ingredient in a result. */
@Composable
fun findingReason(f: Finding): String = when (f.reasonCode) {
    ReasonCode.HARAM_SOURCE -> stringResource(R.string.reason_haram_source, f.reasonArg)
    ReasonCode.DOUBT_SOURCE -> stringResource(R.string.reason_doubt_source, f.reasonArg)
    ReasonCode.SAFE_SOURCE -> stringResource(R.string.reason_safe_source, f.reasonArg)
    ReasonCode.VEGAN -> stringResource(R.string.reason_vegan)
    ReasonCode.VEGETARIAN -> stringResource(R.string.reason_vegetarian)
    ReasonCode.USER_RULE -> stringResource(R.string.reason_user_rule)
    ReasonCode.MADHAB -> Madhab.parse(f.reasonArg)?.let { stringResource(R.string.reason_madhab, madhabLabel(it)) }
        ?: localizedExplanation(f.explanationKey, f.explanation)
    ReasonCode.CATEGORY -> stringResource(
        R.string.reason_category,
        stringResource(
            when (f.reasonArg) {
                "wine" -> R.string.cat_wine
                "beer" -> R.string.cat_beer
                "pork" -> R.string.cat_pork
                "meat" -> R.string.cat_meat
                else -> R.string.cat_alcohol
            }
        ),
    )
    ReasonCode.EXPLANATION -> localizedExplanation(f.explanationKey, f.explanation)
}

/** Additive class name ("Emulsifier") in the app language. */
@StringRes
fun additiveClassRes(code: String): Int = when (code) {
    "C" -> R.string.addcat_colour
    "P" -> R.string.addcat_preservative
    "A" -> R.string.addcat_antioxidant
    "T" -> R.string.addcat_thickener
    "E" -> R.string.addcat_emulsifier
    "R" -> R.string.addcat_acidity
    "K" -> R.string.addcat_anticaking
    "F" -> R.string.addcat_flavour_enhancer
    "G" -> R.string.addcat_glazing
    "S" -> R.string.addcat_sweetener
    "M" -> R.string.addcat_starch
    else -> R.string.addcat_other
}

/** Additive name in the app language (Open Food Facts names; English when none exists). */
fun Additive.displayName(): String = names[appLanguage()]?.takeIf { it.isNotBlank() } ?: name
