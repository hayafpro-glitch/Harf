# Hayaf v53 — app appearance (night / day / auto) and a standalone "What's new" page

- Version: `versionCode 66` / `versionName Hayaf.v53`.
- Source of ideas: the supplied Keyboard Pro settings screenshot only (layout/feature list). Nothing was decompiled or copied from `base.apk`.
- **App appearance** (`app.html`): new card at the top of the "المزيد" tab with a 3-way switch: ليلي / نهاري / تلقائي. Stored as `appTheme` (`dark` default, `light`, `auto`) through the normal settings bridge, so it is part of backup/restore. `applyTheme()` sets `data-mode` on `<html>`; light palette = `:root[data-mode="light"]`. Applies to every page, sub-page, modal and the system status/navigation bars (`A.setBars`). The keyboard theme stays independent (chosen in "المميزات").
- **Auto mode**: native `Android.isNight()` reads the real system night flag (WebView's own `prefers-color-scheme` is unreliable with the non-DayNight app theme). `MainActivity.onConfigurationChanged` pushes system changes to `app.sysTheme(night)`; the activity already declares `uiMode` in `configChanges`, so no recreation. Browser preview falls back to `matchMedia`.
- **No dark flash**: a tiny head script sets `data-mode` before first paint from the saved setting; `MainActivity.onCreate` also picks the window/status-bar colours and bar icon contrast from the saved setting.
- **Hard-coded colours removed** from the sound page (picker button, modal, style cards) so it follows the theme.
- **ما الجديد**: new page in "المزيد ← الدعم" (and the "حول المطور" page now shows the 3 latest entries from the same `NEWS` list, which replaces the stale 6.0/5.0/4.0 text with entries from v47–v53).
- Tested in headless Chromium: switching dark/light/auto, auto following the emulated system scheme live, persistence across reload, no JS errors, light rendering of home, features, more, what's new, sound, about, privacy, backup.
- Kotlin changes (`isNight`, `onConfigurationChanged`, saved-theme bar colours) were reviewed by eye but NOT compiled; not device-tested.
