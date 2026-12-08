#!/usr/bin/env node
// Generates app/src/main/assets/halal_rules.json and halal_certifiers.json.
// Run from the project root:  node tools/halal-data/generate.js
// The E-number rows come from additives.psv and are combined with the non-E ingredient rules in
// ingredients.js / ingredients_more.js and the certification bodies in certifiers.js.
// Bump RULES_VERSION whenever the data changes: the app then refreshes its rule tables (history is kept).

const fs = require("fs");
const path = require("path");

const ROOT = path.resolve(__dirname, "..", "..");
const ADDITIVES_PSV = path.join(__dirname, "additives.psv");
const ASSETS = path.join(ROOT, "app/src/main/assets");
const RULES_VERSION = 4;

const ingredients = [...require("./ingredients.js"), ...require("./ingredients_more.js")];
const certifiers = require("./certifiers.js");
const newNames = require("./names_new_languages.js");
const offNames = require("./off_additive_names.json");
const eNames = require("./enumber_names.js");
const wikidata = require("./wikidata_enumber_labels.json").labels;
const commonNames = require("./enumber_names_common.js");

const STATUS = { H: "HALAL", M: "MUSHBOOH", X: "HARAM" };
const ORIGIN = { P: "PORK", A: "ANIMAL", I: "INSECTS", L: "ALCOHOL", V: "VEGETABLE", O: "PETROLEUM", S: "SYNTHETIC", N: "MINERAL" };
const TOX = { 1: "NONE", 2: "LOW", 3: "MEDIUM", 4: "HIGH", 5: "HIGH" };

const PORK_WORDS = ["pork", "porcine", "pig", "swine", "lard", "schwein", "schweine", "porc", "porcin", "cerdo", "porcino", "maiale", "suino", "domuz", "خنزير", "الخنزير"];
const HALAL_WORDS = ["halal", "zabiha", "zabihah", "dhabiha", "حلال", "helal"];
const PLANT_WORDS = ["vegetable", "plant", "plant-based", "plant origin", "vegetable origin", "microbial", "fungal", "bacterial", "non-animal", "synthetic",
  "pflanzlich", "mikrobiell", "végétal", "végétale", "microbien", "microbienne", "نباتي", "ميكروبي", "bitkisel", "mikrobiyal", "vegetal", "microbiano", "vegetale", "microbico",
  "palm", "soya", "soy", "sunflower", "rapeseed", "coconut", "palme", "tournesol", "colza", "sonnenblume", "raps"];
const FISH_WORDS = ["fish", "marine", "fisch", "poisson", "سمك", "balık", "pescado", "pesce"];
const SRC_GUIDE = "Halal certification guidelines (IFANCA, JAKIM MS1500, GSO 2055-1) and published halal additive guides.";

// ---------------------------------------------------------------- read additives.psv
function readAdditiveRows() {
  return fs.readFileSync(ADDITIVES_PSV, "utf8").split(/\r?\n/).map((l) => l.trim()).filter((l) => l && !l.startsWith("#")).map((line) => {
    const p = line.split("|");
    return { code: p[0], name: p[1], cat: p[2], status: p[3], origin: p[4], tox: Number(p[5]), note: p[6] || "" };
  });
}

// E-number names that are too generic to be matched as free text (they are still matched by code).
const NO_NAME_ALIAS = new Set(["E123", "E173", "E174", "E175", "E290", "E938", "E939", "E941", "E942", "E943a", "E943b", "E944", "E948", "E949", "E1510", "E428", "E460"]);

// Extra names labels use for E-numbers (EN / DE / FR / AR / TR / ES / IT).
const EXTRA = {
  E100: ["curcumin", "kurkumin", "curcumine", "كركمين"],
  E120: [],
  E150a: ["caramel colour", "caramel color", "zuckerkulör", "colorant caramel", "كراميل"],
  E150d: ["caramel colour iv", "sulphite ammonia caramel"],
  E160a: ["beta-carotene", "beta carotene", "betacarotin", "bêta-carotène", "بيتا كاروتين"],
  E160b: ["annatto", "annatto extract", "rocou", "أناتو"],
  E160c: ["paprika extract", "paprikaextrakt", "extrait de paprika", "oleoresin paprika"],
  E162: ["beetroot red", "betanin", "rote bete", "rouge de betterave"],
  E170: ["calcium carbonate", "calciumcarbonat", "carbonate de calcium", "كربونات الكالسيوم"],
  E171: ["titanium dioxide", "titandioxid", "dioxyde de titane", "dióxido de titanio", "biossido di titanio", "ثاني أكسيد التيتانيوم"],
  E202: ["potassium sorbate", "kaliumsorbat", "sorbate de potassium", "sorbato potásico", "sorbato di potassio", "سوربات البوتاسيوم"],
  E211: ["sodium benzoate", "natriumbenzoat", "benzoate de sodium", "benzoato sódico", "benzoato di sodio", "بنزوات الصوديوم"],
  E250: ["sodium nitrite", "natriumnitrit", "nitrite de sodium", "nitrito sódico", "nitrito di sodio", "نتريت الصوديوم"],
  E300: ["ascorbic acid", "vitamin c", "ascorbinsäure", "acide ascorbique", "ácido ascórbico", "acido ascorbico", "حمض الأسكوربيك"],
  E322: ["lecithin", "lecithins", "soy lecithin", "soya lecithin", "sunflower lecithin", "lezithin", "sojalecithin", "lécithine", "lécithines", "lécithine de soja", "lecitina", "lecitina de soja", "lecitina di soia", "lesitin", "soya lesitini", "ليسيثين", "ليسيثين الصويا"],
  E330: ["citric acid", "citronensäure", "acide citrique", "ácido cítrico", "acido citrico", "sitrik asit", "حمض الستريك", "حامض الليمون"],
  E334: ["tartaric acid", "weinsäure", "acide tartrique", "ácido tartárico", "acido tartarico", "حمض الطرطريك"],
  E336: ["weinstein", "crème de tartre"],
  E406: ["agar", "agar-agar", "agar agar", "أجار"],
  E407: ["carrageenan", "carrageen", "carraghénane", "carraghénanes", "carragenina", "carragenano", "karragenan", "كاراجينان"],
  E410: ["locust bean gum", "carob bean gum", "johannisbrotkernmehl", "farine de graines de caroube", "goma garrofín", "صمغ الخروب"],
  E412: ["guar gum", "guarkernmehl", "gomme de guar", "goma guar", "farina di semi di guar", "guar sakızı", "صمغ الغوار"],
  E414: ["gum arabic", "acacia gum", "gummi arabicum", "gomme arabique", "goma arábiga", "gomma arabica", "صمغ عربي", "الصمغ العربي"],
  E415: ["xanthan gum", "xanthan", "gomme xanthane", "goma xantana", "gomma xantana", "ksantan sakızı", "صمغ الزانثان"],
  E420: ["sorbitol", "sorbit", "سوربيتول"],
  E422: ["glycerin", "glycerine", "glycerol", "glyzerin", "glycérine", "glicerina", "gliserin", "جليسرين", "جلسرين"],
  E440: ["pectin", "pectins", "pektin", "pectine", "pectina", "بكتين"],
  E441: [],
  E471: ["mono- and diglycerides of fatty acids", "mono- and diglycerides", "mono and diglycerides", "mono- & diglycerides", "monoglycerides", "diglycerides", "mono-diglycerides", "mono- und diglyceride von speisefettsäuren", "mono- und diglyceride", "mono- et diglycérides d'acides gras", "mono- et diglycérides", "monoglicéridos y diglicéridos de ácidos grasos", "mono- e digliceridi degli acidi grassi", "yağ asitlerinin mono ve digliseritleri", "أحادي وثنائي الجليسريدات", "أحادي وثنائي جليسريد الأحماض الدهنية"],
  E472e: ["datem", "diacetyl tartaric acid esters of mono- and diglycerides"],
  E476: ["pgpr", "polyglycerol polyricinoleate", "polyglycerin-polyricinoleat"],
  E481: ["sodium stearoyl lactylate", "sodium stearoyl-2-lactylate", "natriumstearoyl-2-lactylat"],
  E500: ["baking soda", "sodium bicarbonate", "sodium hydrogen carbonate", "natron", "natriumhydrogencarbonat", "bicarbonate de sodium", "bicarbonato de sodio", "bicarbonato di sodio", "kabartma tozu", "بيكربونات الصوديوم"],
  E503: ["ammonium bicarbonate", "ammonium hydrogen carbonate", "hirschhornsalz", "bicarbonate d'ammonium"],
  E551: ["silicon dioxide", "silica", "siliciumdioxid", "dioxyde de silicium", "ثاني أكسيد السيليكون"],
  E570: ["stearic acid", "stearinsäure", "acide stéarique", "ácido esteárico", "acido stearico", "حمض الستياريك"],
  E572: ["magnesium stearate", "magnesiumstearat", "stéarate de magnésium", "estearato de magnesio", "ستيرات المغنيسيوم"],
  E621: ["monosodium glutamate", "msg", "mononatriumglutamat", "glutamate monosodique", "glutamato monosódico", "glutammato monosodico", "monosodyum glutamat", "غلوتامات أحادية الصوديوم", "جلوتامات أحادي الصوديوم"],
  E627: ["disodium guanylate", "dinatriumguanylat", "guanylate disodique"],
  E631: ["disodium inosinate", "dinatriuminosinat", "inosinate disodique"],
  E635: ["disodium 5'-ribonucleotides", "disodium ribonucleotides", "dinatrium-5'-ribonucleotid"],
  E901: ["beeswax", "bees wax", "bienenwachs", "cire d'abeille", "cera de abejas", "cera d'api", "شمع العسل"],
  E903: ["carnauba wax", "carnauba", "carnaubawachs", "cire de carnauba", "cera carnauba", "cera di carnauba", "شمع الكرنوبا"],
  E904: [],
  E920: ["l-cysteine", "cysteine", "l-cystein", "cystéine", "cisteína", "سيستئين"],
  E951: ["aspartame", "aspartam", "أسبارتام"],
  E955: ["sucralose", "سكرالوز"],
  E960: ["stevia", "steviol glycosides", "steviolglycoside", "glycosides de stéviol", "ستيفيا"],
  E967: ["xylitol", "xylit", "زيليتول"],
  E968: ["erythritol", "erythrit", "érythritol", "إريثريتول"],
  E1105: ["lysozyme", "lysozym", "lisozima"],
  E1422: ["acetylated distarch adipate"],
  E1442: ["hydroxypropyl distarch phosphate"],
  E1520: ["propylene glycol", "propylenglykol", "propylène glycol", "propilenglicol", "بروبيلين جلايكول"],
};

// EU authorisation (Regulation (EC) No 1333/2008 Annex II) and US FDA status, only where known.
const EU_NOT_AUTHORISED = new Set(["E128", "E171"]);
const US_NOT_PERMITTED = new Set(["E104", "E122", "E123", "E124", "E128", "E131", "E142", "E151", "E155", "E180"]);
const US_PHASED_OUT = new Set(["E127"]);

function aliasesFromName(row) {
  if (NO_NAME_ALIAS.has(row.code)) return [];
  const base = row.name.replace(/\([^)]*\)/g, " ");
  const inParens = [...row.name.matchAll(/\(([^)]*)\)/g)].map((m) => m[1]).filter((s) => !/^old code$/i.test(s) && !/^vitamin/i.test(s) && s.length > 3);
  return [...base.split(/, +/), ...inParens].map((s) => s.trim().toLowerCase()).filter((s) => s.length >= 4);
}

function explanationFor(row) {
  if (row.note) return row.note;
  switch (row.origin) {
    case "V": return "Of plant origin.";
    case "N": return "Of mineral origin.";
    case "S": return "Produced by chemical synthesis.";
    case "O": return "Produced from petroleum.";
    case "A": return "Can be of animal origin.";
    default: return "";
  }
}

function eRule(row) {
  const animal = row.origin === "A" || row.origin === "P";
  const doubtful = row.status === "M";
  const reg = {};
  reg.EU = EU_NOT_AUTHORISED.has(row.code) ? "NOT_AUTHORISED" : "APPROVED";
  if (US_NOT_PERMITTED.has(row.code)) reg.US = "NOT_PERMITTED";
  if (US_PHASED_OUT.has(row.code)) reg.US = "BEING_PHASED_OUT";
  const en = [...new Set([...aliasesFromName(row), ...(EXTRA[row.code] || []).filter((s) => /^[\x00-\x7F]*$/.test(s))])];
  const other = (EXTRA[row.code] || []).filter((s) => !/^[\x00-\x7F]*$/.test(s));
  return {
    id: row.code.toLowerCase(),
    code: row.code,
    canonicalName: row.name,
    category: row.origin === "I" ? "INSECT" : row.origin === "L" ? "ALCOHOL" : "ADDITIVE",
    aliases: { en, other },
    defaultStatus: STATUS[row.status],
    madhabOverrides: {},
    haramModifiers: animal || doubtful ? PORK_WORDS : [],
    doubtModifiers: [],
    safeModifiers: animal || doubtful ? [...HALAL_WORDS, ...PLANT_WORDS] : [],
    // Plant/vegan tags clear doubts about animal origin, never about alcohol or insects.
    veganResolvesToHalal: doubtful && row.origin !== "L" && row.origin !== "I" && !/tartar|tartr|wine/i.test(row.name + row.note),
    toxicityLevel: TOX[row.tox],
    regulatoryStatus: reg,
    explanation: explanationFor(row),
    source: SRC_GUIDE,
    origin: ORIGIN[row.origin],
    functionalClass: row.cat,
  };
}

function ingredientRule([id, category, status, name, aliases, opt = {}]) {
  const flat = Object.values(aliases).flat().map((s) => s.toLowerCase().trim());
  return {
    id,
    code: opt.code || null,
    canonicalName: name,
    category,
    aliases,
    defaultStatus: STATUS[status],
    madhabOverrides: Object.fromEntries(Object.entries(opt.madhab || {}).map(([k, v]) => [k, STATUS[v]])),
    haramModifiers: opt.haram || [],
    doubtModifiers: opt.doubt || [],
    safeModifiers: opt.safe || [],
    veganResolvesToHalal: opt.vegan === true,
    toxicityLevel: "NONE",
    regulatoryStatus: {},
    explanation: opt.note || "",
    source: opt.src || SRC_GUIDE,
    origin: category === "ALCOHOL" ? "ALCOHOL" : category === "INSECT" ? "INSECTS" : null,
    functionalClass: null,
    _flat: flat,
  };
}

function mergeAliases(target, extra) {
  for (const [lang, list] of Object.entries(extra)) target[lang] = [...new Set([...(target[lang] || []), ...list])];
}

// ---------------------------------------------------------------- build
const rows = readAdditiveRows();

const byCode = new Map();
const rules = [];
for (const row of rows) {
  const r = eRule(row);
  const { en, other } = r.aliases;
  r.aliases = { en, other };
  byCode.set(row.code, r);
  rules.push(r);
}

for (const entry of ingredients) {
  const r = ingredientRule(entry);
  delete r._flat;
  const target = r.code && byCode.get(r.code);
  if (target) {
    // Named form of an E-number (gelatine, carmine, shellac): merge into the E-number rule.
    mergeAliases(target.aliases, r.aliases);
    target.category = r.category;
    target.defaultStatus = r.defaultStatus;
    target.madhabOverrides = r.madhabOverrides;
    target.haramModifiers = r.haramModifiers;
    target.doubtModifiers = r.doubtModifiers;
    target.safeModifiers = r.safeModifiers;
    target.veganResolvesToHalal = r.veganResolvesToHalal;
    if (r.explanation) target.explanation = r.explanation;
    target.source = r.source;
    if (r.code === "E441") {
      const old = byCode.get("E428");
      Object.assign(old, { category: target.category, defaultStatus: target.defaultStatus, haramModifiers: target.haramModifiers, doubtModifiers: target.doubtModifiers, safeModifiers: target.safeModifiers, veganResolvesToHalal: target.veganResolvesToHalal, explanation: target.explanation });
    }
    continue;
  }
  rules.push(r);
}

// ---------------------------------------------------------------- localisation (version 2)
// Display names per language and the key of the short translated explanation.
const OLD_LANGS = ["es", "fr", "ar", "de", "it", "tr"];
const isCjk = (s) => /[぀-ヿ一-鿿]/.test(s);
const aliasOk = (s) => (isCjk(s) ? s.length >= 2 : s.length >= 3);
const capital = (s) => (/^[a-zà-ÿ]/.test(s) ? s.charAt(0).toUpperCase() + s.slice(1) : s);
const stripCode = (code, s) => s.replace(new RegExp("^\\s*" + code + "\\s*[-–:]\\s*", "i"), "").trim();

// Halal / pork words in the newly supported languages, added wherever a rule already checks them.
const EXTRA_HALAL = ["халяль", "ハラール", "清真", "हलाल", "হালাল", "halal", "حلال"];
const EXTRA_PORK = ["свиной", "свинина", "свиное", "свиная", "豚", "猪", "सूअर", "শূকর", "babi", "سور", "خوک", "nguruwe", "derri", "alade", "porco", "varkens"];
// Stated sources that settle a doubtful animal ingredient, in the newer languages.
const EXTRA_FISH = ["рыбный", "рыбная", "рыбий", "рыбы", "魚", "鱼", "मछली", "মাছ", "মাছের", "ikan", "مچھلی", "ماهی", "samaki", "peshku", "peshk", "kifi", "peixe", "vis"];
const EXTRA_BEEF = ["говяжий", "говяжья", "говяжье", "говядина", "牛", "गोमांस", "गाय", "গরু", "গরুর", "sapi", "lembu", "گائے", "بیف", "گاو", "گاوی", "ng'ombe", "lope", "viçi", "shanu", "bovina", "bovino", "rund", "runder"];
const EXTRA_PLANT = ["растительный", "растительная", "растительное", "植物", "植物性", "वनस्पति", "উদ্ভিজ্জ", "nabati", "نباتاتی", "گیاهی", "mimea", "bimor", "bimore", "tsirrai", "vegetal", "plantaardig", "sayuran"];

const addAlias = (r, lang, n) => {
  if (n && !NO_NAME_ALIAS.has(r.code) && aliasOk(n)) (r.aliases[lang] = r.aliases[lang] || []).push(n.toLowerCase());
};

for (const r of rules) {
  const names = {};
  if (r.code) {
    // 1. Open Food Facts taxonomy (official EU names), unless it means another substance than the rule.
    const tax = eNames.OFF_IGNORE.has(r.code) ? {} : offNames.names[r.code] || {};
    for (const [lang, v] of Object.entries(tax)) {
      if (lang === "en") continue;
      const n = stripCode(r.code, v);
      if (n) names[lang] = capital(n);
      // Taxonomy names are also matched in ingredient lists (not for codes whose name is too generic).
      addAlias(r, lang, n);
    }
    // 2. Hand-written names of the haram/doubtful codes: displayed and matched.
    const extra = { ...(eNames.EXTRA[r.code] || {}) };
    const row = eNames.NAMES[r.code];
    if (row) eNames.LANGS.forEach((lang, i) => (extra[lang] = row[i]));
    for (const [lang, n] of Object.entries(extra)) {
      if (names[lang]) continue;
      names[lang] = n;
      addAlias(r, lang, n);
    }
    // 3. Hand-written names of common additives, then Wikidata labels: display only. A Wikidata label
    //    identical to an English name is an untranslated copy, not a translation.
    for (const [lang, n] of Object.entries(commonNames[r.code] || {})) {
      if (!names[lang]) names[lang] = n;
    }
    const norm = (s) => s.toLowerCase().replace(/[^a-z0-9]/g, "");
    const english = new Set([r.canonicalName, stripCode(r.code, (offNames.names[r.code] || {}).en || ""), ...(r.aliases.en || [])].map(norm));
    for (const [lang, n] of Object.entries(wikidata[r.code] || {})) {
      if (!names[lang] && !english.has(norm(n))) names[lang] = capital(n);
    }
  } else {
    for (const lang of OLD_LANGS) {
      const first = (r.aliases[lang] || [])[0];
      if (first) names[lang] = capital(first);
    }
    const row = newNames.NAMES[r.id];
    if (!row) throw new Error("no new-language names for " + r.id);
    newNames.LANGS.forEach((lang, i) => {
      names[lang] = row[i];
      if (r.defaultStatus === "HALAL") return; // display only: avoids false matches on everyday words
      row[i].split(" / ").map((p) => p.replace(/\([^)]*\)/g, "").trim().toLowerCase()).filter(aliasOk)
        .forEach((p) => (r.aliases[lang] = r.aliases[lang] || []).push(p));
    });
  }
  r.names = names;
  r.explanationKey = explanationKey(r);
  if (r.haramModifiers.includes("pork")) r.haramModifiers = [...new Set([...r.haramModifiers, ...EXTRA_PORK])];
  if (r.safeModifiers.includes("halal")) r.safeModifiers = [...new Set([...r.safeModifiers, ...EXTRA_HALAL])];
  if (r.safeModifiers.includes("fish")) r.safeModifiers = [...new Set([...r.safeModifiers, ...EXTRA_FISH])];
  if (r.safeModifiers.includes("vegetable") || r.safeModifiers.includes("plant")) r.safeModifiers = [...new Set([...r.safeModifiers, ...EXTRA_PLANT])];
  if (r.doubtModifiers.includes("beef")) r.doubtModifiers = [...new Set([...r.doubtModifiers, ...EXTRA_BEEF])];
}

function explanationKey(r) {
  const id = r.id;
  if (["pork", "lard", "bacon", "ham", "pork_gelatin", "pork_rind", "wild_boar", "guanciale", "pork_sausage", "lard_flavour"].includes(id)) return "exp_pork";
  if (id === "blood" || id === "blood_sausage") return "exp_blood";
  if (id === "e441" || id === "e428") return "exp_gelatine";
  if (id === "beef_gelatin") return "exp_beef_gelatine";
  if (id === "fish_gelatin") return "exp_fish_gelatine";
  if (id === "e120") return "exp_carmine";
  if (id === "e904") return "exp_shellac";
  if (id === "vinegar") return "exp_vinegar";
  if (id === "vanilla_extract") return "exp_vanilla";
  if (id === "soy_sauce") return "exp_soy_sauce";
  if (id === "rennet" || id === "animal_rennet_cheese") return "exp_rennet";
  if (["natural_flavouring", "rum_flavouring", "mirin_flavour"].includes(id)) return "exp_flavouring";
  if (id === "e542" || id === "bone_char") return "exp_bone";
  if (["e334", "e335", "e336", "e337", "e353", "e354"].includes(id)) return "exp_wine_byproduct";
  if (/^e6(2[6-9]|3[0-5])$/.test(id)) return "exp_nucleotides";
  if (["e160a", "e160e", "e161g"].includes(id)) return "exp_carrier";
  if (r.category === "ALCOHOL") return r.defaultStatus === "HARAM" ? "exp_alcohol" : "exp_fermented";
  if (r.category === "INSECT") return r.defaultStatus === "HARAM" ? "exp_insect" : r.defaultStatus === "HALAL" ? "exp_bee" : "exp_insect_doubt";
  if (r.category === "SEAFOOD") return r.madhabOverrides && Object.keys(r.madhabOverrides).length ? "exp_seafood_schools" : r.defaultStatus === "HALAL" ? "exp_fish" : "exp_animal_origin";
  if (r.category === "MEAT") {
    if (r.defaultStatus === "HARAM") return "exp_forbidden_animal";
    if (r.defaultStatus === "MUSHBOOH") return id.includes("flavour") ? "exp_meat_flavouring" : ["meat", "beef", "veal", "lamb", "goat_meat", "chicken", "turkey_meat", "duck", "poultry", "rabbit", "horse_meat", "venison", "camel", "buffalo", "ostrich", "game_birds", "kangaroo", "sausage", "salami", "pepperoni", "chorizo", "mortadella", "hot_dog", "pastrami", "kebab_meat", "pate", "offal", "meat_extract"].includes(id) ? "exp_meat" : "exp_animal_origin";
    return "exp_permissible";
  }
  if (r.category === "DAIRY_ENZYME") return r.defaultStatus === "MUSHBOOH" ? "exp_enzyme" : "exp_dairy";
  if (r.category === "FLAVORING") return r.defaultStatus === "HALAL" ? "exp_permissible" : r.defaultStatus === "HARAM" ? "exp_generic_haram" : "exp_flavouring";
  // Additives and other ingredients
  if (r.defaultStatus === "MUSHBOOH") return "exp_animal_origin";
  if (r.defaultStatus === "HARAM") return "exp_generic_haram";
  switch (r.origin) {
    case "VEGETABLE": return "exp_plant";
    case "MINERAL": return "exp_mineral";
    case "SYNTHETIC": return "exp_synthetic";
    case "PETROLEUM": return "exp_petroleum";
    case "ANIMAL": return "exp_animal_ok";
    default: return "exp_permissible";
  }
}

// Clean aliases: lowercase, de-duplicate, drop empty languages; an alias may belong to one rule only.
const owner = new Map();
for (const r of rules) {
  for (const lang of Object.keys(r.aliases)) {
    const list = [...new Set(r.aliases[lang].map((s) => s.toLowerCase().trim()).filter(Boolean))].filter((s) => {
      const prev = owner.get(s);
      if (prev && prev !== r.id) {
        console.warn(`alias "${s}" of ${r.id} already used by ${prev}; skipped`);
        return false;
      }
      owner.set(s, r.id);
      return true;
    });
    if (list.length) r.aliases[lang] = list; else delete r.aliases[lang];
  }
}

const ids = new Set();
for (const r of rules) {
  if (ids.has(r.id)) throw new Error("duplicate id " + r.id);
  ids.add(r.id);
}

const eCount = rules.filter((r) => r.code).length;
const nonE = rules.length - eCount;
fs.mkdirSync(ASSETS, { recursive: true });
fs.writeFileSync(path.join(ASSETS, "halal_rules.json"), JSON.stringify({ version: RULES_VERSION, rules }, null, 0) + "\n");
fs.writeFileSync(path.join(ASSETS, "halal_certifiers.json"), JSON.stringify({ version: 2, certifiers }, null, 1) + "\n");
console.log(`halal_rules.json: ${rules.length} rules (${eCount} E-numbers, ${nonE} ingredients); halal_certifiers.json: ${certifiers.length}`);
