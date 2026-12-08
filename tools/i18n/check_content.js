#!/usr/bin/env node
// Checks app/src/main/assets/i18n/content_<lang>.json against the English catalog
// (app/build/content_en.json, written by LocalizationTest.writeEnglishCatalog).
// Usage: node tools/i18n/check_content.js [lang...]
const fs = require("fs");
const path = require("path");
const ROOT = path.resolve(__dirname, "..", "..");
const en = JSON.parse(fs.readFileSync(path.join(ROOT, "app/build/content_en.json"), "utf8"));
const dir = path.join(ROOT, "app/src/main/assets/i18n");
const langs = process.argv.slice(2).length ? process.argv.slice(2) : fs.readdirSync(dir).map((f) => f.replace(/^content_|\.json$/g, ""));
let bad = 0;
for (const lang of langs) {
  const file = path.join(dir, `content_${lang}.json`);
  if (!fs.existsSync(file)) { console.log(lang, "MISSING FILE"); bad++; continue; }
  let t;
  try { t = JSON.parse(fs.readFileSync(file, "utf8")); } catch (e) { console.log(lang, "INVALID JSON", e.message); bad++; continue; }
  const missing = Object.keys(en).filter((k) => !t[k] || !String(t[k]).trim());
  const extra = Object.keys(t).filter((k) => !(k in en));
  const ph = Object.keys(en).filter((k) => t[k] && (en[k].match(/%s/g) || []).length !== (t[k].match(/%s/g) || []).length);
  const ok = !missing.length && !extra.length && !ph.length;
  if (!ok) bad++;
  console.log(`${lang}: ${Object.keys(t).length}/${Object.keys(en).length}` + (missing.length ? ` missing ${missing.length}: ${missing.slice(0, 6).join(", ")}` : "") +
    (extra.length ? ` extra: ${extra.slice(0, 6).join(", ")}` : "") + (ph.length ? ` placeholder: ${ph.join(", ")}` : "") + (ok ? " OK" : ""));
}
process.exit(bad ? 1 : 0);
