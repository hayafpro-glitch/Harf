# Hayaf v47 — calculator verified end to end, error display

- Version: `versionCode 60` / `versionName Hayaf.v47`.
- Verified in node by rendering the real `renderCalc()` (fake DOM) and "pressing" the keys it creates by their on-screen labels: layout matches the reference (7 8 9 ÷ C / 4 5 6 × ⌫ / 1 2 3 − % / 00 0 . + =); 3×4=12, 12×5+3=63, 100÷8=12.5, 9−4×2=1 (precedence), 2.5×2=5, 50%=0.5, 200×10%=20, backspace, C, `00`, continuing after `=` (6×7=42, +8=50), insert (types the result and returns to the previous page), Arabic digits in text fields, English digits in number fields.
- The key press path (`down` → `finish` → `case'calc'`) was read and needs nothing else for the new key types.
- New: dividing by zero or an invalid expression shows "خطأ" in the result line (plus the toast) until the next key.
- Not tested on a device.
