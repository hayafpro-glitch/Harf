# Hayaf v27 — Sound profiles fix

- Replaced the previous shared iPhone sample mapping with 24 distinct PCM WAV samples.
- Added four samples per profile: character, space, backspace, and enter.
- Profiles: click, typewriter, bubble, wood, system, and iPhone-style.
- SoundPool now loads the sample matching the selected profile and key type.
- WAV assets are marked uncompressed so AssetManager.openFd can load them reliably.
- Version: 40 / Hayaf.v27.

Note: These are newly synthesized local sound effects, not extracted Apple/Google copyrighted system recordings. Device playback still requires an Android build and on-device test.
