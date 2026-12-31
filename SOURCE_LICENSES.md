Kotlin and AndroidX use Apache 2.0. See https://github.com/JetBrains/kotlin/blob/master/license/LICENSE.txt and https://github.com/androidx/androidx/blob/androidx-main/LICENSE.txt. Activity Compose 1.9, Material3 1.3 and Lifecycle 2.8 target Android including API 29. JUnit 4 (EPL 1.0) and AndroidX testing libraries are test-only dependencies. Android SDK and NDK are build prerequisites subject to Android SDK terms. No redistribution of the toolchain.

Room 2.6.1 and DataStore Preferences 1.1.7 are AndroidX Apache-2.0 libraries. Versions are pinned for the existing Kotlin 2.0/AGP 8.8 build. Compatibility is checked by the Android build and emulator gates, not inferred from a license. Documentation: https://developer.android.com/training/data-storage/room/migrating-db-versions and https://developer.android.com/topic/libraries/architecture/datastore .

## Real Moon branding image
- Credit: NASA; Clementine spacecraft data from 1994. Historical composite of real spacecraft images, not a live Moon phase and not generated art.
- Source: https://science.nasa.gov/image-detail/amf-gsfc_20171208_archive_e001982/
- Original asset: https://images-assets.nasa.gov/image/GSFC_20171208_Archive_e001982/GSFC_20171208_Archive_e001982~orig.jpg
- Media guidance: https://www.nasa.gov/nasa-brand-center/images-and-media/ (reviewed 2026-12-31). No NASA logo, people or endorsement claim is included.
- Stored original JPEG is unchanged: 1536 × 864; SHA-256 `9cd1408cdb8de8d3912a59096de1dea7d3b941d06028a579687d1ed9e355f320`. Android drawable bounds and Compose ContentScale crop/scale it for the icon and UI. No lunar surface features are synthesized. Night mode applies a display-only red-luminance filter.

## Native processing runtime
The numerical kernels are original implementations of documented mathematical operations, not copied application code. The app now statically links the NDK's libc++ runtime. The installed NDK 29 LLVM notice is included verbatim in `app/src/main/assets/llvm-runtime-notices.txt`; it contains Apache-2.0/LLVM exceptions and component notices. OpenCV technical documentation is cited for formulas; OpenCV itself is not yet linked. Astropy/Numpy/FFmpeg are host/test tools only and are not bundled in the main APK. Full dependency/license release audit remains open.

## Launch camera artwork
The four camera cards are original vector illustrations drawn by native Compose Canvas in LaunchIntro.kt, not camera photographs or hardware compatibility claims. The Moon remains the NASA photograph credited above.
