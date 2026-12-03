# Hayaf v50 — calculator result now shows under the expression

- Version: `versionCode 63` / `versionName Hayaf.v50`.
- Bug: in the calculator page the result line was invisible. Root cause: the display used the class `.cr`, which is already the blinking text-caret class (`.cr{width:2px;background:var(--accent)}`), so the result collapsed to a 2px bar. On top of that `.key.cdisp` set `flex-direction` without `display:flex` (it inherited `display:grid` from `.key`).
- Fix: display classes renamed to `.cxe` (expression) and `.cxr` (result); `.key.cdisp` is now `display:flex`, both lines right-aligned, result line has a fixed 28px height.
- Behaviour: the result appears live under the expression as soon as an operator is typed (e.g. `5×5` → `25`), no need to press "=" or "إدراج". "=" freezes the result, "إدراج" still inserts it into the text field.
- Tested in headless Chromium (390px and 320px wide): `5×5`, after "=", after C, long expressions, very large numbers — result always visible below the expression.
- Not built or device-tested.
