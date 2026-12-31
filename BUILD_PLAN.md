# LunarCaptures build plan
Updated 2026-12-31. Installed checkpoint: **0.3.1 development, code 4**. Camera physical review remains from 0.3.0. Production complete: **no**. The user requested continuing every remaining step and testing each phase on the emulator.


| Phase | Current working scope | Remaining work / acceptance gates |
|---|---|---|
| 1 — Foundation | Native Kotlin/Compose, Room v4 migrations, DataStore, EN/EL/ES, seven palettes, real NASA Moon icon/splash; emulator-tested | Hilt/module separation, API29, complete accessibility/device review |
| 2 — Capture | Camera2 preview, standard AVC/HEVC candidates, silent bounded MP4, supported ISO/exposure/focus, session association, private library/playback, safe finalization/recovery | Physical/OEM stream matrix, additional manual controls, live histograms/focus aids, presets, high-speed/RAW/YUV/SER, measured timestamps/dropped frames |
| 3 — Lucky imaging | Sequential bounded 8-bit Y decoding, native Laplacian/Sobel metrics, graph/histogram, percentage/manual selection, individual inspection, persistent single-frame reference | ROI/ranges, other metrics/formats/bit depths, robust corruption handling, averaged/iterative reference, representative lunar data |
| 4 — Stacking | Global NCC subpixel translation, reliable-match rejection, bilinear registered mean, common crop, float master and per-frame provenance | Multipoint/rotation/scale/optical-flow, robust/weighted stacking, calibration and drizzle; real-lunar validation |
| 5 — Wavelets | Six B3-spline à trous layers, soft thresholds, mean preservation, approximate preview, before/after, full-size saved versions and FITS | Other wavelet families, advanced masks/noise/halo controls, user preset interchange, GPU performance |
| 6 — Restoration/color | Gaussian Richardson–Lucy native numerical gate passed; translated studio, original-scale crop preview, immutable results/FITS implemented; initial 26-test emulator gate passed; final focused UI/deletion/rotation gate passed 7/7 | Deconvolution/PSF families and regularization, other sharpening/denoising, color/RGB curves, broader non-destructive history |
| 7 — Observatory | Not implemented | Validated ephemerides, location/time planning, photographic atlas and terminator tools |
| 8 — Gallery/export | Local originals/results and explicit floating FITS import/export-provider checks | Full gallery/storage tools, high-bit-depth PNG/TIFF, MediaStore albums, Sharesheet/presentation cards |
| 9 — Advanced | Not implemented | Real drizzle, tracking/identification, batch processing, optional documented external cameras and GPU/CPU parity |
| 10 — Production | Build/lint, native sanitizers, emulator automation and numerical references | Physical/OS matrix, real-lunar/large-data benchmarks, full security/license/accessibility audits, release signing and store deliverables |

## Verified checkpoint evidence
- Full API35 emulator gate: **21/21 passed, 102.121 s**. Includes capture/decode, import/export provider byte fidelity, analysis/stack/wavelet preservation, cancellation, JNI bounds/lifetime and complete translated UI flow/recreation.
- Seven Kotlin unit tests passed; native buffer, quality, registration/stacking and wavelet suites passed, numerical suites under ASan/UBSan.
- Native synthetic registration: worst tested per-axis error 0.039722 px; wavelet independent-reference max difference 0.000028177 code units. Fixture-specific only.
- Astropy independently read exact-value, emulator-stacked and wavelet-edited floating FITS files.
- Build/lint passed: 20 warnings, zero errors/fatal issues. Wider production gates remain open.
- Xiaomi installation succeeded; package query confirms 0.2.0/code2 and launch returned `Status: ok`. User confirmed the live Xiaomi preview works. Physical recording quality/throughput has not yet been measured.
- No original recordings, prior releases or other projects were deleted. ScienceNews remains paused.

## Completed usability correction
The Xiaomi user reported a small, sideways camera field, oversized controls and restarts on rotation. The new immersive viewfinder uses compact 48dp/56dp icon bars, on-demand focus/exposure controls and corrected TextureView orientation. Activity resize handling preserves recording and processing during rotation. A physical-only 130px dialog inset was found and corrected; portrait/landscape toolbar bounds were verified directly on Xiaomi. Visible capture/inspection keeps the screen awake.

Swipe right opens a localized confirmation. Sessions detach their clips; video deletion uses durable tombstones and deletes its app-private derived results. Cancel and cleanup recovery passed emulator tests. Session swipe/cancel was also verified on Xiaomi without deleting user data.

## Latest validation
Initial restoration/full-screen suite: 26/26 passed. Expanded run: 28 checks passed before a screenshot-capture failure in the last UI test. Corrected final focused rerun: 7/7 passed, 174.575 s. After the Xiaomi inset correction, all three camera tests passed; the processing test needed an explicit wait for its asynchronous library, then passed in 39.183 s. Numerical/native/independent FITS evidence remains valid. See docs/test-results/CHECKPOINT.md for exact scope and retained failures.

## Next sequence
1. Continue Phase 6 restoration/sharpening/color requirements, with numerical references and emulator gates.
2. Address remaining capture/stacking requirements and representative physical lunar recordings; do not infer performance from emulated fixtures.
3. Continue observatory, gallery and advanced requirements with separate evidence. An initial slice is not completion of a whole phase.

All 42 specification sections remain tracked in `docs/requirements.json`. Detailed historical progress/failures are retained in `docs/test-results/BUILD_PLAN-history-through-wavelets.md` and test logs.

## Splash checkpoint 0.3.1
Six targeted emulator checks passed in 35.29 seconds: portrait Greek at 1.3 font scale, landscape English, equal card bounds, launch lifecycle/rotation, foundation and Moon branding. APK signature verification passed; Xiaomi install succeeded, package version confirmed and cold launch returned Status: ok. Full 32-test suite was not rerun for this visual patch.
