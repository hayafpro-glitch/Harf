# Hayaf v44 — organized تحيات/أعمال, no trash on library tabs, font fix, dedupe

- Version: `versionCode 57` / `versionName Hayaf.v44`.
- "تحيات" (65 phrases in 7 chip categories) and "أعمال" (36 phrases in 6 categories) are now built-in library tabs in `assets/lib.js`, shown with the same chip row + scrolling list as "أذكار" / "آيات". They replace any saved group of the same name in the keyboard (saved data kept, just hidden); the old built-in defaults were removed from `keyboard.html` and `app.html`. All new phrases are unique across both lists.
- De-duplication in the Keyboard Pro data: verses 445 → 443 (same text repeated), adhkar categories 133 → 131 (identical item lists), repeated items inside a category removed.
- Trash (delete-mode) button removed from the phrases bottom row. Deleting a phrase is still possible via long-press menu on editable tabs and from the app page.
- Font: `button{font-family:inherit}` and explicit inherit on tabs, chips, phrase buttons and keys, so the bottom tabs and "123" use the keyboard's selected font instead of the system button font.
- Not built or device-tested.
