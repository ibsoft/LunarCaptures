# LunarCaptures development checkpoint — 31 December 2026

The foundation and visual interface are verified on the API35 emulator SolarWatch_API_35. This is not a production release: video recording, decoding, scientific stacking/restoration, lunar planning and export remain unimplemented.

## Changes
- Room v2 migration preserves existing session IDs, names and timestamps; DataStore migrates language/theme preferences.
- Compact cards, portrait bottom navigation, landscape side rail, seven palettes and English/Greek/Spanish.
- Real NASA/Clementine lunar-image composite for the launcher, splash, header and home panel. The original JPEG is bundled unchanged. Android handles cropping/scaling; the splash preserves the full limb and fades into the app. Image credit is in Settings and SOURCE_LICENSES.md.
- System-bar contrast follows the current palette, including after the splash exits.

## Verified
- Final emulator suite: **8/8 passed**, 42.891 seconds (lunarcaptures-checkpoint-emulator.txt).
- 130% text: layout/UI gate 3/3 passed; strengthened persistence/theme rerun 2/2 passed (34.62 seconds). The font setting was restored to 1.0. Large-font gates preceded the final photo-only branding changes.
- Kotlin unit tests: 2/2 passed. Native host assertions: 6/6 passed.
- Latest build and lint succeeded. Lint findings: {'Error': 0, 'Warning': 16, 'Fatal': 0}. Warnings include pinned dependency versions, target SDK, backup policy configuration and kapt; they remain release-review work.
- ARM64 liblunar ELF LOAD alignment: 0x4000 (16 KiB). Debug APK signature verified. No physical-phone capture performance is inferred from emulator metadata.
- Source JPEG and packaged JPEG are byte-identical; SHA-256 9cd1408cdb8de8d3912a59096de1dea7d3b941d06028a579687d1ed9e355f320.

## Retained failures and corrections
Initial offline dependency/lint resolution failures and a test-only Room cleanup compilation error are retained. Earlier UI runs exposed asynchronous preference-write timing; tests now await completed selections and isolate language/theme state. A persistence matcher was strengthened to exclude editable field text. No assertion was removed. Visual review corrected dark system icons, the landscape navigation height and Android's splash mask cropping.

## Remaining work
Phase 1 still needs Hilt integration and wider accessibility/API29/hardware validation. Phases 2–10 remain open, including recording, all scientific image processing and reference validation, real-image ephemeris rendering/atlas, export, performance, compatibility and production signing. No Xiaomi installation or store publication was performed in this checkpoint.

Cold launch after the final splash correction reported 2,494 ms on this API35 emulator (single development-build measurement, not a hardware performance benchmark). The launch recording was visually checked through the transition to the home screen. System-bar icons remain readable after the fade.
