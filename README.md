# كيبورد تولقار برو — TOLQAR Keyboard Pro

> Building the future, digitally. — من تولقار (tolqar.com)

لوحة مفاتيح أندرويد عربية/إنجليزية سريعة تحترم الخصوصية: بلا حسابات ولا إعلانات ولا تتبّع.

## المزايا
اقتراحات وتصحيح · قاموس شخصي واختصارات · كتابة بالسحب · إملاء صوتي · حاسبة وأرقام · حافظة محلية قابلة للضبط · كلمات المرور (حسابات وبطاقات وآيبان وملاحظات تُكتب ببصمة) مع ملء تلقائي للمواقع والتطبيقات ورموز 2FA · عبارات سريعة · مكتبة أذكار وآيات · زر ترجمة عند النسخ · ثيمات ومحرر ثيمات · استوديو الملصقات (ملصقات من صورك وفيديوهاتك وكلماتك وإرسالها من الكيبورد) · ترتيب الأشرطة · سبعة أنماط صوتية واهتزاز ذكي · وضع الخصوصية.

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
