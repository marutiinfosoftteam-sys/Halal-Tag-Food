#!/usr/bin/env node
// Message shown when "Take photo" (ingredient label, report photos) cannot use the camera because the
// permission was refused. Adds it to tools/i18n/strings/<lang>.json, then run build_strings.js. Column order: LANGS.
const fs = require("fs");
const path = require("path");

const LANGS = ["en", "es", "fr", "ar", "de", "it", "tr", "ru", "ja", "zh", "hi", "pt", "nl", "bn", "id", "ur", "ms", "sw", "sq", "fa", "ha"];

const ROWS = {
  camera_permission_photo: [
    "Allow camera access to take a photo.",
    "Permite el acceso a la cámara para hacer una foto.",
    "Autorisez l’appareil photo pour prendre une photo.",
    "اسمح بالوصول إلى الكاميرا لالتقاط صورة.",
    "Erlaube den Kamerazugriff für ein Foto.",
    "Consenti l’accesso alla fotocamera per scattare una foto.",
    "Fotoğraf çekmek için kamera izni verin.",
    "Разрешите доступ к камере, чтобы сделать фото.",
    "写真を撮るにはカメラを許可してください。",
    "请允许使用相机以拍照。",
    "फ़ोटो लेने के लिए कैमरा की अनुमति दें।",
    "Permita o acesso à câmara para tirar uma foto.",
    "Geef cameratoegang om een foto te maken.",
    "ছবি তুলতে ক্যামেরার অনুমতি দিন।",
    "Izinkan akses kamera untuk mengambil foto.",
    "تصویر لینے کے لیے کیمرے کی اجازت دیں۔",
    "Benarkan akses kamera untuk mengambil foto.",
    "Ruhusu kamera ili kupiga picha.",
    "Lejo kamerën për të bërë një foto.",
    "برای گرفتن عکس، اجازه دسترسی به دوربین را بدهید.",
    "Ba da izinin kyamara don ɗaukar hoto.",
  ],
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
