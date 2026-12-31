# LunarCaptures
Capture the Moon. Reveal the Details.

Native Android lunar imaging workspace, developed locally in English, Greek and Spanish. Version **0.3.0 is a development checkpoint**, not completion of the full specification in MASTER_PROMPT.md.

## Working workflow
1. Create a session in Projects.
2. In Camera, explicitly grant camera access and start preview. Choose an available camera/format, duration and session; open the immersive viewfinder and use its compact icon toolbar. Focus/exposure controls expand only when requested. Record silent compressed MP4. Leaving the camera stops and saves the clip. Portrait/landscape changes resize the view without recreating the activity; a recording retains the orientation metadata chosen at its start.
3. In Processing, choose a local recording or import a video through Android's document picker. The app copies imports without changing their source.
4. Analyze frames sequentially. Review relative Laplacian sharpness, Sobel energy, luminance statistics, the histogram and individual frames. Select a percentage and optionally include/exclude frames manually. Analysis and selections persist locally.
5. Stack selected frames using global subpixel translation and registered mean accumulation. Unreliable matches are rejected and borders cropped to the common overlap. Save/export the unsharpened 32-bit floating FITS master.
6. Open Wavelet Studio for six B3-spline à trous layers, soft thresholds, approximate before/after preview and original-resolution application. Every saved edit is a separate version; the original master remains unchanged. Export the saved edit as floating FITS.

7. Open Restoration Studio for Gaussian Richardson–Lucy, original-scale crop preview, bounded iteration controls and a separate floating FITS result. More iterations can amplify noise/ringing; the compressed-video model is approximate.
8. Swipe right on a session or video for a delete confirmation. Session deletion keeps videos; video deletion removes its private copy and associated processing results. Imported source files are never deleted.
9. Tap the expand icon on processing images for full-screen pinch/drag inspection; the displayed preview resolution is shown.

Seven palettes, adaptive portrait/landscape navigation and a photographic NASA/Clementine Moon icon/splash are included. Red mode changes display colors, not saved image data. No network permission, account, analytics or cloud processing is used.

## Scientific limits
This initial processing path supports 8-bit SDR decoded video luminance, not sensor RAW or calibrated photometry. Sharpness can be inflated by noise/compression and is not an atmospheric seeing measurement. Global registration is not multipoint atmospheric correction; averaging is not drizzle. Wavelets modify existing detail and can amplify noise/ringing. Reduced previews are approximate; FITS retains floating values outside the preview's 0–255 display range.

Input bounds: 1 GiB, up to 4K UHD subject to memory checks, 20,000 decoded frames and one hour. Capture duration is at most 60 seconds. Hardware reports are candidates; actual camera session creation determines whether recording works. See CAMERA_COMPATIBILITY.md, IMAGE_PROCESSING.md and BUILD_PLAN.md for implemented scope and unfinished features.

## Build and test
Set JAVA_HOME to JDK 17 and ANDROID_HOME to the Android SDK. `./setup.sh` installs the pinned SDK/NDK components and builds the app. Dependencies are pinned; first resolution requires network access. The debug APK includes ARM64 and emulator x86_64, minimum Android 10/API29.

```bash
./test-native.sh
./gradlew testDebugUnitTest assembleDebug assembleDebugAndroidTest lintDebug
./test-emulator.sh emulator-5554
```

The fixture runner refuses physical-device serials, identifies the AVD and preserves existing sessions. Use a test emulator: it changes permissions/appearance and adds synthetic test recordings. See TEST_PLAN.md and docs/test-results for exact outcomes and retained failures. Screenshots of processing use clearly documented synthetic test data; they are not actual lunar observations.
