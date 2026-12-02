# Hayaf v42 — number key, return-to-keyboard key, protected "الرئيسية"

- Version: `versionCode 55` / `versionName Hayaf.v42`.
- Phrases panel bottom-left key "أبج" → "123" (opens the number pad, mode `num`).
- New return-to-keyboard key (keyboard icon) floats at the bottom-right of the phrase grid, directly above the backspace key. Grid has extra bottom padding so it never hides the last row when scrolled.
- Trash (delete-mode toggle) from v41 stays in the bottom row after "123", hidden on "الرئيسية".
- "الرئيسية" is a system group: in the app page its delete and rename buttons are disabled (and guarded in code); if saved groups lack it, it is re-added at the front, both in the app and in the keyboard.
- Reverted the v41 "أرقام" tab: "أعمال" is back (the request was about the "أبج" key, not the tab).
- Not built or device-tested.
