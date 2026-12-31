# Build plan
1. In progress. ARM64 foundation, project persistence, language and palette selection, native memory planning, Camera2 enumeration. Gate on compilation, unit tests and device verification. Room and DataStore migration now implemented and emulator-tested. Hilt, API29 and wider hardware/accessibility gates remain open.
2. Camera2 recording and live assistance. Validate actual stream combinations on phones.
3. MediaExtractor and MediaCodec decoding, quality ranking and selection against known blur fixtures.
4. Subpixel registration, multipoint stacking and master export. Measure alignment residuals.
5. Six-scale wavelet editing. Test perfect reconstruction at unity.
6. Restoration and color pipeline. Test intensity and clipping.
7. Observatory and atlas. Verify ephemerides against published data.
8. MediaStore gallery, export and sharing.
9. Tracking, external cameras, GPU acceleration and measured CPU parity.
10. Hardware matrix, performance, localization, privacy and release review.

## Build verification
The renamed LunarCaptures debug build passed assembleDebug and testDebugUnitTest (two tests). Host C++ assertions passed. APK signature verification and manifest inspection confirmed io.lunarcaptures and ARM64 plus x86_64. The file is a development build. Device capture and scientific workflow validation are outstanding.

## Active continuation — 2026-12-31
Phase 1 foundation verification is active. The original source supports session creation, camera metadata inspection and themes/languages only. No acquisition or processing feature is claimed complete. All 42 specification sections are now tracked in docs/requirements.json.

The requested emulator gate targets the existing API35 AVD SolarWatch_API_35 (emulator-5554); no physical-phone installation is part of this test. NDK was aligned to the installed 29.0.14206865 toolchain. Added instrumentation checks for Unicode session persistence, recreation and language/theme changes. Native host assertions passed. The first offline build could not resolve the uncached AGP 8.8.2 dependency; an online dependency-resolution build is running.

Next: complete emulator baseline, then preserve existing data while migrating SQLiteOpenHelper to Room and activity preferences to DataStore. Production capture, processing, astronomy, export and compatibility gates remain open.

### Baseline emulator gate — passed
API35: 2/2 session/language/theme tests passed (36.224 s), and camera denial/retry/reported-capability test passed (12.608 s). Kotlin unit tests passed 2/2; native host assertions passed. Real emulator inspection found dark status-bar icons on a dark background; the fixed build passed the gate. These are foundation checks, not recording or image-quality validation.

### Persistent-storage upgrade — implementation complete, validation pending
Room v2 and Preferences DataStore replace the initial storage mechanisms. Migration retains existing session IDs, names and timestamps. Preference values are bounded; asynchronous save failures no longer discard session input. Database migration, preference migration/reopening and invalid-value tests are added. Full build and emulator reruns are pending. Hilt and broader foundation accessibility/device gates remain open.

### Foundation/UI and real-Moon branding checkpoint — verified, not production complete
Final API35 suite passed 8/8 (42.891 s): migrations, session persistence, languages, themes, permission denial/retry, capability reporting, portrait/landscape and real launcher-icon geometry. Enlarged-text checks also passed; see docs/test-results/CHECKPOINT.md for exact gate scope and retained failures. Native host assertions, two Kotlin tests, build and lint passed.

The requested polished interface and real NASA/Clementine image are implemented, including a full-disc photographic splash with zoom/fade and localized credits. Existing sessions are preserved. Current source/APK remains version 0.1.0 development. Phase 1 has remaining Hilt/accessibility/API29/physical-hardware gates; phases 2–10 are not complete. Next functional milestone is Camera2 preview/recording with validated stream combinations.

## Active continuation — acquisition and scientific processing
Phase 2 is active: implement a real Camera2 preview/MP4 recording path, runtime camera/encoder capability intersection, bounded duration, lifecycle-safe finalization and a persistent recording library. Gate on actual recorded files, readable video tracks and lifecycle/error tests on API35. Emulator frames are synthetic camera scenes and cannot establish optical quality, physical-camera frame rate or real-phone thermal performance.

Then phase 3: sequential MediaExtractor/MediaCodec luminance decoding and native quality measurements, with known blur fixtures and explicit bounds. Neither full phase nor production completeness will be inferred from these initial slices.

### Phase 2 recording slice — emulator gate passed
Actual emulator Camera2 preview/recording test passed (19.572 s): a bounded five-second MP4 and a second recording finalized during activity recreation; metadata and a single silent video track validated. Foundation regression passed 8/8 (44.498 s), including the v1→v3 database migration. Kotlin tests and native buffer checks passed. Capture currently supports standard AVC/HEVC candidates, duration presets, hardware-gated manual exposure/focus, grid, local clips and playback. Unsupported stream combinations fail visibly. Rotation ends and saves the current recording. Physical sensor behavior, high-speed/RAW/SER, histograms and remaining advanced controls are outstanding.

Phase 3 now active: a bounded sequential 8-bit luminance decoder and native Laplacian/Tenengrad analysis; numerical contract recorded in SCIENTIFIC_REFERENCES.md before implementation. Integration gate pending.

### Phase 3 initial analysis gate — passed
API35 analysis/processing UI tests passed 5/5 (13.396 s): all 12 H.264 fixture frames decoded with ordered presentation timestamps, blurred frames ranked below sharp frames, cropped/padded Y-plane addressing and invalid native bounds checked, cancellation preserved both previous results and source bytes, orphan recovery was idempotent and corrupted video rejected. The quality graph, percentages, reference preview and English/Greek UI survived recreation. Host native exact/reference/blur tests passed with ASan/UBSan. Native build failures (exception/runtime configuration) were retained and corrected. This gate covers the initial 8-bit full-frame analysis path, not all phase-3 features or scientific validation on real lunar captures.

### Integrated acquisition/analysis gate — passed
15/15 API35 tests passed (93.231 s). The recording test now also decodes the captured MP4 and confirms its frame count. Added bounded/cancellable import copying, individual-frame extraction, persistent percentages/manual inclusions/exclusions, and recovery exclusion for files still being written. Native sanitizer tests passed. Actual SAF picker/provider interaction, physical cameras, HDR/high-bit-depth decoding and ROI/reference-averaging remain open.

Phase 4 initial slice now active: global normalized-correlation translation with subpixel peak fitting, registered mean accumulation, common-overlap cropping and floating-point master preservation. Numerical acceptance and FITS contracts are recorded before implementation. No multipoint/drizzle claim will be made for this initial global path.

### Phase 4 global stack slice — passed
3/3 API35 stack/UI tests passed (14.977 s): selected-frame decoding to a six-frame floating master, original/master preservation during cancellation, changed-source rejection, JNI handle lifetime/bounds, UI preview and recreation. Native synthetic translation tests recovered tested shifts with worst per-axis error 0.039722 pixels (128×96) and <0.03 pixels on the 1280×720 fixture; exact fractional mean and constant-image rejection passed under ASan/UBSan. Stacked synthetic MSE was 0.036259 code-value². These figures are fixture-specific, not real-lunar performance guarantees. Astropy independently verified both the exact-value FITS fixture and the emulator-generated six-frame master. Full phase 4 remains open for multipoint/rotation/scale registration, robust stacking methods and real-lunar validation.

Next active slice: phase 5 B3-spline à trous six-scale wavelets, with unity reconstruction, independent reference and cancellation tests before UI integration. The unsharpened master must remain immutable.
