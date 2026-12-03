# Hayaf v49 — double-tap on "." turns it into a question mark

- Version: `versionCode 62` / `versionName Hayaf.v49`.
- The bottom-row "." key (Arabic and English letters layouts) now has `dbl:true`. Two taps within 450 ms replace the dot with "؟" (Arabic keyboard) or "?" (English). Also handles the auto-added space after a dot (". " → "؟ "). A slower second tap types a second dot as before. Long-press (marks/punctuation grid) is unchanged.
- Logic unit-tested in node with a text-buffer stub (single dot, quick double, third quick tap, English, slow taps, auto-space case).
- Interpretation note: the request was worded loosely; it was read as "double tap on the dot gives the question mark".
- Not built or device-tested.
