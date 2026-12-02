# Hayaf v38 — Kaito-style popup (hold, slide, release) + merged home page

- Version: `versionCode 51` / `versionName Hayaf.v38`.
- Long-press (420ms) on a phrase button that has `m` now opens a white-bordered 6-column popup over the phrases panel (labels like "خواطر", "خواطر 2"...). Keep the finger down and slide: the cell under it highlights blue; lifting inserts that text. Lifting outside any cell leaves the popup open (tap a cell to insert, tap outside to close). Buttons without `m` keep the manage menu.
- "الرئيسية" page now shows, above the category buttons: the quick-words strip (first 10 of group "سريعة", horizontal scroll) and the 6 decor buttons (first 6 of "زخارف"), each with the same tap / long-press behaviour. The "سريعة" and "زخارف" tabs remain for management.
- Verification: JS syntax check only. Not device-tested.
