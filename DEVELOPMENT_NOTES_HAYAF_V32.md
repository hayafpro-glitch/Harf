# Hayaf v32 — quick phrases manager

- Version: `versionCode 45` / `versionName Hayaf.v32`.
- New page `phrases` ("العبارات السريعة") in `app.html`, opened from a row in the "المميزات" tab (also listed in "المزيد"). It replaces the old textarea that auto-saved one phrase per line.
  - Categories (max 8): add, rename, move earlier/later, delete (double-press confirm). Default categories: أذكار، تحيات، أعمال، مخصصة.
  - Phrases (max 60 per category, 300 chars): add form with an explicit save button, edit, delete, move up/down, and move to another category by changing the category in the edit form. Duplicates in the same category are rejected.
  - "استعادة العبارات الافتراضية" resets to the built-in set.
- New setting `phraseGroups` = `[{n:name, p:[phrases]}]` (null = defaults + legacy `phrases` as "مخصصة"). Added to defaults and to the backup/import sanitizer; backup page phrase count updated.
- Keyboard (`keyboard.html`): the phrases panel now reads `phraseGroups` (`phGroups()`), with a horizontally scrollable tab strip (same behaviour as the emoji tabs). Empty category shows an "أضف عباراتك" button that opens the app page. The in-keyboard settings sheet textarea was replaced by an "إدارة العبارات" button.
- CSS: `.chip svg` / `.chip small` rules added; tab pages refresh their status badges after closing any sub-page.
- Earlier: v31 languages/typing row, v30 compact tab, v29 smart haptics, v28 sound profiles.

## Verification limits
Tested in a headless browser with a mocked Android bridge: add/duplicate guard/reorder/edit+move/new category/rename/reorder categories/delete/reset, keyboard tabs/insert/empty-state button. No Android build or on-device test.
