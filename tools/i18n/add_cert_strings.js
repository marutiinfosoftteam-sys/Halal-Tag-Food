#!/usr/bin/env node
// Strings of the Halal certification bodies screen. Adds them to tools/i18n/strings/<lang>.json,
// then run build_strings.js. Column order: LANGS.
const fs = require("fs");
const path = require("path");

const LANGS = ["en", "es", "fr", "ar", "de", "it", "tr", "ru", "ja", "zh", "hi", "pt", "nl", "bn", "id", "ur", "ms", "sw", "sq", "fa", "ha"];

const ROWS = {
  search_cert: ["Search by name, acronym or country", "Buscar por nombre, sigla o país", "Rechercher par nom, sigle ou pays", "ابحث بالاسم أو الاختصار أو البلد", "Nach Name, Kürzel oder Land suchen", "Cerca per nome, sigla o paese", "Ada, kısaltmaya veya ülkeye göre ara", "Поиск по названию, аббревиатуре или стране", "名称・略称・国名で検索", "按名称、缩写或国家搜索", "नाम, संक्षिप्त नाम या देश से खोजें", "Pesquisar por nome, sigla ou país", "Zoeken op naam, afkorting of land", "নাম, সংক্ষিপ্ত রূপ বা দেশ দিয়ে খুঁজুন", "Cari berdasarkan nama, singkatan, atau negara", "نام، مخفف یا ملک سے تلاش کریں", "Cari mengikut nama, akronim atau negara", "Tafuta kwa jina, kifupi au nchi", "Kërko sipas emrit, shkurtesës ose shtetit", "جستجو با نام، کوته‌نوشت یا کشور", "Nema ta suna, gajerar suna ko ƙasa"],
  cert_count: ["Certification bodies: %1$d", "Organismos de certificación: %1$d", "Organismes de certification : %1$d", "هيئات الاعتماد: %1$d", "Zertifizierungsstellen: %1$d", "Enti di certificazione: %1$d", "Sertifikasyon kuruluşları: %1$d", "Органы сертификации: %1$d", "認証機関：%1$d", "认证机构：%1$d", "प्रमाणन संस्थाएँ: %1$d", "Organismos de certificação: %1$d", "Certificeringsinstanties: %1$d", "সার্টিফিকেশন সংস্থা: %1$d", "Lembaga sertifikasi: %1$d", "سرٹیفکیشن ادارے: %1$d", "Badan pensijilan: %1$d", "Mashirika ya uthibitisho: %1$d", "Organe certifikimi: %1$d", "نهادهای صدور گواهی: %1$d", "Hukumomin ba da shaida: %1$d"],
  website: ["Website", "Sitio web", "Site web", "الموقع", "Website", "Sito web", "Web sitesi", "Сайт", "ウェブサイト", "网站", "वेबसाइट", "Site", "Website", "ওয়েবসাইট", "Situs web", "ویب سائٹ", "Laman web", "Tovuti", "Faqja", "وب‌سایت", "Shafin yanar gizo"],
};

const DIR = path.join(__dirname, "strings");
for (const [i, lang] of LANGS.entries()) {
  const file = path.join(DIR, `${lang}.json`);
  const data = fs.existsSync(file) ? JSON.parse(fs.readFileSync(file, "utf8")) : {};
  for (const [key, row] of Object.entries(ROWS)) {
    if (row.length !== LANGS.length) throw new Error(`${key}: ${row.length} columns`);
    data[key] = row[i];
  }
  fs.writeFileSync(file, JSON.stringify(data, null, 2) + "\n");
}
console.log(`added ${Object.keys(ROWS).length} keys to ${LANGS.length} languages`);
