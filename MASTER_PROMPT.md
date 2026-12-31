# LunarCaptures
## Professional Lunar Astrophotography Studio for Android

**Slogan: Capture the Moon. Reveal the Details.**

## 1. Project mission

Act as a senior Android software architect, astrophotographer, astronomical image processing specialist, computer vision engineer, optical systems specialist and professional UI/UX designer.

Design and develop a complete, production-ready native Android application named **LunarCaptures**, suitable for publication on Google Play.

LunarCaptures must provide a complete lunar astrophotography workflow directly on Android devices, combining professional video acquisition, lucky imaging, frame alignment, image stacking, wavelet processing, deconvolution, color correction and lunar observation planning.

The application should be inspired by the scientific capabilities of:

- FireCapture.
- SharpCap.
- AutoStakkert.
- RegiStax.
- AstroSurface.
- PIPP.
- Professional photographic editing applications.

Do not copy proprietary source code, graphical interfaces or copyrighted assets from these applications.

Develop original implementations using documented scientific image processing algorithms and appropriately licensed libraries.

The application must operate locally without requiring an internet connection for image capture, stacking or processing.

No mandatory registration, subscriptions or cloud processing.

## 2. Technology stack

Use:

- Kotlin.
- Jetpack Compose.
- Material Design 3.
- Clean Architecture.
- MVVM.
- Kotlin Coroutines and Flow.
- Hilt dependency injection.
- Android Camera2 API.
- MediaCodec.
- MediaExtractor.
- Android NDK.
- C++17 or newer.
- JNI.
- OpenCV.
- ARM NEON optimization.
- OpenGL ES or Vulkan where beneficial.
- Room database.
- Android DataStore.
- Android MediaStore.
- WorkManager where appropriate.
- Gradle Kotlin DSL.

Use native C++ for computationally intensive image processing algorithms.

Implement GPU acceleration where supported and provide reliable CPU fallbacks.

Target Android 10 and newer, subject to dependency compatibility.

Support ARM64 Android devices, smartphones and tablets.

## 3. Application languages

Implement complete localization for:

- English.
- Greek.
- Spanish.

Automatically detect the device language and allow manual language selection.

All camera controls, processing parameters, scientific information, notifications and documentation must be localized.

## 4. Professional user interface

Create a premium astrophotography interface inspired by professional astronomical imaging software and modern photographic editing applications.

The application must feature:

- AMOLED black backgrounds.
- High-resolution lunar imagery.
- Elegant scientific typography.
- Smooth transitions.
- Interactive histograms.
- Real-time camera overlays.
- Responsive processing sliders.
- Before-and-after comparisons.
- Full-screen image previews.
- Pinch-to-zoom.
- Adaptive landscape and portrait layouts.

Include themes:

- Lunar Silver.
- Deep Space.
- AMOLED Black.
- Apollo.
- Blue Moon.
- Observatory Red.
- Light Mode.

The camera interface must be particularly optimized for landscape orientation.

Provide a red night vision mode to preserve dark adaptation during astronomical observations.

Create an original application icon featuring a detailed lunar disk combined with a camera aperture.

## 5. Main application navigation

Create the following primary sections:

1. Home.
2. Live Capture.
3. Video Library.
4. Frame Analysis.
5. Stacking Studio.
6. Wavelet Studio.
7. Image Processing.
8. Lunar Observatory.
9. My Equipment.
10. My Captures.
11. Settings.

Implement a guided workflow allowing beginners to complete an entire lunar image processing session without understanding every advanced parameter.

Provide an expert mode exposing all scientific and technical controls.

## 6. Professional lunar video capture

Develop a professional astronomical video acquisition engine using Android Camera2.

Allow users to record lunar videos with a configurable duration of up to 60 seconds.

Supported capture durations:

- 5 seconds.
- 10 seconds.
- 15 seconds.
- 20 seconds.
- 30 seconds.
- 45 seconds.
- 60 seconds.
- Manual start and stop within the configured maximum duration.

Discover actual camera capabilities at runtime.

Support available rear camera sensors, including telephoto and periscope lenses where exposed through Camera2.

Never display unsupported camera features as functional.

### Manual camera controls

Implement hardware-supported controls for:

- ISO sensitivity.
- Exposure time.
- Shutter speed.
- Exposure compensation.
- Manual focus.
- Autofocus.
- Focus lock.
- White balance.
- White balance temperature.
- Tint where supported.
- Frame rate.
- Video resolution.
- Video bitrate.
- Optical camera selection.
- Digital zoom.
- Exposure lock.
- White balance lock.
- Optical stabilization.
- Electronic stabilization.
- Noise reduction modes.
- Edge enhancement modes.
- Camera sensor crop.
- Anti-banding.
- Lens distortion correction where supported.

Allow manual focus at infinity and fine-grained focus adjustment.

Do not assume that every Android camera supports manual sensor control.

Use device capability detection to determine available settings.

### Video resolutions

Support hardware-available recording resolutions, including:

- 640 × 480.
- 1280 × 720.
- 1920 × 1080.
- 2560 × 1440.
- 3840 × 2160.
- Additional native sensor resolutions where supported.

### Frame rates

Support available frame rates:

- 15 FPS.
- 24 FPS.
- 25 FPS.
- 30 FPS.
- 50 FPS.
- 60 FPS.
- 120 FPS.
- 240 FPS where supported.

Validate supported combinations of resolution, frame rate, exposure time and camera sensor.

High-speed recording modes may restrict manual controls; communicate these limitations clearly.

### Capture formats

Support:

- H.264 video.
- H.265/HEVC video.
- High-bitrate MP4.
- YUV frame sequences.
- Uncompressed or lossless frame acquisition where technically supported.
- SER astronomical video format.
- RAW_SENSOR frame sequences where exposed by the camera hardware.

Distinguish standard compressed video recording from scientific lossless or sensor RAW acquisition.

Do not label processed YUV or decoded MP4 frames as sensor RAW data.

Implement storage and throughput checks before starting high-volume capture sessions.

### Region of interest

Implement configurable region-of-interest capture or processing.

Allow the user to select:

- Full lunar disk.
- Lunar terminator.
- Individual crater.
- Lunar mountain region.
- Custom rectangular region.

Support predefined ROI dimensions where appropriate.

Clearly distinguish actual hardware sensor cropping from software cropping.

## 7. Live capture assistance

Implement professional live camera tools:

- Real-time luminance histogram.
- RGB histogram.
- Exposure clipping indicators.
- Overexposure warnings.
- Zebra patterns.
- Focus peaking.
- Center crosshair.
- Rule-of-thirds grid.
- Lunar disk alignment overlay.
- Real-time sharpness indicator.
- Frame rate monitor.
- Dropped frame counter.
- Recording duration.
- Captured frame counter.
- Available storage.
- Battery level.
- Device temperature where accessible.
- Estimated recording file size.

Create an automatic lunar exposure assistant that analyzes the lunar disk rather than the surrounding dark sky.

Allow users to select a lunar region for exposure and focus measurements.

Avoid clipping bright lunar features.

Provide configurable capture presets:

- Full Moon.
- Crescent Moon.
- First Quarter.
- Last Quarter.
- Lunar Terminator.
- Crater Close-up.
- Telescope Eyepiece Projection.
- Smartphone Telephoto.
- Lunar Eclipse.
- Earthshine.

Presets must remain editable and respect hardware limitations.

## 8. Automatic lunar detection and tracking

Implement computer vision algorithms to detect the Moon in the live camera preview.

Support:

- Lunar disk detection.
- Partial lunar disk detection.
- Crescent Moon detection.
- Lunar limb detection.
- Center estimation.
- Apparent disk size estimation.
- Frame-to-frame lunar movement tracking.
- Lunar surface feature tracking.
- Automatic software ROI repositioning.

Provide visual guidance when the Moon moves outside the selected capture area.

Implement optional software tracking for unstabilized telescopes and smartphone tripods.

Software tracking must not be presented as physical telescope mount tracking.

Avoid interpolating or resampling original acquisition frames unnecessarily.

## 9. Video import and management

Allow users to import existing lunar recordings from Android storage.

Support:

- MP4.
- MOV where supported.
- AVI where supported.
- SER.
- Compatible astronomical image sequences.
- FITS image sequences where technically feasible.

Use Android Storage Access Framework.

Display video metadata:

- Resolution.
- Duration.
- Frame rate.
- Codec.
- Bit depth.
- Estimated frame count.
- File size.
- Capture date.
- Camera information where available.

Allow users to trim recordings, select frame ranges, exclude damaged sections and create processing projects.

Preserve original recordings.

## 10. Frame extraction engine

Develop a high-performance video decoding engine using MediaExtractor, MediaCodec and native decoders where required.

Extract frames without unnecessary color conversion or repeated compression.

Preserve the highest available bit depth and dynamic range.

Support:

- Sequential frame decoding.
- Frame sampling.
- Frame range selection.
- Timestamp preservation.
- Monochrome conversion.
- RGB processing.
- Bayer pattern handling for compatible raw formats.
- Dropped frame detection.
- Corrupted frame rejection.

Process large recordings incrementally.

Never load an entire high-resolution video into device RAM.

Use disk-backed temporary storage, memory-mapped files or streaming processing where appropriate.

## 11. Lucky imaging quality analysis

Implement a scientific frame quality estimation engine inspired by astronomical lucky imaging workflows.

Evaluate every frame using configurable metrics:

- Variance of Laplacian.
- Tenengrad gradient.
- Sobel gradient energy.
- Local contrast.
- High-frequency energy.
- Edge sharpness.
- Motion blur estimation.
- Atmospheric distortion estimation.
- Exposure consistency.
- Saturated pixel percentage.
- Signal-to-noise estimation where applicable.

Allow quality evaluation using the entire frame or selected lunar surface regions.

Normalize quality scores and sort frames from best to worst.

Create an interactive frame quality graph displaying:

- Frame number.
- Relative quality.
- Selected frames.
- Rejected frames.
- Quality distribution.
- Sharpness variation over time.

Allow users to inspect individual frames.

Support manual frame inclusion and exclusion.

Provide stacking selection presets:

- Best 1%.
- Best 5%.
- Best 10%.
- Best 15%.
- Best 20%.
- Best 25%.
- Best 30%.
- Best 40%.
- Best 50%.
- Best 75%.
- All valid frames.
- Custom percentage.
- Custom frame count.
- Minimum quality threshold.

Allow users to generate several stacks from the same recording for comparison.

## 12. Reference frame generation

Implement reference frame selection and generation.

Support:

- Highest-quality individual frame.
- Average of the best frames.
- Iteratively refined reference image.
- User-selected reference frame.

Use reference images to improve registration stability.

Allow users to inspect the reference before starting the stacking process.

## 13. Frame alignment and stabilization

Develop an advanced astronomical image registration engine.

Support:

- Global translation alignment.
- Phase correlation.
- Normalized cross-correlation.
- Feature-based registration.
- Subpixel alignment.
- Rotation correction.
- Scale correction where necessary.
- Optical flow.
- Local displacement estimation.
- Lunar limb alignment.
- Surface feature alignment.

Implement different alignment modes:

- Full lunar disk.
- Partial lunar disk.
- Lunar surface.
- Crater close-up.
- Automatic mode.

Use robust rejection of incorrect feature matches.

Provide an alignment preview before stacking.

Preserve scientifically meaningful lunar surface structures.

## 14. Multipoint alignment

Implement multipoint alignment similar in concept to professional planetary stacking software.

Allow users to place alignment points manually or automatically.

Support configurable alignment point sizes:

- 24 pixels.
- 32 pixels.
- 48 pixels.
- 64 pixels.
- 96 pixels.
- 128 pixels.
- Custom size.

Automatically select suitable high-contrast lunar features.

Avoid placing alignment points exclusively on empty sky or low-information regions.

Estimate local atmospheric distortions for each alignment region.

Implement smooth blending between overlapping alignment regions to minimize seams and registration artifacts.

Provide a visualization of alignment points and local registration confidence.

Support automatic rejection of unreliable alignment regions.

## 15. High-precision image stacking engine

Implement a native high-performance stacking engine.

Support:

- Arithmetic mean stacking.
- Quality-weighted mean stacking.
- Median stacking.
- Sigma-clipped mean stacking.
- Winsorized stacking where appropriate.
- Outlier rejection.
- Local quality-weighted stacking.
- Multipoint stacking.
- Subpixel stacking.

Use high-precision accumulators to prevent overflow and unnecessary quantization.

Maintain internal processing precision using 16-bit integer or 32-bit floating-point image buffers as appropriate.

Provide optional:

- Background normalization.
- Brightness normalization.
- RGB channel alignment.
- Bad pixel rejection.
- Dark frame calibration.
- Flat field calibration.
- Border cropping.
- Edge artifact reduction.

Calibration operations must account for the original acquisition format and camera processing pipeline.

Allow stacking output at:

- Original resolution.
- 1.5× drizzle.
- 2× drizzle.
- 3× drizzle where memory and data quality permit.

Implement a genuine drizzle reconstruction algorithm using subpixel sampling information.

Do not implement ordinary image enlargement and label it as drizzle.

Explain that drizzle cannot recover detail that was never captured.

## 16. Stacked master image

After stacking, create a high-precision unsharpened master image.

This image must become the foundation of all subsequent processing.

Support:

- 16-bit TIFF.
- 16-bit PNG.
- FITS.
- 32-bit floating-point FITS where appropriate.
- High-precision internal project format.

Preserve:

- Source video information.
- Number of extracted frames.
- Number of stacked frames.
- Stacking percentage.
- Alignment method.
- Quality metrics.
- Processing bit depth.
- Capture timestamp.
- Equipment information.
- Stacking parameters.

Never overwrite the original stacked master.

Clarify that the master image is a derived scientific image, not original camera sensor RAW data.

## 17. Wavelet Studio

Develop a professional multiscale wavelet processing engine inspired by RegiStax functionality.

Implement six independently adjustable wavelet layers.

Each layer must support:

- Detail enhancement strength.
- Sharpening amount.
- Noise reduction.
- Threshold.
- Layer preview.
- Reset.
- Enable or disable.

Support multiple wavelet processing schemes:

- Linear.
- Dyadic.
- Gaussian multiscale.
- Undecimated à trous wavelet transform.
- B3-spline-based multiscale decomposition.

Implement linked wavelet controls where appropriate.

Provide:

- Fine detail enhancement.
- Medium-scale detail enhancement.
- Large-scale contrast enhancement.
- Multiscale noise reduction.
- Edge-aware enhancement.
- Ringing suppression.
- Halo reduction.
- Brightness preservation.

All calculations must operate on high-precision image buffers.

Provide real-time previews using GPU acceleration or reduced-resolution previews when necessary.

When the user applies processing, render the complete image at full resolution.

### Wavelet presets

Create configurable starting presets:

- Natural Moon.
- High Resolution.
- Fine Crater Details.
- Lunar Terminator.
- Full Disk.
- Soft Atmospheric Conditions.
- Strong Atmospheric Turbulence.
- High Signal-to-Noise.
- Low Signal-to-Noise.
- Mineral Moon.

Allow users to save, import and export custom wavelet presets.

Presets must be starting points, not guarantees of scientifically accurate detail.

## 18. Deconvolution Studio

Implement advanced image restoration algorithms.

Support:

- Richardson–Lucy deconvolution.
- Regularized Richardson–Lucy.
- Wiener deconvolution.
- Regularized inverse filtering.
- Optional experimental blind deconvolution.

Allow configurable point spread functions:

- Gaussian.
- Moffat.
- Airy disk.
- Motion blur.
- User-defined PSF.
- Imported PSF image.

Provide controls for:

- PSF radius.
- PSF shape.
- Iteration count.
- Regularization strength.
- Noise suppression.
- Damping.
- Edge protection.
- Ringing suppression.
- Preview region.

Allow users to compare deconvolution results with the original stacked master.

Implement safeguards against unstable processing, excessive ringing and noise amplification.

Do not claim that deconvolution reconstructs objectively verified lunar features beyond the information contained in the acquired data.

## 19. Professional sharpening

Implement additional sharpening algorithms:

- Unsharp masking.
- High-pass sharpening.
- Gaussian sharpening.
- Laplacian sharpening.
- Multiscale sharpening.
- Edge-aware sharpening.
- Local contrast enhancement.
- Detail enhancement.
- Adaptive sharpening.

Provide adjustable:

- Amount.
- Radius.
- Threshold.
- Detail strength.
- Edge masking.
- Noise protection.

Allow sharpening to be applied globally or through masks.

## 20. Noise reduction

Implement high-quality noise reduction algorithms:

- Gaussian denoising.
- Median filtering.
- Bilateral filtering.
- Non-local means.
- Wavelet thresholding.
- Edge-preserving denoising.
- Chroma noise reduction.
- Luminance noise reduction.

Provide separate luminance and chrominance controls.

Preserve fine lunar surface structures.

Allow users to inspect noise reduction at 100%, 200% and 400% magnification.

## 21. Color processing laboratory

Develop a professional color processing module.

Support:

- Exposure.
- Brightness.
- Contrast.
- Gamma.
- Black point.
- White point.
- Shadows.
- Highlights.
- Midtones.
- Saturation.
- Vibrance.
- Color temperature.
- Tint.
- RGB channel gains.
- RGB channel alignment.
- White balance.
- Color balance.
- Selective color adjustment.
- Hue adjustment.
- RGB curves.
- Luminance curves.
- Levels.
- Histogram stretching.
- CLAHE.
- Local contrast.
- Background neutralization.
- Chromatic aberration correction.

Provide separate processing modes:

- Natural Color Moon.
- Monochrome Moon.
- High Contrast Moon.
- Mineral Moon.
- Earthshine.
- Lunar Eclipse.
- Inverted Moon.
- Custom processing.

Mineral Moon processing must be described as enhanced color visualization, not a calibrated mineralogical composition map.

## 22. Non-destructive processing architecture

All image processing operations must be non-destructive.

Maintain:

- Original video.
- Extracted frame information.
- Stacked master.
- Processing operation history.
- Final rendered image.
- Project metadata.

Allow users to:

- Undo.
- Redo.
- Reset individual operations.
- Disable processing stages.
- Reorder compatible processing operations.
- Save processing projects.
- Reopen previous projects.
- Create alternative processing versions.
- Compare different processing pipelines.

Implement a reproducible processing history.

Use a high-precision internal image pipeline and quantize only when exporting to formats with lower bit depth.

Avoid repeated JPEG compression during processing.

## 23. Image comparison tools

Implement professional image comparison functionality.

Support:

- Original versus processed.
- Single frame versus stacked image.
- Stacked master versus wavelet result.
- Wavelet result versus deconvolution result.
- Different stacking percentages.
- Different processing presets.
- Side-by-side comparison.
- Interactive split-screen slider.
- Synchronized zoom and pan.
- Difference visualization.
- Blink comparison.

Allow users to compare images at pixel level.

## 24. Lunar Observatory

Create a dedicated lunar information dashboard.

Display current astronomical information based on the user's location and current date.

Include:

- Current lunar phase.
- Illuminated fraction.
- Lunar age.
- Synodic month progress.
- Apparent angular diameter.
- Earth–Moon distance.
- Lunar altitude.
- Lunar azimuth.
- Moonrise.
- Moonset.
- Meridian transit.
- Current constellation.
- Selenographic colongitude.
- Optical libration in longitude.
- Optical libration in latitude.
- Position angle.
- Subsolar point.
- Upcoming lunar phases.
- Upcoming lunar eclipses.
- Perigee.
- Apogee.

Use validated astronomical algorithms.

Store astronomical calculations internally using UTC and convert to local time for display.

Allow users to select any date and time to explore historical or future lunar conditions.

## 25. Real lunar imagery

Display high-resolution real lunar imagery using verified, appropriately licensed scientific datasets.

Investigate suitable sources including:

- NASA Lunar Reconnaissance Orbiter.
- Lunar Reconnaissance Orbiter Camera.
- NASA Scientific Visualization Studio.
- NASA Moon phase visualization datasets.
- USGS Astrogeology lunar maps.
- NASA Clementine lunar imagery.

Use real lunar surface photographs and scientific texture maps to create a realistic representation of the current lunar phase.

The lunar rendering engine must account for:

- Illumination geometry.
- Lunar phase.
- Libration.
- Observer orientation.
- Position angle.
- Apparent angular diameter.
- Lunar terminator position.

Clearly distinguish:

- Actual timestamped lunar photographs.
- Historical reference photographs.
- Current simulated lunar appearance generated from real photographic textures.

Do not present a simulated lunar rendering as a live photograph of the Moon.

Display image attribution and source information.

Cache appropriate lunar textures for offline use.

## 26. Interactive lunar atlas

Develop an interactive lunar surface atlas.

Include officially recognized lunar formations where suitable datasets are available:

- Craters.
- Maria.
- Mountain ranges.
- Rilles.
- Valleys.
- Domes.
- Rupes.
- Lacus.
- Sinus.
- Landing sites.

Allow users to search lunar formations by name.

Each feature should contain:

- Official name.
- Selenographic coordinates.
- Feature type.
- Diameter or dimensions where available.
- Scientific description.
- Reference imagery.
- Current visibility.
- Estimated solar illumination.
- Upcoming favorable observation dates.

Use authoritative planetary nomenclature datasets.

Allow overlays to be enabled or disabled.

## 27. Lunar terminator planner

Implement a lunar observation planning engine.

Identify formations favorably positioned near the lunar terminator.

Provide recommendations for observing:

- Copernicus.
- Tycho.
- Plato.
- Clavius.
- Aristarchus.
- Gassendi.
- Vallis Alpes.
- Rupes Recta.
- Montes Apenninus.
- Mare Imbrium.
- Other significant lunar formations.

Calculate suitable observation windows using solar elevation at the lunar feature, lunar altitude and local visibility.

Allow users to follow individual lunar formations and receive reminders for favorable illumination.

Do not rely solely on lunar phase to determine local feature illumination.

## 28. Lunar feature identification

Implement an optional lunar feature identification engine.

Allow users to import their processed lunar image and align it with the lunar atlas.

Support:

- Automatic lunar disk registration.
- Manual orientation adjustment.
- Rotation correction.
- Mirrored image correction.
- Scale matching.
- Feature matching.
- Selenographic coordinate mapping.
- Crater label overlays.

Support images acquired through telescopes with inverted or mirrored optical configurations.

Allow users to export annotated lunar images.

Display identification confidence and permit manual corrections.

Do not present uncertain feature matches as confirmed identifications.

## 29. Equipment manager

Allow users to register multiple astrophotography equipment profiles.

Support:

- Smartphone camera.
- Smartphone telephoto camera.
- Telescope.
- Eyepiece.
- Barlow lens.
- Focal reducer.
- Smartphone telescope adapter.
- Astronomical camera.
- Optical filters.
- Mount.

Store:

- Telescope aperture.
- Telescope focal length.
- Eyepiece focal length.
- Camera sensor dimensions.
- Camera pixel size where known.
- Barlow magnification.
- Optical configuration.
- Equipment notes.

Calculate:

- Effective focal length where sufficient optical information is available.
- Effective focal ratio.
- Angular resolution.
- Image scale.
- Field of view.
- Estimated lunar disk size.
- Recommended sampling ranges.

Provide a graphical field-of-view simulator showing the Moon relative to the selected camera sensor.

For smartphone afocal imaging, account for the optical configuration rather than applying prime-focus formulas blindly.

## 30. External astronomical camera support

Design an extensible camera provider architecture.

The initial release must fully support compatible Android smartphone cameras.

Investigate optional support for:

- USB UVC cameras.
- USB OTG astronomical cameras.
- ZWO cameras.
- QHY cameras.
- Other planetary cameras.
- Network-connected capture devices.

Only implement manufacturer-specific camera support where documented Android-compatible SDKs, drivers and licensing permit.

Do not claim universal support for astronomical USB cameras.

Clearly identify supported devices and connection limitations.

## 31. My Captures gallery

Create an integrated astrophotography gallery.

Organize captures by:

- Date.
- Lunar phase.
- Equipment.
- Project.
- Processing status.
- Favorites.
- Lunar formation.
- Capture location where enabled.

Each project must contain the original recording, stacking results, processing versions and final exported images.

Allow users to inspect capture metadata and reopen processing projects.

Provide storage management tools for deleting temporary files and unused extracted frames without deleting original recordings accidentally.

## 32. Image export and Android album integration

Allow users to save processed lunar images directly to the Android photo gallery using MediaStore.

Create a dedicated album:

**LunarCaptures**

Support export formats:

- JPEG.
- PNG.
- 16-bit PNG.
- TIFF.
- FITS.
- WebP where appropriate.

Use MediaStore for compatible gallery formats and Storage Access Framework for scientific formats not reliably supported by gallery applications.

Provide export options:

- Original resolution.
- Custom resolution.
- JPEG quality.
- Lossless export.
- Color space.
- Bit depth.
- Metadata inclusion.
- Optional watermark.
- Optional lunar information overlay.
- Optional feature labels.
- Optional capture details.

Allow users to export the unprocessed stacked master separately.

Do not automatically convert high-precision scientific images into 8-bit JPEG files.

## 33. Social media sharing

Integrate the native Android Sharesheet.

Allow users to share processed images through installed applications, including:

- Facebook.
- Instagram.
- WhatsApp.
- Telegram.
- Messenger.
- Email.
- Other compatible Android applications.

Generate optional astrophotography presentation cards.

Include configurable:

- Image title.
- Observer name.
- Capture date.
- UTC time.
- Lunar phase.
- Illumination percentage.
- Telescope.
- Camera.
- Number of stacked frames.
- Stacking percentage.
- Processing information.
- LunarCaptures watermark.

Example caption:

Moon — 31 December 2026

Captured with LunarCaptures.

Video: 60 seconds.

Frames captured: 3,600.

Frames stacked: 900.

Processing: Multipoint alignment, wavelets and Richardson–Lucy deconvolution.

Generate actual values from project metadata rather than using fixed example values.

Allow users to disable watermarks completely.

Never upload images automatically without explicit user action.

## 34. Automatic processing mode

Create a beginner-friendly feature named **One-Tap Moon**.

The workflow must:

1. Import or capture a lunar video.
2. Detect the lunar disk or surface region.
3. Analyze frame quality.
4. Select an appropriate reference frame.
5. Select suitable alignment points.
6. Register the selected frames.
7. Stack the best frames.
8. Apply conservative wavelet enhancement.
9. Apply appropriate noise reduction.
10. Adjust brightness and contrast.
11. Present the final image for review.
12. Allow saving and sharing.

Provide automatic processing profiles:

- Natural.
- Balanced.
- Maximum Detail.
- Low Noise.
- Mineral Moon.

The user must always be able to access the stacked master and modify the automatically selected parameters.

Do not use generative AI to invent lunar surface details.

## 35. Expert processing mode

Expose all available capture, registration, stacking, wavelet and deconvolution parameters.

Allow expert users to build custom processing pipelines.

Support batch generation of multiple stacking percentages and processing versions.

Provide diagnostic information:

- Processing time.
- Frame quality distribution.
- Registration error.
- Rejected frames.
- Alignment confidence.
- Memory usage.
- Selected processing backend.
- Output bit depth.
- Temporary storage usage.

Allow users to save reusable processing recipes.

## 36. Performance and memory management

Optimize the application for modern Android devices with limited memory and thermal capacity.

Implement:

- Native multithreading.
- ARM NEON acceleration.
- GPU compute where supported.
- Memory-aware frame decoding.
- Tile-based image processing.
- Streaming frame analysis.
- Bounded frame buffers.
- Incremental stacking.
- Disk-backed temporary storage.
- Efficient native memory management.
- Cancellation of long-running operations.
- Processing progress indicators.
- Thermal monitoring where available.
- Graceful CPU fallback.

Support a one-minute 1080p recording at 60 FPS on compatible devices without requiring all 3,600 frames to reside in RAM.

Treat 4K and high-frame-rate processing as device-dependent capabilities.

Provide processing modes:

- Battery Saver.
- Balanced.
- High Performance.
- Maximum Quality.

Estimate available memory and temporary storage before starting a processing operation.

Prevent out-of-memory crashes.

Allow users to cancel processing safely.

Implement checkpointing or resumable processing where practical.

## 37. Privacy and security

The core application must operate locally.

Implement:

- Minimal Android permissions.
- Secure file import.
- Input validation.
- Protection against malformed video files.
- Protection against malformed FITS and SER files.
- Image dimension limits.
- Decompression limits.
- Safe native memory handling.
- Dependency vulnerability scanning.
- Secure network communication.
- Explicit location permission.
- Optional removal of GPS metadata from exported images.

Do not include unnecessary analytics, advertising SDKs or tracking services.

Do not upload user recordings or processed images to external services without explicit permission.

## 38. Scientific integrity

Scientific integrity is mandatory.

The application must never:

- Generate artificial lunar craters.
- Invent surface structures.
- Replace captured lunar details with reference imagery.
- Use generative AI to hallucinate photographic detail.
- Misrepresent compressed video as sensor RAW.
- Misrepresent interpolation as true drizzle reconstruction.
- Misrepresent enhanced mineral colors as calibrated composition measurements.
- Present simulated lunar imagery as live photography.

Preserve the original captured data.

Clearly distinguish observational imagery from atlas imagery and simulated lunar appearance.

Every processed image must be reproducible from its recorded processing parameters.

## 39. Automated testing

Implement comprehensive testing.

Include:

- Camera capability detection tests.
- Video decoding tests.
- SER format tests.
- FITS format tests.
- Frame quality analysis tests.
- Subpixel alignment tests.
- Multipoint alignment tests.
- Stacking accuracy tests.
- Wavelet reconstruction tests.
- Deconvolution tests.
- Color processing tests.
- Image export tests.
- Lunar ephemeris validation tests.
- Memory stress tests.
- Large video processing tests.
- Native memory safety tests.
- Android lifecycle tests.
- Permission handling tests.
- Accessibility tests.

Create synthetic astronomical test images with known blur, noise and subpixel displacement.

Use these fixtures to quantify registration accuracy and image reconstruction performance.

Synthetic data must be restricted to testing and clearly identified.

Validate scientific algorithms against published references and independent implementations where possible.

## 40. Development roadmap

### Phase 1 — Foundation

Create the Android project, navigation, localization, themes, native C++ integration, project database and camera capability detection.

### Phase 2 — Professional Capture

Implement Camera2 video acquisition, manual camera controls, live histograms, focus assistance, recording presets and video management.

### Phase 3 — Lucky Imaging

Implement video decoding, frame extraction, quality analysis, frame selection and reference frame generation.

### Phase 4 — Stacking Engine

Implement global alignment, subpixel registration, multipoint alignment, high-precision stacking and stacked master export.

### Phase 5 — Wavelet Studio

Implement multiscale wavelet processing, six-layer controls, real-time previews, noise reduction and processing presets.

### Phase 6 — Image Processing

Implement deconvolution, sharpening, color processing, RGB curves, non-destructive processing and image comparisons.

### Phase 7 — Lunar Observatory

Implement lunar ephemerides, current lunar phase visualization, real photographic lunar textures, lunar atlas and terminator planning.

### Phase 8 — Gallery and Sharing

Implement project management, Android album integration, scientific image export, social media sharing and presentation cards.

### Phase 9 — Advanced Features

Implement genuine drizzle reconstruction, optional external camera support, lunar feature identification and batch processing.

### Phase 10 — Production Readiness

Perform scientific validation, security auditing, performance optimization, device compatibility testing and Google Play release preparation.

## 41. Required project deliverables

Generate and maintain:

- Complete Android Studio project.
- AGENTS.md.
- MASTER_PROMPT.md.
- README.md.
- BUILD_PLAN.md.
- ARCHITECTURE.md.
- IMAGE_PROCESSING.md.
- CAMERA_COMPATIBILITY.md.
- SCIENTIFIC_REFERENCES.md.
- DATA_PROVIDERS.md.
- SOURCE_LICENSES.md.
- SECURITY.md.
- THREAT_MODEL.md.
- PRIVACY_POLICY.md.
- TEST_PLAN.md.
- PERFORMANCE_BENCHMARKS.md.
- CHANGELOG.md.
- LICENSE.
- setup.sh for Ubuntu and Debian-based development environments.
- Native C++ processing libraries.
- Automated build scripts.
- Unit tests.
- Integration tests.
- Android instrumented tests.
- Scientific image processing test fixtures.
- GitHub Actions CI workflows.
- Application icon.
- Animated splash screen.
- Google Play feature graphic.
- Google Play descriptions in English, Greek and Spanish.
- Release APK.
- Release Android App Bundle.

Do not commit signing keys, credentials or production secrets.

## 42. Mandatory development instructions

Do not create a prototype, static mockup or demonstration application.

Create a complete, functional, scientifically credible and production-ready application.

Do not implement nonfunctional buttons, simulated camera controls or fake image processing.

Every processing algorithm must perform its actual mathematical operation.

Before implementing a scientific algorithm, identify authoritative technical references and document the implementation approach.

Before integrating external libraries, verify their licenses and Android compatibility.

Maintain BUILD_PLAN.md throughout development.

Build and test the application after every major milestone.

Do not proceed to subsequent development phases while critical build errors remain unresolved.

Benchmark the native processing engine using representative lunar recordings.

Document all hardware-dependent limitations.

Provide graceful fallbacks when a camera, recording format, GPU or advanced processing feature is unsupported.

Prioritize scientific integrity, image quality, performance, security and usability.

LunarCaptures must provide a complete lunar astrophotography laboratory inside an Android device.

**From the first captured photon to the final processed lunar photograph, the entire workflow must be possible without a desktop computer.**