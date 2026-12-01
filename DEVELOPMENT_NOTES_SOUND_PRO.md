# Harf — Sound Pro update

## Added
- Dedicated settings page: **صوت كيبورد هياف برو** under More > Writing, and a shortcut from keyboard customization.
- Sound profiles: Soft, Classic, Mechanical, Glass, Typewriter, Silent.
- Master sound switch and 0–100 volume control.
- Independent switches for letters/numbers, Space, Delete, and Enter.
- A preview button and matching sound preferences in the keyboard's own settings sheet.
- Android native key tones are played through `ToneGenerator` using the system sound stream.

## Build and signing
- The original archive contained a private signing keystore and hard-coded signing credentials. Those were removed from this distributable project to avoid exposing them again.
- Debug builds use Android's local debug keystore automatically.
- Release builds must be signed locally with a keystore that the project owner controls. If this app must update an already-installed signed build, the original private signing key must be restored locally by its owner; do not share it publicly.

## Verification status
- Inline JavaScript syntax checks passed with Node.js.
- A Gradle Android build could not be completed in this environment because the Gradle 8.7 distribution could not be downloaded (network/DNS unavailable). Install/open the project in Android Studio and run `:app:assembleDebug` to perform the actual Android compilation and device test.
