# Hayaf v27 — six real sound profiles

- Version: `versionCode 40` / `versionName Hayaf.v27`.
- `iphone` is unchanged: it still uses the original `ios_standard`, `ios_space`, `ios_delete`, `ios_enter` MP3 files and stays the default.
- Added five new profiles, each with its own four files (`char`, `space`, `bksp`, `enter`) in `assets/key_sounds/`:
  `click_*`, `typewriter_*`, `bubble_*`, `wood_*`, `system_*` (20 MP3 files).
- These five are generated (synthesized) sounds, not recordings. Same format as the iOS files (MP3, 44.1 kHz stereo, 192 kbps, ~0.16 s) and loudness-matched to them (~ -30 dB RMS).
- `HarfIME.kt` and `MainActivity.kt` now load `<style>_<kind>.mp3` for every style except `iphone`, which keeps the `ios_*` files.
- The in-keyboard sound-style dropdown in `keyboard.html` now lists the same six profiles (it listed old names that all fell back to iPhone).
- To replace any profile with a real recording, drop an MP3 with the same file name into `assets/key_sounds/`; no code change needed.

## Verification limits
No Android build or on-device audio test was done here. Files were checked for existence, format and loudness only.
