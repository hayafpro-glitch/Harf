# Hayaf v45 — English digits in numeric fields, calculator, cursor pad

Source of the ideas: the numbers section and toolbar tools of the supplied Keyboard Pro APK (its `i18n/en.json` UI strings).

- Version: `versionCode 58` / `versionName Hayaf.v45`.
- **English digits in non-text fields** (`keyboard.html`): `dig()` now ignores the Arabic-digits setting whenever the field kind is not `text` (number, phone, password, email, url). The ١٢٣/123 key on the number pad shows a toast there instead of toggling.
- **Calculator** (mode `calc`): big digits with + − × ÷ % . =, a live result line, C and ⌫, and an "إدراج" key that types the result into the field and returns to the previous page. Opened from a new first key (🖩) in the number pad's side column, and as a toolbar tool `calc`. The expression is evaluated by a small hand-written parser (no `eval`); unit-tested on 15 cases in node (precedence, unary minus, percent, divide by zero, trailing operator).
- **Cursor pad** (mode `pad`): toolbar tool `pad`, added to the default first toolbar (now 8 buttons). Slide to move the caret (horizontal via `A.move`, vertical via the new `A.moveV`); long-press 0.55 s then slide to select (new `A.selBegin` / `A.extend`). Bottom bar: back, select all, copy, paste, backspace. Space-bar slide-to-move already existed.
- `HarfIME.kt`: new bridge methods `selBegin()`, `extend(n)`, `moveV(n)`.
- `app.html`: `calc` and `pad` added to the toolbar tool catalog (names + icons); default first toolbar gets `pad`.
- Existing saved toolbar arrangements are kept as they are; the new tools show under the hidden/available tools until added in "ترتيب الأشرطة".
- Not built or device-tested. The Kotlin additions were not compiled.
