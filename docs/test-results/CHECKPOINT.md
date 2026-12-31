# LunarCaptures 0.3.1 splash checkpoint — 31 December 2026

Six targeted emulator tests passed (35.29 s). Both portrait Greek large-text and landscape English screenshots were inspected; four equal cards and Open studio fit without scrolling. No launch replay after rotation/recreation. Build and APK signature verification passed. Installed on Xiaomi: versionName=0.3.1, versionCode=4; cold launch Status: ok. Physical splash appearance has not been separately reviewed. Full 32-test suite was not rerun. Production completion remains no.

# LunarCaptures 0.3.0 development checkpoint — 31 December 2026

Production completion: no. Local project: /home/ioannisb/Development/LunarCaptures. **LunarCaptures 0.3.0/code3 is installed on Xiaomi.** Existing Demo session and 5-second recording remained present. The final physical review verified full-screen portrait/landscape bounds, all recording controls within the display, and swipe-right session confirmation followed by cancellation. No user recordings were deleted or newly recorded during verification. Original phone rotation settings were restored.

## Implemented
- Immersive aspect-fit camera view, corrected double sensor rotation, 48dp top icon bar and 56dp recording toolbar. Focus/exposure controls appear on demand. Processing images support full-screen pinch/drag inspection with displayed preview dimensions.
- Full-screen dialogs explicitly handle OEM status/cutout insets; the Xiaomi window now begins at y=0 instead of y=130. Recording controls are entirely within the screen in both orientations. Capture/inspection dialogs keep the screen awake while visible.
- Orientation/screen-size updates resize the same activity, preserving camera session, manual focus and processing state. Video orientation metadata remains fixed at recording start. Backgrounding or explicit camera close still finalizes recording.
- Swipe right on a session/video opens a localized confirmation. Cancel preserves data. Session deletion detaches its clips; video deletion removes only the private copy and associated results. Room v4 tombstones prevent recovery from resurrecting deleted clips and retry interrupted cleanup. Imported external originals remain untouched.
- Gaussian Richardson–Lucy studio: sigma 0.4–4 original pixels, 1–30 iterations, original-scale crop preview, before/after, cancellation and immutable result versions with float FITS metadata. No regularized/blind deconvolution claim; compressed Y only approximates the assumed observation model.

## Evidence available
- Initial restoration/full-screen regression suite: 26/26, 180.181 seconds.
- Expanded 29-test run: first 28 checks passed, including recording through actual orientation change, session detachment, interrupted-deletion recovery, right-swipe/cancel/confirm. Last processing UI test failed because Android returned a null screenshot. Its helper now retries capture; the final focused rerun passed **7/7 in 174.575 seconds**, including recording, swipe deletion, processing/rotation, image inspection and geometry. Host connection ended before final output; device TestRunner log retained.
- Final Xiaomi inset correction: three camera tests passed. Processing test initially raced the asynchronous clip list; it now waits for that observable state, then passed (39.183 s), including full-screen image rotation/recreation. Test failures and corrected reruns are retained.
- Seven Kotlin tests passed. Native numerical tests and ASan/UBSan passed. Independent dense forward/adjoint/RL comparison passed; synthetic blur MSE 3.0991 → 0.148372, fixture-specific only.
- Astropy independently read the restoration FITS. Build/lint passed; 21 warnings, zero errors/fatal issues. Wider OS/device/real-lunar/performance gates remain open.
- Earlier test-selector and Compose API opt-in failures retained with their corrections. No user recordings were deleted by tests; destructive tests use generated emulator fixtures.

## Remaining scope
Phase 6 is an initial implementation, not completion of all processing. Multipoint/drizzle, RAW/SER/high-bit-depth input, further restoration/color tools, observatory/atlas, advanced gallery/export, real lunar benchmarks, wider device validation and production signing remain open in BUILD_PLAN.md.
