# Hayaf v26 — sound source cleanup

- Version updated to `versionCode 39` / `versionName Hayaf.v26`.
- Removed the previous generated WAV sound bank from the app assets.
- Imported only the four MP3 sound samples actually embedded in the supplied `base.apk`: `ios_standard`, `ios_space`, `ios_delete`, and `ios_enter`.
- Added the six requested Arabic sound-profile labels: نقرة، كاتبة، فقاعة، خشبي، النظام، آيفون. They are six selectable UI profiles backed by the same four source samples because the supplied APK contains only those four audio files; it does not contain six separate sound banks. No synthetic sounds were added.
- Updated both settings preview and keyboard playback to use the imported MP3 samples.
- Standardized sound-profile cards to inherit the app's Arabic font and full-width alignment.

## Signing
The private keystore is intentionally not included in this archive. `app/build.gradle.kts` reads signing passwords from `HAYAF_STORE_PASSWORD` and `HAYAF_KEY_PASSWORD`. Restore the original `app/hayaf.jks` locally and set those environment variables before creating an installable signed build. Keep the keystore and passwords private.

## Verification limits
This is a source ZIP. An Android build and on-device typing/audio test have not been performed in this environment. The six profile labels do not imply six unique audio banks; the source APK only supplied four MP3 samples.
