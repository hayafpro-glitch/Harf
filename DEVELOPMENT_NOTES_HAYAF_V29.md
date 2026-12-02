# Hayaf v29 — smart independent haptics + sound page cleanup

- Version: `versionCode 42` / `versionName Hayaf.v29`.
- Sound/haptics page (`app.html`, page `soundpro`) rebuilt and ordered: intro → الصوت (master switch; the rest appears only when on: global style picker, volume, preview, one row per key with style + test + on/off) → الاهتزاز الذكي (master switch, OFF by default; options appear only when on).
- Removed duplicates: the second per-key sound list injected by script, the extra vibration toggle on the home customization tab, and the stale preview-only code.
- Smart haptics (`keyboard.html`): per-key pulse signature (letters/space/delete/enter/toolbar), profiles (soft/balanced/strong/custom), intensity, adaptive pulse (shorter when typing fast, fuller when slow), per-key switches, gesture haptics switch (`vibrateGestures`).
- Fixed: long-press (language key, space picker) vibrated even when haptics were off; all gesture haptics now go through `gvib()` and respect the master switch.
- New settings keys: `vibrateAdaptive`, `vibrateGestures` (added to defaults, import sanitizer and keyboard save list). `vibrate` default is now `false`.
- Sound profiles unchanged from v28.

## Verification limits
Settings page and keyboard haptics logic were exercised in a headless browser with a mocked Android bridge (toggle reveal, defaults, adaptive timing, per-key switches). No Android build or on-device vibration/audio test was done.
