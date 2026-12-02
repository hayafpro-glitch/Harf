# Hayaf v40 — paste works in Termux and similar apps

- Version: `versionCode 53` / `versionName Hayaf.v40`.
- Cause: toolbar paste used `performContextMenuAction(android.R.id.paste)`, which Termux's input connection ignores.
- Fix (`HarfIME.kt`, `paste()`): read the primary clip as text and `commitText` it; if the clipboard has no text, fall back to the old context-menu paste.
- Not built or device-tested.
