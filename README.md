# كيبورد تولقار برو — TOLQAR Keyboard Pro

> Building the future, digitally. — من تولقار (tolqar.com)

لوحة مفاتيح أندرويد عربية/إنجليزية سريعة تحترم الخصوصية: بلا حسابات ولا إعلانات ولا تتبّع — بواجهة كاملة باللغتين العربية (RTL) والإنجليزية (LTR).

Fast, privacy-first bilingual Arabic/English Android keyboard with zero accounts, zero ads, and zero tracking — featuring a full Arabic (RTL) & English (LTR) interface.

## المزايا · Features
- **واجهة ثنائية اللغة (العربية / الإنجليزية) — Full Bilingual UI (AR & EN)**: Automatic system language detection + instant 1-tap switching across the app, keyboard panels, Tool Hub, floating translator, voice prompts, and biometric autofill.
- **الكتابة والذكاء — Smart Typing**: اقتراحات وتصحيح · قاموس شخصي واختصارات · كتابة بالسحب · إملاء صوتي · حاسبة وأرقام.
- **البيانات والأمان — Privacy & Vault**: حافظة محلية قابلة للضبط · كلمات المرور (حسابات وبطاقات وآيبان وملاحظات تُكتب ببصمة) مع ملء تلقائي للمواقع والتطبيقات ورموز 2FA · وضع الخصوصية.
- **التخصيص والتعبير — Themes & Stickers**: عبارات سريعة · مكتبة أذكار وآيات · زر ترجمة عند النسخ · ثيمات ومحرر ثيمات · استوديو الملصقات · ترتيب الأشرطة · سبعة أنماط صوتية واهتزاز ذكي.

## البناء
- المتطلبات: JDK 17 وأندرويد SDK 34.
- ضع ملفات الخط الثلاثة في `app/src/main/assets/fonts/` (انظر README هناك)، أو دع GitHub Actions يحمّلها.
- `./gradlew assembleDebug` أو `./gradlew assembleRelease`.
- التوقيع: ضع المفتاح في `app/hayaf.jks` محلياً (لا يُرفع إلى Git)، ومرّر `HAYAF_STORE_PASSWORD` و`HAYAF_KEY_PASSWORD`. في GitHub Actions استخدم الأسرار `HAYAF_KEYSTORE_B64` و`HAYAF_STORE_PASSWORD` و`HAYAF_KEY_PASSWORD`.
- حافظ على نفس المفتاح في كل إصدار حتى يُثبَّت التحديث فوق النسخة الحالية.

## البنية
`app/src/main/java/com/harf/keyboard` — كود أندرويد (IME، الإعدادات، الترجمة).
`app/src/main/assets` — الواجهة: `app.html` (التطبيق) و`keyboard.html` (الكيبورد) و`lib.js` و`emoji.js` و`lexicon.js`.

## الوثائق
`CHANGELOG.md` · `PRIVACY_POLICY.md` · `THIRD_PARTY_NOTICES.md`
