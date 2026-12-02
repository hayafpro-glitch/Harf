# Hayaf v43 — Quran verses + adhkar library, list view, dialect words

- Version: `versionCode 56` / `versionName Hayaf.v43`.
- New `assets/lib.js` (loaded by `keyboard.html` after `emoji.js`), built from the supplied Keyboard Pro APK data: 445 verses (`quran_ayat.json`, duplicates removed), 133 adhkar categories / 290 items (`athkar.json`), and Iraqi/Gulf/common dialect words (`dialect_*.txt`, 555 words) appended to the suggestion lexicon (`window.LEX.ar`). Tatweel (ـ) stripped from the texts.
- Two read-only library tabs in the phrases panel, placed after "زخارف": "أذكار" and "آيات". Each shows a chip row (adhkar: category; verses: "الكل" + one chip per surah) over a one-column scrolling list. A tap inserts the full text (verses as `﴿…﴾ [السورة: رقم]`); adhkar rows show a `×N` repeat count. Rows are clamped to 3 lines on screen only.
- "تحيات" and "أعمال" now use the same one-column list (the full phrase on its own row). "الرئيسية" is unchanged.
- The library tabs replace any saved group named "أذكار" or "آيات" in the keyboard (saved data is kept, just not shown). The old built-in "أذكار" default was removed from the defaults in both files. No trash/delete mode on library tabs.
- Not built or device-tested.
