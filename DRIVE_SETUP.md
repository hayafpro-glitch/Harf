# إعداد ربط Google Drive (مرة واحدة)

سبب رسالة «Failed to invoke Google service» غالباً أن التطبيق غير مسجّل في Google Cloud. بدون الخطوات التالية يفتح الدخول ثم يفشل.

## 1) مشروع Google Cloud
1. افتح console.cloud.google.com وأنشئ مشروعاً (أو استعمل مشروعك).
2. **APIs & Services ← Library**: فعّل **Google Drive API**.
3. **OAuth consent screen**: اختر External، اكتب اسم التطبيق وبريدك. أضف النطاق `.../auth/drive.appdata` (غير حسّاس).
4. إن بقيت الحالة **Testing** أضف بريدك (وبريد أي حساب سيجرّب) في **Test users**. أو اضغط Publish app لتعمل لكل الحسابات.

## 2) OAuth client من نوع Android
**Credentials ← Create credentials ← OAuth client ID ← Android**
- Package name: `com.harf.keyboard`
- SHA-1: بصمة مفتاح التوقيع `hayaf.jks`:

```
keytool -list -v -keystore hayaf.jks -alias hayaf
```
انسخ سطر `SHA1`.

**أسهل طريقة بدون keytool:** بعد كل بناء في GitHub Actions افتح صفحة التشغيل (Run) ← **Summary**، تجد «Signing fingerprint for Google Cloud» وفيها SHA-1 جاهز للنسخ. ونفس القيمة في ملف `SIGNING_FINGERPRINT.txt` داخل الـ artifact. إن رفعت التطبيق لمتجر Google Play مع «Play App Signing» أنشئ client ثانياً ببصمة SHA-1 لمفتاح التوقيع من Play Console ← App integrity.

لا تحتاج وضع أي مفتاح أو Client ID داخل الكود: Google تتعرّف على التطبيق من الحزمة والبصمة.

## 3) بعد الإعداد
ثبّت النسخة الجديدة ← النسخ الاحتياطي ← **دخول** ← اسمح ← **نسخة احتياطية**. قد يتأخر تفعيل الإعداد في Google بضع دقائق.

## أخطاء شائعة
| الرسالة في التطبيق | السبب |
|---|---|
| إعداد الربط غير مكتمل | SHA-1 أو اسم الحزمة غير مطابق للـ client |
| فعّل Google Drive API | لم يُفعَّل Drive API في المشروع |
| تم إلغاء العملية | أغلقت نافذة الإذن |
