# Hayaf v33 — phrases long-press menu

- Version: `versionCode 46` / `versionName Hayaf.v33`.
- Keyboard phrases panel (`keyboard.html`): long-press (420ms) on any phrase opens an inline action bar under it:
  copy, edit (opens app phrases page), move to… (category chips), move up/down, delete (double-press confirm).
  Tap still inserts the phrase. Changes save immediately via `phraseGroups` (same bridge as the app page).
- Move guards: duplicate in target category rejected, max 60 per category.
- Verification: JS syntax check only. No on-device or Android build test.

## v34
- Phrases grid restyled: 6 columns, neon accent borders, 3-line clamp; trash cell toggles delete mode (tap a phrase to delete). Version `versionCode 47` / `Hayaf.v34`.

## v35 — phrases imported from the Kaito APK
- Default groups now include "الرئيسية" (27 buttons: 10 quick phrases + the category buttons أدعية/خواطر/الجمعة/مسائيات/صباحيات/السلام/عادي/يدوم/ثانكس/عيوني/كوكبي/يسلمو/روعاتك/كيوت/حظي/اسكت/شتريد) and "زخارف" (6 decor buttons), then the old أذكار/تحيات/أعمال.
- Items may be `{l:label,t:text,m:[{l,t}]}` (string still supported). Tap inserts `t`; long-press on an item with `m` opens its "more" page (558 phrases total taken from the APK popup pages); items without `m` open the manage menu. A dot marks buttons that have more.
- App page: optional button-name field; limits raised to 40 categories, 2000 chars. Existing users must press "استعادة العبارات الافتراضية" to get the new defaults.
- Source: APK `r/3e_*.xml` main layout + popup keyboards resolved via resources.arsc. Not device-tested.
