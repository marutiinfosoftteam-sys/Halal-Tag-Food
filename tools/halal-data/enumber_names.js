// Names of the non-halal (haram / doubtful) E-numbers in the app languages that the Open Food Facts
// additives taxonomy does not cover. These are matched in ingredient lists too (except NO_NAME_ALIAS
// codes), so a label printed in any app language is recognised. Only missing languages are filled:
// existing taxonomy names (official EU names for es/fr/de/it/pt/nl) are kept.
// Row order: LANGS.

const LANGS = ["ar", "tr", "ru", "ja", "zh", "hi", "bn", "id", "ur", "ms", "sw", "sq", "fa", "ha"];

const row = (...names) => {
  if (names.length !== LANGS.length) throw new Error("bad row: " + names[0]);
  return names;
};

// "<acid> esters of mono- and diglycerides of fatty acids" (E472a-d), acid name given per language.
const MDG = [
  (a) => `إسترات ${a} للجليسريدات الأحادية والثنائية`,
  (a) => `Mono- ve digliseritlerin ${a} esterleri`,
  (a) => `Эфиры моно- и диглицеридов и ${a}`,
  (a) => `${a}モノグリセリド`,
  (a) => `${a}单甘油酯和双甘油酯`,
  (a) => `मोनो- और डाइग्लिसराइड के ${a} एस्टर`,
  (a) => `মনো- ও ডাইগ্লিসারাইডের ${a} এস্টার`,
  (a) => `Ester ${a} dari mono- dan digliserida`,
  (a) => `مونو اور ڈائی گلیسرائیڈز کے ${a} ایسٹرز`,
  (a) => `Ester ${a} mono- dan digliserida`,
  (a) => `Esta za ${a} za mono- na digliseridi`,
  (a) => `Esterët e ${a} të mono- dhe digliceridëve`,
  (a) => `استرهای ${a} مونو و دی‌گلیسریدها`,
  (a) => `${a} esters na mono- da diglycerides`,
];
const mdg = (...acids) => row(...acids.map((a, i) => MDG[i](a)));

// Polysorbate N (E432-E436).
const polysorbate = (n) => row(`بولي سوربات ${n}`, `Polisorbat ${n}`, `Полисорбат ${n}`, `ポリソルベート${n}`, `聚山梨酯${n}`,
  `पॉलीसॉर्बेट ${n}`, `পলিসরবেট ${n}`, `Polisorbat ${n}`, `پولی سوربیٹ ${n}`, `Polisorbat ${n}`, `Polisobeti ${n}`,
  `Polisorbat ${n}`, `پلی‌سوربات ${n}`, `Polysorbate ${n}`);

const GELATINE = row("جيلاتين", "Jelatin", "Желатин", "ゼラチン", "明胶", "जिलेटिन", "জেলাটিন", "Gelatin", "جیلاٹن", "Gelatin",
  "Jelatini", "Xhelatinë", "ژلاتین", "Jelatin");

const NAMES = {
  E120: row("كارمين", "Karmin", "Кармин", "コチニール色素", "胭脂红", "कारमाइन", "কারমাইন", "Karmin", "کارمائن", "Karmin", "Karmini", "Karmin", "کارمین", "Carmine"),
  E153: row("كربون نباتي", "Bitkisel karbon", "Растительный уголь", "植物炭末色素", "植物炭黑", "वनस्पति कार्बन", "উদ্ভিজ্জ কার্বন", "Karbon nabati", "نباتاتی کاربن", "Karbon sayuran", "Kaboni ya mimea", "Karbon bimor", "کربن گیاهی", "Gawayin tsirrai"),
  E160a: row("كاروتينات", "Karotenler", "Каротины", "カロテン", "胡萝卜素", "कैरोटीन", "ক্যারোটিন", "Karoten", "کیروٹین", "Karotena", "Karotini", "Karotene", "کاروتن‌ها", "Carotene"),
  E160e: row("بيتا-أبو-8'-كاروتينال", "Beta-apo-8'-karotenal", "Бета-апо-8'-каротиналь", "β-アポ-8'-カロテナール", "β-阿朴-8'-胡萝卜素醛", "बीटा-एपो-8'-कैरोटेनल", "বিটা-অ্যাপো-8'-ক্যারোটেনাল", "Beta-apo-8'-karotenal", "بیٹا-ایپو-8'-کیروٹینال", "Beta-apo-8'-karotenal", "Beta-apo-8'-karotenali", "Beta-apo-8'-karotenal", "بتا-آپو-8'-کاروتنال", "Beta-apo-8'-carotenal"),
  E161g: row("كانثازانثين", "Kantaksantin", "Кантаксантин", "カンタキサンチン", "角黄素", "कैंथाज़ैंथिन", "ক্যান্থাজ্যান্থিন", "Kantasantin", "کینتھازینتھن", "Kantasantin", "Kanthaksanthini", "Kantaksantinë", "کانتاگزانتین", "Canthaxanthin"),
  E304: row("بالميتات الأسكوربيل", "Askorbil palmitat", "Аскорбилпальмитат", "パルミチン酸アスコルビル", "抗坏血酸棕榈酸酯", "एस्कॉर्बिल पामिटेट", "অ্যাসকরবিল পালমিটেট", "Askorbil palmitat", "ایسکوربل پالمیٹیٹ", "Askorbil palmitat", "Askobili palmitati", "Askorbil palmitat", "آسکوربیل پالمیتات", "Ascorbyl palmitate"),
  E334: row("حمض الطرطريك", "Tartarik asit", "Винная кислота", "酒石酸", "酒石酸", "टार्टरिक अम्ल", "টারটারিক অ্যাসিড", "Asam tartrat", "ٹارٹرک ایسڈ", "Asid tartarik", "Asidi ya tartariki", "Acid tartarik", "اسید تارتاریک", "Tartaric acid"),
  E335: row("طرطرات الصوديوم", "Sodyum tartaratlar", "Тартраты натрия", "酒石酸ナトリウム", "酒石酸钠", "सोडियम टार्ट्रेट", "সোডিয়াম টারট্রেট", "Natrium tartrat", "سوڈیم ٹارٹریٹ", "Natrium tartrat", "Tartrati za sodiamu", "Tartratet e natriumit", "تارتارات سدیم", "Sodium tartrate"),
  E336: row("طرطرات البوتاسيوم", "Potasyum tartaratlar", "Тартраты калия", "酒石酸カリウム", "酒石酸钾", "पोटैशियम टार्ट्रेट", "পটাশিয়াম টারট্রেট", "Kalium tartrat", "پوٹاشیم ٹارٹریٹ", "Kalium tartrat", "Tartrati za potasiamu", "Tartratet e kaliumit", "تارتارات پتاسیم", "Potassium tartrate"),
  E337: row("طرطرات الصوديوم والبوتاسيوم", "Sodyum potasyum tartarat", "Тартрат калия-натрия", "酒石酸カリウムナトリウム", "酒石酸钾钠", "सोडियम पोटैशियम टार्ट्रेट", "সোডিয়াম পটাশিয়াম টারট্রেট", "Natrium kalium tartrat", "سوڈیم پوٹاشیم ٹارٹریٹ", "Natrium kalium tartrat", "Tartrati ya sodiamu na potasiamu", "Tartrat natriumi-kaliumi", "تارتارات سدیم پتاسیم", "Sodium potassium tartrate"),
  E353: row("حمض الميتاطرطريك", "Metatartarik asit", "Метавинная кислота", "メタ酒石酸", "偏酒石酸", "मेटाटार्टरिक अम्ल", "মেটাটারটারিক অ্যাসিড", "Asam metatartrat", "میٹاٹارٹرک ایسڈ", "Asid metatartarik", "Asidi ya metatartariki", "Acid metatartarik", "اسید متاتارتاریک", "Metatartaric acid"),
  E354: row("طرطرات الكالسيوم", "Kalsiyum tartarat", "Тартрат кальция", "酒石酸カルシウム", "酒石酸钙", "कैल्शियम टार्ट्रेट", "ক্যালসিয়াম টারট্রেট", "Kalsium tartrat", "کیلشیم ٹارٹریٹ", "Kalsium tartrat", "Tartrati ya kalsiamu", "Tartrat kalciumi", "تارتارات کلسیم", "Calcium tartrate"),
  E422: row("غليسرول", "Gliserol", "Глицерин", "グリセリン", "甘油", "ग्लिसरॉल", "গ্লিসারল", "Gliserol", "گلیسرول", "Gliserol", "Gliserini", "Glicerinë", "گلیسرول", "Glycerol"),
  E428: GELATINE,
  E431: row("ستيارات البولي أوكسي إيثيلين (40)", "Polioksietilen (40) stearat", "Полиоксиэтилен (40) стеарат", "ポリオキシエチレン(40)ステアレート", "聚氧乙烯(40)硬脂酸酯", "पॉलीऑक्सीएथिलीन (40) स्टीयरेट", "পলিঅক্সিইথিলিন (40) স্টিয়ারেট", "Polioksietilen (40) stearat", "پولی آکسی ایتھیلین (40) اسٹیریٹ", "Polioksietilena (40) stearat", "Polioksiethileni (40) stearati", "Polioksietilen (40) stearat", "پلی‌اکسی‌اتیلن (40) استئارات", "Polyoxyethylene (40) stearate"),
  E432: polysorbate(20),
  E433: polysorbate(80),
  E434: polysorbate(40),
  E435: polysorbate(60),
  E436: polysorbate(65),
  E441: GELATINE,
  E442: row("فوسفاتيدات الأمونيوم", "Amonyum fosfatitler", "Аммонийные фосфатиды", "アンモニウムホスファチド", "磷脂酸铵", "अमोनियम फॉस्फेटाइड", "অ্যামোনিয়াম ফসফাটাইড", "Amonium fosfatida", "امونیم فاسفیٹائیڈز", "Ammonium fosfatida", "Fosfatidi za amonia", "Fosfatide amoniumi", "فسفاتیدهای آمونیوم", "Ammonium phosphatides"),
  E470a: row("أملاح الصوديوم والبوتاسيوم والكالسيوم للأحماض الدهنية", "Yağ asitlerinin sodyum, potasyum ve kalsiyum tuzları", "Натриевые, калиевые и кальциевые соли жирных кислот", "脂肪酸のナトリウム・カリウム・カルシウム塩", "脂肪酸钠、钾、钙盐", "वसा अम्लों के सोडियम, पोटैशियम और कैल्शियम लवण", "ফ্যাটি অ্যাসিডের সোডিয়াম, পটাশিয়াম ও ক্যালসিয়াম লবণ", "Garam natrium, kalium dan kalsium dari asam lemak", "فیٹی ایسڈز کے سوڈیم، پوٹاشیم اور کیلشیم نمکیات", "Garam natrium, kalium dan kalsium asid lemak", "Chumvi za sodiamu, potasiamu na kalsiamu za asidi za mafuta", "Kripërat e natriumit, kaliumit dhe kalciumit të acideve yndyrore", "نمک‌های سدیم، پتاسیم و کلسیم اسیدهای چرب", "Gishirin sodium, potassium da calcium na fatty acids"),
  E470b: row("أملاح المغنيسيوم للأحماض الدهنية", "Yağ asitlerinin magnezyum tuzları", "Магниевые соли жирных кислот", "脂肪酸マグネシウム塩", "脂肪酸镁盐", "वसा अम्लों के मैग्नीशियम लवण", "ফ্যাটি অ্যাসিডের ম্যাগনেশিয়াম লবণ", "Garam magnesium dari asam lemak", "فیٹی ایسڈز کے میگنیشیم نمکیات", "Garam magnesium asid lemak", "Chumvi za magnesiamu za asidi za mafuta", "Kripërat e magnezit të acideve yndyrore", "نمک‌های منیزیم اسیدهای چرب", "Gishirin magnesium na fatty acids"),
  E471: row("أحادي وثنائي الجليسريدات للأحماض الدهنية", "Yağ asitlerinin mono- ve digliseritleri", "Моно- и диглицериды жирных кислот", "脂肪酸モノ・ジグリセリド", "脂肪酸单甘油酯和双甘油酯", "वसा अम्लों के मोनो- और डाइग्लिसराइड", "ফ্যাটি অ্যাসিডের মনো- ও ডাইগ্লিসারাইড", "Mono- dan digliserida asam lemak", "فیٹی ایسڈز کے مونو اور ڈائی گلیسرائیڈز", "Mono- dan digliserida asid lemak", "Mono- na digliseridi za asidi za mafuta", "Mono- dhe digliceride të acideve yndyrore", "مونو و دی‌گلیسریدهای اسیدهای چرب", "Mono- da diglycerides na fatty acids"),
  E472a: mdg("حمض الخليك", "asetik asit", "уксусной кислоты", "酢酸", "乙酸", "एसिटिक अम्ल", "অ্যাসিটিক অ্যাসিড", "asam asetat", "ایسیٹک ایسڈ", "asid asetik", "asidi asetiki", "acidit acetik", "اسید استیک", "Acetic acid"),
  E472b: mdg("حمض اللبنيك", "laktik asit", "молочной кислоты", "乳酸", "乳酸", "लैक्टिक अम्ल", "ল্যাকটিক অ্যাসিড", "asam laktat", "لیکٹک ایسڈ", "asid laktik", "asidi laktiki", "acidit laktik", "اسید لاکتیک", "Lactic acid"),
  E472c: mdg("حمض الستريك", "sitrik asit", "лимонной кислоты", "クエン酸", "柠檬酸", "साइट्रिक अम्ल", "সাইট্রিক অ্যাসিড", "asam sitrat", "سٹرک ایسڈ", "asid sitrik", "asidi sitriki", "acidit citrik", "اسید سیتریک", "Citric acid"),
  E472d: mdg("حمض الطرطريك", "tartarik asit", "винной кислоты", "酒石酸", "酒石酸", "टार्टरिक अम्ल", "টারটারিক অ্যাসিড", "asam tartrat", "ٹارٹرک ایسڈ", "asid tartarik", "asidi tartariki", "acidit tartarik", "اسید تارتاریک", "Tartaric acid"),
  E472e: row("إسترات حمض ثنائي أسيتيل الطرطريك (داتم)", "Mono- ve digliseritlerin mono- ve diasetil tartarik asit esterleri", "Эфиры моно- и диглицеридов и диацетилвинной кислоты", "ジアセチル酒石酸モノグリセリド", "双乙酰酒石酸单双甘油酯", "डाइएसिटाइल टार्टरिक अम्ल एस्टर (DATEM)", "ডাইঅ্যাসিটাইল টারটারিক অ্যাসিড এস্টার (DATEM)", "Ester asam diasetil tartrat (DATEM)", "ڈائی ایسیٹائل ٹارٹرک ایسڈ ایسٹرز (DATEM)", "Ester asid diasetil tartarik (DATEM)", "Esta za asidi diasetili tartariki (DATEM)", "Esterë të acidit diacetil tartarik (DATEM)", "استرهای اسید دی‌استیل تارتاریک (DATEM)", "DATEM (diacetyl tartaric acid esters)"),
  E472f: row("إسترات مختلطة لحمضي الخليك والطرطريك", "Karışık asetik ve tartarik asit esterleri", "Смешанные эфиры уксусной и винной кислот", "酢酸・酒石酸混合モノグリセリド", "乙酸和酒石酸混合单双甘油酯", "मिश्रित एसिटिक और टार्टरिक अम्ल एस्टर", "মিশ্র অ্যাসিটিক ও টারটারিক অ্যাসিড এস্টার", "Ester campuran asam asetat dan tartrat", "مخلوط ایسیٹک اور ٹارٹرک ایسڈ ایسٹرز", "Ester campuran asid asetik dan tartarik", "Esta mchanganyiko za asidi asetiki na tartariki", "Esterë të përzier të acidit acetik dhe tartarik", "استرهای مخلوط اسید استیک و تارتاریک", "Mixed acetic and tartaric acid esters"),
  E473: row("إسترات السكروز للأحماض الدهنية", "Yağ asitlerinin sakaroz esterleri", "Эфиры сахарозы и жирных кислот", "ショ糖脂肪酸エステル", "蔗糖脂肪酸酯", "वसा अम्लों के सुक्रोज़ एस्टर", "ফ্যাটি অ্যাসিডের সুক্রোজ এস্টার", "Ester sukrosa asam lemak", "فیٹی ایسڈز کے سکروز ایسٹرز", "Ester sukrosa asid lemak", "Esta za sukrosi za asidi za mafuta", "Esterët e sakarozës të acideve yndyrore", "استرهای ساکارز اسیدهای چرب", "Sucrose esters na fatty acids"),
  E474: row("سكروغليسريدات", "Sukrogliseritler", "Сахароглицериды", "ショ糖グリセリド", "蔗糖甘油酯", "सुक्रोग्लिसराइड", "সুক্রোগ্লিসারাইড", "Sukrogliserida", "سکروگلیسرائیڈز", "Sukrogliserida", "Sukrogliseridi", "Sukrogliceride", "ساکروگلیسریدها", "Sucroglycerides"),
  E475: row("إسترات البولي غليسرول للأحماض الدهنية", "Yağ asitlerinin poligliserol esterleri", "Эфиры полиглицерина и жирных кислот", "ポリグリセリン脂肪酸エステル", "聚甘油脂肪酸酯", "वसा अम्लों के पॉलीग्लिसरॉल एस्टर", "ফ্যাটি অ্যাসিডের পলিগ্লিসারল এস্টার", "Ester poligliserol asam lemak", "فیٹی ایسڈز کے پولی گلیسرول ایسٹرز", "Ester poligliserol asid lemak", "Esta za poligliseroli za asidi za mafuta", "Esterët e poliglicerolit të acideve yndyrore", "استرهای پلی‌گلیسرول اسیدهای چرب", "Polyglycerol esters na fatty acids"),
  E477: row("إسترات البروبان-1,2-ديول للأحماض الدهنية", "Yağ asitlerinin propan-1,2-diol esterleri", "Эфиры пропиленгликоля и жирных кислот", "プロピレングリコール脂肪酸エステル", "丙二醇脂肪酸酯", "वसा अम्लों के प्रोपेन-1,2-डायोल एस्टर", "ফ্যাটি অ্যাসিডের প্রোপেন-1,2-ডায়োল এস্টার", "Ester propana-1,2-diol asam lemak", "فیٹی ایسڈز کے پروپین-1,2-ڈائیول ایسٹرز", "Ester propana-1,2-diol asid lemak", "Esta za propani-1,2-dioli za asidi za mafuta", "Esterët e propan-1,2-diolit të acideve yndyrore", "استرهای پروپان-1,2-دیول اسیدهای چرب", "Propane-1,2-diol esters na fatty acids"),
  E481: row("ستيارويل-2-لاكتيلات الصوديوم", "Sodyum stearoil-2-laktilat", "Стеароил-2-лактилат натрия", "ステアロイル乳酸ナトリウム", "硬脂酰乳酸钠", "सोडियम स्टीयरॉयल-2-लैक्टिलेट", "সোডিয়াম স্টিয়ারয়েল-2-ল্যাকটাইলেট", "Natrium stearoil-2-laktilat", "سوڈیم اسٹیرائل-2-لیکٹائلیٹ", "Natrium stearoil-2-laktilat", "Sodiamu stearoili-2-laktilati", "Stearoil-2-laktilat natriumi", "سدیم استئاروئیل-2-لاکتیلات", "Sodium stearoyl-2-lactylate"),
  E482: row("ستيارويل-2-لاكتيلات الكالسيوم", "Kalsiyum stearoil-2-laktilat", "Стеароил-2-лактилат кальция", "ステアロイル乳酸カルシウム", "硬脂酰乳酸钙", "कैल्शियम स्टीयरॉयल-2-लैक्टिलेट", "ক্যালসিয়াম স্টিয়ারয়েল-2-ল্যাকটাইলেট", "Kalsium stearoil-2-laktilat", "کیلشیم اسٹیرائل-2-لیکٹائلیٹ", "Kalsium stearoil-2-laktilat", "Kalsiamu stearoili-2-laktilati", "Stearoil-2-laktilat kalciumi", "کلسیم استئاروئیل-2-لاکتیلات", "Calcium stearoyl-2-lactylate"),
  E483: row("طرطرات الستياريل", "Stearil tartarat", "Стеарилтартрат", "酒石酸ステアリル", "酒石酸硬脂酰酯", "स्टीयरिल टार्ट्रेट", "স্টিয়ারিল টারট্রেট", "Stearil tartrat", "اسٹیرائل ٹارٹریٹ", "Stearil tartrat", "Stearili tartrati", "Stearil tartrat", "استئاریل تارتارات", "Stearyl tartrate"),
  E491: row("أحادي ستيارات السوربيتان", "Sorbitan monostearat", "Сорбитан моностеарат", "ソルビタンモノステアレート", "山梨醇酐单硬脂酸酯", "सॉर्बिटन मोनोस्टीयरेट", "সরবিটান মনোস্টিয়ারেট", "Sorbitan monostearat", "سوربیٹن مونو اسٹیریٹ", "Sorbitan monostearat", "Sobitani monostearati", "Sorbitan monostearat", "سوربیتان مونواستئارات", "Sorbitan monostearate"),
  E492: row("ثلاثي ستيارات السوربيتان", "Sorbitan tristearat", "Сорбитан тристеарат", "ソルビタントリステアレート", "山梨醇酐三硬脂酸酯", "सॉर्बिटन ट्राइस्टीयरेट", "সরবিটান ট্রাইস্টিয়ারেট", "Sorbitan tristearat", "سوربیٹن ٹرائی اسٹیریٹ", "Sorbitan tristearat", "Sobitani tristearati", "Sorbitan tristearat", "سوربیتان تری‌استئارات", "Sorbitan tristearate"),
  E493: row("أحادي لورات السوربيتان", "Sorbitan monolaurat", "Сорбитан монолаурат", "ソルビタンモノラウレート", "山梨醇酐单月桂酸酯", "सॉर्बिटन मोनोलॉरेट", "সরবিটান মনোলরেট", "Sorbitan monolaurat", "سوربیٹن مونو لوریٹ", "Sorbitan monolaurat", "Sobitani monolaurati", "Sorbitan monolaurat", "سوربیتان مونولورات", "Sorbitan monolaurate"),
  E494: row("أحادي أوليات السوربيتان", "Sorbitan monooleat", "Сорбитан моноолеат", "ソルビタンモノオレエート", "山梨醇酐单油酸酯", "सॉर्बिटन मोनोओलिएट", "সরবিটান মনোওলিয়েট", "Sorbitan monooleat", "سوربیٹن مونو اولیئیٹ", "Sorbitan monooleat", "Sobitani monooleati", "Sorbitan monooleat", "سوربیتان مونواولئات", "Sorbitan monooleate"),
  E495: row("أحادي بالميتات السوربيتان", "Sorbitan monopalmitat", "Сорбитан монопальмитат", "ソルビタンモノパルミテート", "山梨醇酐单棕榈酸酯", "सॉर्बिटन मोनोपामिटेट", "সরবিটান মনোপালমিটেট", "Sorbitan monopalmitat", "سوربیٹن مونو پالمیٹیٹ", "Sorbitan monopalmitat", "Sobitani monopalmitati", "Sorbitan monopalmitat", "سوربیتان مونوپالمیتات", "Sorbitan monopalmitate"),
  E542: row("فوسفات العظام الصالح للأكل", "Yenilebilir kemik fosfatı", "Пищевой костный фосфат", "骨リン酸塩", "食用骨磷酸盐", "खाद्य अस्थि फॉस्फेट", "খাদ্যোপযোগী হাড়ের ফসফেট", "Fosfat tulang", "خوردنی ہڈی کا فاسفیٹ", "Fosfat tulang", "Fosfeti ya mifupa inayoliwa", "Fosfat kockash ushqimor", "فسفات استخوان خوراکی", "Phosphate na ƙashi da ake ci"),
  E570: row("الأحماض الدهنية (حمض الستياريك)", "Yağ asitleri (stearik asit)", "Жирные кислоты (стеариновая кислота)", "脂肪酸(ステアリン酸)", "脂肪酸(硬脂酸)", "वसा अम्ल (स्टीयरिक अम्ल)", "ফ্যাটি অ্যাসিড (স্টিয়ারিক অ্যাসিড)", "Asam lemak (asam stearat)", "فیٹی ایسڈز (اسٹیرک ایسڈ)", "Asid lemak (asid stearik)", "Asidi za mafuta (asidi steariki)", "Acide yndyrore (acid stearik)", "اسیدهای چرب (اسید استئاریک)", "Fatty acids (stearic acid)"),
  E572: row("ستيارات المغنيسيوم", "Magnezyum stearat", "Стеарат магния", "ステアリン酸マグネシウム", "硬脂酸镁", "मैग्नीशियम स्टीयरेट", "ম্যাগনেশিয়াম স্টিয়ারেট", "Magnesium stearat", "میگنیشیم اسٹیریٹ", "Magnesium stearat", "Magnesiamu stearati", "Stearat magnezi", "استئارات منیزیم", "Magnesium stearate"),
  E626: row("حمض الغوانيليك", "Guanilik asit", "Гуаниловая кислота", "グアニル酸", "鸟苷酸", "ग्वानिलिक अम्ल", "গুয়ানাইলিক অ্যাসিড", "Asam guanilat", "گوانیلک ایسڈ", "Asid guanilik", "Asidi ya guaniliki", "Acid guanilik", "اسید گوانیلیک", "Guanylic acid"),
  E627: row("غوانيلات ثنائي الصوديوم", "Disodyum guanilat", "Гуанилат натрия двузамещённый", "グアニル酸二ナトリウム", "鸟苷酸二钠", "डाइसोडियम ग्वानिलेट", "ডাইসোডিয়াম গুয়ানাইলেট", "Dinatrium guanilat", "ڈائی سوڈیم گوانیلیٹ", "Dinatrium guanilat", "Disodiamu guanilati", "Guanilat dinatriumi", "دی‌سدیم گوانیلات", "Disodium guanylate"),
  E628: row("غوانيلات ثنائي البوتاسيوم", "Dipotasyum guanilat", "Гуанилат калия двузамещённый", "グアニル酸二カリウム", "鸟苷酸二钾", "डाइपोटैशियम ग्वानिलेट", "ডাইপটাশিয়াম গুয়ানাইলেট", "Dikalium guanilat", "ڈائی پوٹاشیم گوانیلیٹ", "Dikalium guanilat", "Dipotasiamu guanilati", "Guanilat dikaliumi", "دی‌پتاسیم گوانیلات", "Dipotassium guanylate"),
  E629: row("غوانيلات الكالسيوم", "Kalsiyum guanilat", "Гуанилат кальция", "グアニル酸カルシウム", "鸟苷酸钙", "कैल्शियम ग्वानिलेट", "ক্যালসিয়াম গুয়ানাইলেট", "Kalsium guanilat", "کیلشیم گوانیلیٹ", "Kalsium guanilat", "Kalsiamu guanilati", "Guanilat kalciumi", "کلسیم گوانیلات", "Calcium guanylate"),
  E630: row("حمض الإينوسينيك", "İnosinik asit", "Инозиновая кислота", "イノシン酸", "肌苷酸", "इनोसिनिक अम्ल", "ইনোসিনিক অ্যাসিড", "Asam inosinat", "اینوسینک ایسڈ", "Asid inosinik", "Asidi ya inosiniki", "Acid inozinik", "اسید اینوزینیک", "Inosinic acid"),
  E631: row("إينوسينات ثنائي الصوديوم", "Disodyum inosinat", "Инозинат натрия двузамещённый", "イノシン酸二ナトリウム", "肌苷酸二钠", "डाइसोडियम इनोसिनेट", "ডাইসোডিয়াম ইনোসিনেট", "Dinatrium inosinat", "ڈائی سوڈیم اینوسینیٹ", "Dinatrium inosinat", "Disodiamu inosinati", "Inozinat dinatriumi", "دی‌سدیم اینوزینات", "Disodium inosinate"),
  E632: row("إينوسينات ثنائي البوتاسيوم", "Dipotasyum inosinat", "Инозинат калия двузамещённый", "イノシン酸二カリウム", "肌苷酸二钾", "डाइपोटैशियम इनोसिनेट", "ডাইপটাশিয়াম ইনোসিনেট", "Dikalium inosinat", "ڈائی پوٹاشیم اینوسینیٹ", "Dikalium inosinat", "Dipotasiamu inosinati", "Inozinat dikaliumi", "دی‌پتاسیم اینوزینات", "Dipotassium inosinate"),
  E633: row("إينوسينات الكالسيوم", "Kalsiyum inosinat", "Инозинат кальция", "イノシン酸カルシウム", "肌苷酸钙", "कैल्शियम इनोसिनेट", "ক্যালসিয়াম ইনোসিনেট", "Kalsium inosinat", "کیلشیم اینوسینیٹ", "Kalsium inosinat", "Kalsiamu inosinati", "Inozinat kalciumi", "کلسیم اینوزینات", "Calcium inosinate"),
  E634: row("5'-ريبونوكليوتيدات الكالسيوم", "Kalsiyum 5'-ribonükleotitler", "Кальциевые 5'-рибонуклеотиды", "5'-リボヌクレオチドカルシウム", "5'-呈味核苷酸钙", "कैल्शियम 5'-राइबोन्यूक्लियोटाइड", "ক্যালসিয়াম 5'-রাইবোনিউক্লিওটাইড", "Kalsium 5'-ribonukleotida", "کیلشیم 5'-رائبو نیوکلیوٹائیڈز", "Kalsium 5'-ribonukleotida", "Kalsiamu 5'-ribonukleotidi", "Ribonukleotide-5' kalciumi", "کلسیم 5'-ریبونوکلئوتیدها", "Calcium 5'-ribonucleotides"),
  E635: row("5'-ريبونوكليوتيدات ثنائي الصوديوم", "Disodyum 5'-ribonükleotitler", "Динатриевые 5'-рибонуклеотиды", "5'-リボヌクレオチド二ナトリウム", "5'-呈味核苷酸二钠", "डाइसोडियम 5'-राइबोन्यूक्लियोटाइड", "ডাইসোডিয়াম 5'-রাইবোনিউক্লিওটাইড", "Dinatrium 5'-ribonukleotida", "ڈائی سوڈیم 5'-رائبو نیوکلیوٹائیڈز", "Dinatrium 5'-ribonukleotida", "Disodiamu 5'-ribonukleotidi", "Ribonukleotide-5' dinatriumi", "دی‌سدیم 5'-ریبونوکلئوتیدها", "Disodium 5'-ribonucleotides"),
  E640: row("غليسين", "Glisin", "Глицин", "グリシン", "甘氨酸", "ग्लाइसिन", "গ্লাইসিন", "Glisin", "گلائسین", "Glisina", "Glisini", "Glicinë", "گلیسین", "Glycine"),
  E904: row("شيلاك", "Gomalak", "Шеллак", "シェラック", "虫胶", "शेलैक", "শেলাক", "Sirlak", "شیلاک", "Syelek", "Shelaki", "Shellak", "شلاک", "Shellac"),
  E920: row("إل-سيستئين", "L-sistein", "L-цистеин", "L-システイン", "L-半胱氨酸", "एल-सिस्टीन", "এল-সিস্টাইন", "L-sistein", "ایل-سسٹین", "L-sisteina", "L-sisteini", "L-cisteinë", "ال-سیستئین", "L-cysteine"),
  E921: row("إل-سيستين", "L-sistin", "L-цистин", "L-シスチン", "L-胱氨酸", "एल-सिस्टाइन", "এল-সিস্টিন", "L-sistin", "ایل-سسٹائن", "L-sistina", "L-sistini", "L-cistinë", "ال-سیستین", "L-cystine"),
  E1510: row("إيثانول", "Etanol", "Этанол", "エタノール", "乙醇", "एथेनॉल", "ইথানল", "Etanol", "ایتھنول", "Etanol", "Ethanoli", "Etanol", "اتانول", "Ethanol"),
  E1518: row("ثلاثي أسيتات الغليسريل", "Gliseril triasetat", "Триацетин", "トリアセチン", "三醋酸甘油酯", "ग्लिसरिल ट्राइएसीटेट", "গ্লিসারিল ট্রাইঅ্যাসিটেট", "Gliseril triasetat", "گلیسرل ٹرائی ایسیٹیٹ", "Gliseril triasetat", "Gliseri triasetati", "Triacetat gliceril", "گلیسریل تری‌استات", "Glyceryl triacetate"),
};

// Codes whose Open Food Facts taxonomy entry means something else than the app's rule:
// E441 is "superglycerinated hydrogenated rapeseed oil" there, while labels use it for gelatine.
const OFF_IGNORE = new Set(["E441"]);

// European names for codes in OFF_IGNORE (the taxonomy ones are discarded).
const EXTRA = {
  E441: { es: "Gelatina", fr: "Gélatine", de: "Gelatine", it: "Gelatina", pt: "Gelatina", nl: "Gelatine" },
  E630: { es: "Ácido inosínico" },
};

module.exports = { LANGS, NAMES, OFF_IGNORE, EXTRA };
