# Hayaf v52 — calculator: result-only after "=", balanced sizes, "," separators

- Version: `versionCode 65` / `versionName Hayaf.v52`.
- While typing: expression 20px / 600 on top (shrinks 17 → 15 → 13px for long input), live result 15px dimmed underneath. Empty state shows a dim "0".
- After "=": only the result is shown, centered, 34px bold in the accent color (auto-shrinks 27 → 22 → 18px for long numbers). The expression line is hidden (`.cdisp.done .cxe{display:none}`). Typing any key afterwards starts a new entry as before; an operator continues from the result.
- Thousands separator is always ASCII "," (`10,000`, `1,234,567.89`), also with Arabic-Indic digits (`١٠,٠٠٠`). Numbers with an exponent (very large) are left as `9.9999997e+23`.
- "إدراج" inserts the raw number without separators.
- Tested in headless Chromium at 390px and 320px (empty, typing, "=", 10000, division with decimals, huge product, Arabic digits, insert). No JS errors; result and expression always inside the display box.
- Not built or device-tested.
