# ملف شامل: توليد صور بطاقات الألبوم (72 بطاقة) — Relics of the Kingdom

هذا الملف يجمع كل شيء بخطوة واحدة: البرومبت الكامل لتوليد الصور، طريقة تجهيزها بعد التوليد (الإطارات)، وكيف تُحمَّل داخل اللعبة عند دخول شاشة الحدث (الألبوم) بدل تضمينها في حجم التطبيق.

---

## 1) البرومبت الأصلي (للصق في Gemini)

انسخ النص بالأسفل كاملاً، وأرفق معه 5 صور المرجع (روابطها بالأسفل في القسم 4).

```
Generate 72 fantasy collectible trading-card images for a mobile match-3 game called
"Relics of the Kingdom". Use the 5 attached sample images as the EXACT visual reference
for frame style per rarity tier — match their border ornamentation, color palette
(icy blue / silver / gold), lighting, and overall quality level. Every card must share
this same visual family (same frame engraving style, same lighting mood, same material
rendering) so the full set feels like one consistent deck.

SPECS (apply to all 72 images):
- Orientation: portrait, aspect ratio 768:1075 (export at 1536x2150 px minimum), PNG.
- Each card = ornate frame (per rarity tier below) + one centered hero object/character
  illustrated in detailed fantasy-game-art style (icy/crystal/royal fantasy theme) +
  star row at the bottom matching the rarity tier.
- No text/logos anywhere except the star icons at the bottom.
- Keep the subject centered and fully visible inside the frame's inner window.

RARITY → FRAME STYLE (match reference image exactly for each tier):
- COMMON = reference image 1 style, 1 star
- RARE = reference image 4 style, 2 stars
- EPIC = reference image 2 style, 3 stars
- LEGENDARY = reference image 3 style, 4 stars
- ROYAL = reference image 5 style, 5 stars

[... قائمة الـ72 بطاقة كاملة بالأسماء والفئات — نفس محتوى ملف gemini_card_prompt.txt
المُرسَل سابقاً، أرفقه إن لم يكن محفوظاً عندك، أو استخدم الرابط في القسم 4]
```

> ملاحظة: القائمة الكاملة بالأسماء السبعين واثنين موجودة في الملف المرفق سابقاً
> `gemini_card_prompt.txt` وأيضاً تصل عبر الرابط في القسم 4 (`prompt.txt`).

---

## 2) تجهيز الصور بعد التوليد (مهم جداً)

Gemini سيولّد الصورة **كاملة مع الإطار مرسوماً داخلها** (كما في صورك المرجعية الخمس) —
هذا هو المطلوب فعلياً، **ولا داعي لفصل الإطار عن الصورة لاحقاً**. كل صورة نهائية = رسمة + إطارها
في ملف واحد جاهز.

الشروط الواجب التأكد منها في كل صورة تستلمها:
1. **المقاس:** نفس الأبعاد لكل الصور (768×1075 أو أي مضاعف له بنفس النسبة)، صيغة PNG.
2. **التسمية:** يجب أن تحمل كل صورة اسم الملف المطلوب بالضبط كما في القائمة
   (مثال: `set_01_c01.png`)، لأن اللعبة تقرأ الاسم مباشرة ولا تعيد التسمية.
3. **التناسق:** تأكد أن كل الصور بنفس درجة السطوع/التباين تقريباً (بعض أدوات التوليد
   تُخرج صورة أغمق أو أفتح من البقية) — إن لاحظت تفاوتاً واضحاً، اطلب إعادة توليد تلك
   الصورة تحديداً بدل قبولها.
4. **لا نص داخل الصورة** غير النجوم بالأسفل (بدون عناوين أو شعارات تولّدها الأداة بالغلط).

إذا التزمت الأداة بهذا، الصور تكون **جاهزة للاستخدام المباشر** بدون أي تعديل برمجي إضافي
من طرفي سوى وضعها في المجلد الصحيح وتحديث قائمة التحقق (Manifest).

---

## 3) أين تذهب الصور داخل المشروع

كل مجموعة (Set) لها مجلد يحوي 6 بطاقات:

```
app/src/main/assets/relics_album/album/cards/set_01/set_01_c01.png … set_01_c06.png
app/src/main/assets/relics_album/album/cards/set_02/set_02_c01.png … set_02_c06.png
...
app/src/main/assets/relics_album/album/cards/set_12/set_12_c01.png … set_12_c06.png
```

أنت لست بحاجة لإنشاء هذه المجلدات أو رفع الصور فيها بنفسك — فقط أرسل لي الـ72 صورة
(بنفس الأسماء، أو مرتبة بترتيب القائمة) وأنا أضعها في مكانها الصحيح، وأحدّث ملف
`ASSET_MANIFEST.json` (الذي يحفظ بصمة SHA-256 وحجم كل ملف لضمان عدم تلف الصورة
أثناء التحميل).

---

## 4) طريقة التحميل عند دخول الحدث (نفس أسلوب خلفيات المراحل)

هذا الجزء مطبّق فعلاً بالكود الحالي (`AlbumAssetLoader.kt`)، وهو نفس المبدأ المستخدم
لخلفيات المراحل السحابية:

- الصور **لا تُضمَّن داخل حجم الـ APK** كملف نهائي ضخم — بدلاً من ذلك، عند دخول اللاعب
  شاشة "الألبوم/البطاقات" لأول مرة، تبدأ اللعبة بتحميل الصور تلقائياً من الإنترنت
  (شريط تحميل يظهر للاعب: "X / 115 ملف").
- كل صورة تُتحقق من سلامتها عبر بصمة SHA-256 بعد التحميل — إذا فشل التحميل أو تلف
  الملف، يُعاد تحميله تلقائياً أو يظهر زر "إعادة المحاولة".
- بعد أول تحميل، الصور تُحفظ محلياً على جهاز اللاعب (لا تُعاد كل مرة يفتح اللعبة).
- إذا تعذّر الإنترنت تماماً عند أول دخول، تبقى شاشة التحميل معلّقة لحين توفر الاتصال
  (هذا الحدث خاص بمحتوى يلزم تحميله، بعكس الخلفيات العادية التي لها بديل مرسوم محلياً).

خطوتي التالية بعد استلام الصور: رفعها إلى نفس مستودع GitHub (`cloud-assets` أو مسار
مشابه)، وربط رابط التحميل الفعلي بدالة `ensureEventAssetsDownloaded(remoteBaseUrl)`
بدل الاعتماد فقط على الملفات المرفقة داخل التطبيق — بهذا تتحمّل الصور من الشبكة
فعلياً عند دخول الحدث، تماماً كما طلبت سابقاً.

---

## 5) روابط مباشرة (بدون رفع من جهازك)

- **البرومبت الكامل (نص):**
  https://raw.githubusercontent.com/csmmalek/RELICS-OF-THE-KINGDOM/main/docs/card-gen-ref/prompt.txt
- **مرجع ★ (عادي):**
  https://raw.githubusercontent.com/csmmalek/RELICS-OF-THE-KINGDOM/main/docs/card-gen-ref/ref_1_common.jpg
- **مرجع ★★ (نادر):**
  https://raw.githubusercontent.com/csmmalek/RELICS-OF-THE-KINGDOM/main/docs/card-gen-ref/ref_4_rare.jpg
- **مرجع ★★★ (epic):**
  https://raw.githubusercontent.com/csmmalek/RELICS-OF-THE-KINGDOM/main/docs/card-gen-ref/ref_2_epic.jpg
- **مرجع ★★★★ (legendary):**
  https://raw.githubusercontent.com/csmmalek/RELICS-OF-THE-KINGDOM/main/docs/card-gen-ref/ref_3_legendary.jpg
- **مرجع ★★★★★ (ملكي):**
  https://raw.githubusercontent.com/csmmalek/RELICS-OF-THE-KINGDOM/main/docs/card-gen-ref/ref_5_royal.jpg

أعطِ Gemini هذه الروابط الستة مباشرة (لصق فقط، بدون رفع ملفات من جهازك).
