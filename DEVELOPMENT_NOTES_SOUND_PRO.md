# Hayaf v22 — Sound Engine & Preview Fix

- Added iPhone-inspired, Android-style and Bubble PCM samples for character, space, delete and Enter.
- Fixed the settings-page preview: the app WebView bridge now exposes `sound()` and plays the same bundled samples through SoundPool.
- Added independent per-key sound profile selectors and per-key preview buttons.
- Keyboard runtime resolves each key's override, falling back to the global profile.
- Preserved applicationId, original signing configuration, keystore file, alias and passwords from the supplied v21 project.
- Incremented versionCode to 35 and versionName to Hayaf.v22.

Audio samples are locally bundled; no network or microphone permission is needed for key sounds. The iPhone label means an original iPhone-inspired timbre, not Apple's proprietary system sound.

Verification: ZIP integrity, JS syntax, sound asset presence and Gradle configuration checked. A full Android Gradle build and physical-device listening/install test still require execution on an Android build environment.
