# Verification

Run `./test-native.sh` with JAVA_HOME set. Four executables cover buffer accounting; exact/reference/blur quality metrics; global translation and mean stacking; and wavelet reconstruction/reference agreement/cancellation. The three numerical suites use ASan/UBSan and warnings-as-errors. Synthetic inputs are test-only.

Run `./gradlew testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug`. Kotlin tests cover localization contracts, rotation arithmetic, stable/manual selection and exact FITS layout/fractional values. `app/build/test-fixtures/float-master.fits` can be independently checked with Astropy using `tests/verify_fits.py`.

Run `ANDROID_HOME=/path/to/sdk ./test-emulator.sh emulator-5554` against a known API35 emulator. The script refuses physical devices, identifies the AVD, upgrades without clearing sessions and requires the explicit **OK (21 tests)** result. A zero adb exit code alone is not a pass.

## Emulator checks
- Room 1→2→3 migration, retained Unicode/IDs/timestamps, DataStore migration and invalid preference bounds.
- Session persistence, language/theme recreation, camera permission denial/retry and reported metadata.
- Portrait/landscape, Greek/light styling and full-disc real-Moon icon geometry.
- Actual virtual-camera recording, five-second automatic stop, safe recreation finalization, repeat-stop handling, readable silent video track and matching decoded frame count.
- Ordered H.264 decoding, padded/cropped Y-plane copying, invalid input/JNI rejection and sharp/blurred fixture ranking.
- Cancellation preserves original bytes and previous analysis; orphan recovery is idempotent and active files excluded.
- Bounded import copying, ContentResolver import/export through an owned MediaStore document, exact source/master byte preservation.
- Native stack handle lifecycle; streamed selection/registration; float master persistence; changed-source and cancellation rejection.
- Wavelet unity reconstruction, invalid parameters, native cancellation, mean preservation, immutable master and saved recipe reopening.
- Complete processing UI through saved wavelet output, manual percentage, previews, English/Greek and activity recreation.

Tests create synthetic clips and test sessions only on the emulator. Document tests delete only their own temporary exported MediaStore rows. Source recordings saved inside the test app are retained to support review screenshots. Generated video comes from `tests/generate_quality_fixture.py`; no test fixtures are bundled in the main APK.

## Additional gates still open
API29/device matrix, physical ARM64 cameras, real lunar videos, high-speed/HDR/RAW/SER, 4K/long-video memory/thermal stress, full SAF picker UI interactions, accessibility audit, multipoint/drizzle/restoration/astronomy algorithms and release signing. Earlier enlarged-font checks predate the new processing screens; repeat them before production acceptance.

## Restoration and full-screen checkpoint
The suite now includes native JNI restoration bounds/cancellation, immutable save/reload and FITS metadata, original-pixel-scale crop checks, preview geometry across four sensor and display rotations, full-screen portrait/landscape capture, manual-focus visibility and compact toolbar size assertions. The processing flow opens restoration, saves, expands the image and recreates the activity. Tests use synthetic inputs only. Exact final outcomes are recorded in docs/test-results/CHECKPOINT.md.
