// Builds wikidata_enumber_labels.json: display names of E-numbers (Wikidata property P628) in the app
// languages, used only where neither the Open Food Facts taxonomy nor enumber_names.js has a name.
// Wikidata labels are CC0.
//
// 1. Download (any generic User-Agent):
//    curl -G https://query.wikidata.org/sparql -H "Accept: application/sparql-results+json" \
//      --data-urlencode "query=SELECT ?e ?lang ?label WHERE { ?item wdt:P628 ?e . ?item rdfs:label ?label .
//        BIND(LANG(?label) AS ?lang) FILTER(?lang IN (\"es\",\"fr\",\"ar\",\"de\",\"it\",\"tr\",\"ru\",\"ja\",\"zh\",\"zh-hans\",
//        \"zh-cn\",\"hi\",\"pt\",\"nl\",\"bn\",\"id\",\"ur\",\"ms\",\"sw\",\"sq\",\"fa\",\"ha\")) }" -o raw.json
// 2. node wikidata_labels.js raw.json
const fs = require("fs");
const path = require("path");

const raw = JSON.parse(fs.readFileSync(process.argv[2], "utf8")).results.bindings;
// Scripts whose labels must not be plain Latin (that would be an untranslated English label).
const NON_LATIN = new Set(["ar", "fa", "ur", "ru", "ja", "zh", "hi", "bn"]);
const ASCII_ONLY = /^[ -~]*$/;

const byCode = {};
for (const b of raw) {
  let code = b.e.value.replace(/\s/g, "").toUpperCase();
  if (!/^E?\d{3,4}[A-Z]?(\([IVX]+\))?$/.test(code)) continue;
  if (!code.startsWith("E")) code = "E" + code;
  // Simplified Chinese ("zh-hans", "zh-cn") is kept apart and preferred over plain "zh".
  const lang = b.lang.value === "zh-hans" || b.lang.value === "zh-cn" ? "zhHans" : b.lang.value;
  const label = b.label.value.trim();
  if (!label || /^E\s?\d/i.test(label)) continue;
  if (NON_LATIN.has(lang === "zhHans" ? "zh" : lang) && ASCII_ONLY.test(label)) continue;
  const slot = (byCode[code] = byCode[code] || {});
  if (!slot[lang]) slot[lang] = label;
}
for (const slot of Object.values(byCode)) {
  if (slot.zhHans) slot.zh = slot.zhHans;
  delete slot.zhHans;
}

const labels = {};
for (const code of Object.keys(byCode).sort()) labels[code] = byCode[code];
fs.writeFileSync(
  path.join(__dirname, "wikidata_enumber_labels.json"),
  JSON.stringify({ source: "Wikidata (CC0), items with property P628 (E number)", labels }, null, 1) + "\n",
);
console.log("codes", Object.keys(labels).length);
