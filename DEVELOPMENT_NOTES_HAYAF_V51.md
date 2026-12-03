# Hayaf v51 — calculator display centered and formatted

- Version: `versionCode 64` / `versionName Hayaf.v51`.
- The calculator display is now centered: small expression line on top, large result below. Numbers are grouped with thousands separators (`1,234×567` → `699,678`; Arabic-digit mode uses `٬`). Very large results fall back to scientific notation, long ones shrink the font automatically (26 → 16px).
- Pressing "=" shows the expression with a trailing " =" and the result in the accent color (class `.done` on `.cdisp`). The result is live before "=" as well.
- "إدراج" still inserts the raw number without separators (e.g. `699678`).
- Classes `.cxe` / `.cxr` (from v50) are used for the two lines; `.cr` is the text-caret class and must not be reused.
- Tested in headless Chromium: live result, after "=", division with decimals, 0.1+0.2, huge product, Arabic digits, insert. No JS errors.
- Not built or device-tested.
