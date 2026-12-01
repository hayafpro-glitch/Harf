# Hayaf v24 — Audio & Haptics Quality Pass

- Replaced all 32 short placeholder-style WAV samples with newly designed, differentiated original sound effects.
- Samples are mono PCM WAV at 44.1 kHz / 16-bit, with controlled transient envelopes and conservative peak levels for keyboard use.
- Eight selectable sound profiles: iPhone-inspired, Android-inspired, Bubble, Soft, Classic, Mechanical, Glass and Typewriter. These are original sound designs inspired by broad tactile character; they are not extracted Apple/Google system recordings.
- Four distinct key events per profile: character, space, backspace and Enter.
- Per-key profile changes now immediately preview the selected sound; general profile cards and volume preview use the same local sample library.
- Added amplitude-aware haptic bridge. Configured haptic intensity now maps to Android vibration amplitude on devices that support amplitude control; unsupported devices fall back to system-default amplitude.
- Kept independent enable switches for letters, space, delete, Enter and toolbar.
- Preserved applicationId and existing signing configuration; bumped versionCode to 37 and versionName to Hayaf.v24.

## Verification

- Source and assets were updated in the project archive.
- WAV files are checked for PCM format, sample rate, channel count, duration and non-identical content.
- JavaScript syntax is checked separately.
- No physical Android device playback or haptic test is claimed. OEM audio routing, system volume, vibration hardware and keyboard behavior must be verified on-device.
