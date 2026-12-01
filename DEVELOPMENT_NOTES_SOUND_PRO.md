# Hayaf v21 — Sound Engine Update

## Changes
- Replaced synthetic Android ToneGenerator beeps with 20 locally bundled PCM sound samples played through Android SoundPool.
- Five distinct sound profiles: Soft, Classic, Mechanical, Glass and Typewriter.
- Each profile has separate samples for letters/numbers, Space, Delete and Enter.
- Added a branded Hayaf-style card selector modal with instant sample preview.
- Preserved per-key enable switches and master volume/settings persistence.
- Bumped versionCode to 34 and versionName to Hayaf.v21 for in-place update eligibility.

## Audio implementation
Samples are bundled in app/src/main/assets/sounds and played locally; no network or microphone permission is required. Audio uses USAGE_ASSISTANCE_SONIFICATION. Actual perceived loudness remains subject to Android device sound settings.

## Verification
JavaScript syntax and ZIP integrity are checked during packaging. A real Android Gradle build and device-level sound test must still be completed on an Android build environment.
