#!/usr/bin/env node
// Merges tools/i18n/strings/<lang>.json into app/src/main/res/values-<lang>/strings.xml.
// - Keys already present in a strings.xml are kept (translations are only added, never overwritten)
//   unless --overwrite is given.
// - Placeholders (%1$s, %2$d...) must match the English text, otherwise the build stops.
// Run from the project root:  node tools/i18n/build_strings.js [--overwrite]
const fs = require("fs");
const path = require("path");

const ROOT = path.resolve(__dirname, "..", "..");
const RES = path.join(ROOT, "app/src/main/res");
const SRC = path.join(__dirname, "strings");
const overwrite = process.argv.includes("--overwrite");

// Android resource folder per app language code (Indonesian uses the legacy code "in").
const folder = (lang) => (lang === "en" ? "values" : lang === "id" ? "values-in" : `values-${lang}`);

const escape = (t) =>
  t.replace(/\\/g, "\\\\").replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
    .replace(/'/g, "\\'").replace(/"/g, '\\"').replace(/\n/g, "\\n").replace(/^([@?])/, "\\$1");

const unescape = (t) =>
  t.replace(/\\n/g, "\n").replace(/\\'/g, "'").replace(/\\"/g, '"').replace(/&lt;/g, "<").replace(/&gt;/g, ">").replace(/&amp;/g, "&").replace(/\\\\/g, "\\");

function readXml(file) {
  const map = new Map();
  if (!fs.existsSync(file)) return map;
  const xml = fs.readFileSync(file, "utf8");
  for (const m of xml.matchAll(/<string name="([^"]+)"([^>]*)>([\s\S]*?)<\/string>/g)) map.set(m[1], { attrs: m[2], text: unescape(m[3]) });
  return map;
}

const placeholders = (t) => (t.match(/%\d\$[sd]/g) || []).sort().join(",");

const english = readXml(path.join(RES, "values/strings.xml"));
// English additions first, so the other languages can be checked against them.
const order = fs.readdirSync(SRC).filter((f) => f.endsWith(".json")).map((f) => f.replace(".json", "")).sort((a, b) => (a === "en" ? -1 : b === "en" ? 1 : a.localeCompare(b)));

for (const lang of order) {
  const add = JSON.parse(fs.readFileSync(path.join(SRC, `${lang}.json`), "utf8"));
  const file = path.join(RES, folder(lang), "strings.xml");
  const current = readXml(file);
  let added = 0;
  for (const [key, text] of Object.entries(add)) {
    if (typeof text !== "string" || !text.trim()) throw new Error(`${lang}: empty text for ${key}`);
    const en = lang === "en" ? text : english.get(key)?.text;
    if (en === undefined) throw new Error(`${lang}: unknown key ${key}`);
    if (placeholders(en) !== placeholders(text)) throw new Error(`${lang}: placeholders of ${key} differ from English (${placeholders(en)} vs ${placeholders(text)})`);
    if (current.has(key) && !overwrite) continue;
    current.set(key, { attrs: current.get(key)?.attrs ?? "", text });
    added++;
  }
  if (lang === "en") for (const [k, v] of current) english.set(k, v);
  // Keep the English key order so files stay comparable.
  const keys = lang === "en" ? [...current.keys()] : [...english.keys()].filter((k) => current.has(k)).concat([...current.keys()].filter((k) => !english.has(k)));
  const body = keys.map((k) => `    <string name="${k}"${current.get(k).attrs}>${escape(current.get(k).text)}</string>`).join("\n");
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, `<?xml version="1.0" encoding="utf-8"?>\n<resources>\n${body}\n</resources>\n`);
  const missing = [...english.keys()].filter((k) => !current.has(k) && !english.get(k).attrs.includes('translatable="false"'));
  console.log(`${folder(lang).padEnd(10)} +${String(added).padStart(3)}  total ${current.size}${missing.length ? `  MISSING ${missing.length}: ${missing.slice(0, 8).join(", ")}` : ""}`);
}
