# Technical and scientific references

## Acquisition (Phase 2)
- Android CameraDevice/CameraCaptureSession: https://developer.android.com/reference/android/hardware/camera2/CameraDevice . Camera-reported output sizes alone do not prove a simultaneous preview/recorder combination. The app must create the actual session and handle rejection.
- MediaRecorder: https://developer.android.com/reference/android/media/MediaRecorder . Configure, prepare, start and stop on one background handler; a failed/too-early stop can leave an invalid file. Validate the resulting video track before listing a recording.
- Stream geometry: https://developer.android.com/media/camera/camera2/camera-preview . Preserve sensor orientation in MP4 metadata; fit the preview without stretching it.
- MediaExtractor/MediaCodec: https://developer.android.com/reference/android/media/MediaExtractor and https://developer.android.com/reference/android/media/MediaCodec . Decoding is sequential and bounded. Compressed video and decoded YUV are not sensor RAW.

## Frame quality (Phase 3, implementation planned)
- OpenCV Laplacian technical reference: https://docs.opencv.org/4.x/d5/db5/tutorial_laplace_operator.html . Initial native metric: variance of a four-neighbour discrete Laplacian on interior luminance pixels, using double accumulation. A relative focus/detail metric, not a seeing measurement or calibrated image-quality probability. Noise can increase it.
- Sobel derivatives: https://docs.opencv.org/4.x/d2/d2c/tutorial_sobel_derivatives.html . Initial Tenengrad metric: mean squared 3×3 Sobel gradient magnitude on interior pixels; kernel normalization must be recorded.

All processing references and numerical acceptance criteria must be recorded before implementing later alignment, stacking, wavelets or restoration. No generative detail synthesis is permitted.

### Phase 3 numerical contract (before implementation)
8-bit decoded Y samples are used without gamma linearization or a fabricated sensor calibration. Laplacian kernel [0,1,0;1,-4,1;0,1,0], population variance, interior pixels only. Tenengrad is the mean of Gx²+Gy² with the unscaled 3×3 Sobel kernels; no threshold. Double-precision sums/Welford variance. Bright-pixel fraction uses >=235 when the decoder reports limited-range Y, >=255 otherwise (unknown range is explicitly recorded). Neither statistic is comparable across different crops, scales, exposure/codec settings or scenes. Noise and compression artifacts can inflate sharpness.

Decoder ownership: Android MediaCodec output Images, Image.Plane rowStride/pixelStride and cropRect are validated; only YUV_420_888 is accepted. P010 and reported HDR/high-bit-depth input are rejected in this initial 8-bit path. Per-frame data is consumed before releasing the codec buffer. No whole-video pixel array. Maximum 4K UHD, 20,000 decoded frames and one hour; cancellation between frames, codec timeout and incremental progress. Output timestamps are retained.

Validation: exact constant/ramp/impulse results, independently calculated scalar reference on deterministic random pixels, sharp/blurred synthetic fixture ranking and a small H.264 decode fixture on API35. Compare floating results at relative 1e-10 tolerance; Android codec output is tested against its actual decoded pixels rather than equating lossy H.264 with original source values.

## Planned Phase 4 initial registration/stacking contract
Normalized cross-correlation with mean subtraction follows the TM_CCOEFF_NORMED formula in OpenCV's technical documentation: https://docs.opencv.org/4.x/de/da9/tutorial_template_matching.html . An original CPU implementation will use a block-averaged coarse search and full-resolution sampled refinement, with a quadratic three-sample peak estimate for fractional translation. This is global translation registration, not optical flow or multipoint atmospheric correction. Flat, boundary and ambiguous peaks must be rejected; report measured correlation and applied shift separately from quality rank. Synthetic smooth-field shifts must be recovered within 0.2 pixel in the tested range before enabling the UI.

Registered samples will use bilinear interpolation and double-precision mean accumulation, with common-overlap cropping. This is ordinary registered averaging, not drizzle. The unsharpened master must retain floating precision and its full per-frame selection/shift provenance. It remains derived from decoded, non-linear video Y values; it is not calibrated sensor photometry.

FITS output reference: IAU FITS Standard 4.0, NASA HEASARC https://fits.gsfc.nasa.gov/fits_standard.html . Primary image BITPIX=-32, big-endian IEEE float samples, 80-character header cards, 2880-byte header/data padding, explicit derived-image origin and no invented WCS/calibration. Verify files with an independent reader before claiming interoperability.

## Phase 5 numerical contract (before implementation)
Starck et al., The Starlet Transform in Astronomical Data Processing: Application to Source Detection and Image Deconvolution, author-hosted chapter: https://person.dibris.unige.it/bertero-mario/papers-PDF/Handbook.pdf . Original implementation of separable B3-spline h=[1,4,6,4,1]/16, dyadic holes 1,2,4,8,16,32, six undecimated difference planes w_j=c_(j-1)-c_j. Reconstruction c_6 + sum(g_j * soft_threshold(w_j,t_j)); reflect-101 boundaries. Gains 0..3, thresholds 0..12 in decoded Y-code units, double accumulation and float buffers. Preserve global mean by an explicit recorded final offset. No new lunar structures or inferred details are inserted.

Unity gains/zero thresholds must reproduce input within 1e-5; constants must remain constant; independently convolved test fixtures must agree within float tolerance. Soft thresholding is user-controlled coefficient shrinkage, not a calibrated noise estimator. Reduced previews are approximate because wavelet pixel scales differ from the full-size image; full apply always processes original-resolution master pixels. Original master is immutable; every edit records its six gains/thresholds and algorithm version.

## Phase 6 first restoration contract (before implementation)
Lucy, L. B. (1974), An iterative technique for the rectification of observed distributions, Astronomical Journal 79, 745–754: primary paper https://courses.cs.duke.edu/fall06/cps258/references/Nonnegative-iteration/Lucy-alg.pdf . ImageJ's implementation documentation emphasizes non-circulant boundary handling and regularization: https://imagej.net/libs/imagej-ops/deconvolution . No source code is copied.

Initial method: positive Richardson–Lucy with a normalized separable Gaussian PSF (sigma 0.4..4 full-resolution pixels, support ceil(3 sigma)), 1..30 iterations. A uses reflect-101 boundary indexing; A-transpose is implemented by scatter accumulation, not assumed equal to A. Update x <- x * A^T[y/max(Ax,epsilon)] / A^T[1]. Double arithmetic, finite/nonnegative bounds, native cancellation, no hidden regularization or fabricated high-frequency detail. Zero input remains zero. Video luminance is nonlinear/compressed, so the Poisson/known-PSF model is an approximation; output must be presented as an enhancement experiment, not calibrated restoration or verified newly resolved features.

Acceptance: forward/adjoint dot-product identity, agreement with an independently assembled dense operator on a small fixture, non-increasing Poisson objective for that fixture, positive finite results, constants/zeros preserved, known-blur MSE improvement, and cancellation before enabling the UI. Save new float results and recipe while retaining the master.

## Preview geometry correction (2026-12-31)
Android Camera2 preview documentation, TextureView section: https://developer.android.com/media/camera/camera2/camera-preview . TextureView already applies sensor orientation. Undo view stretching into the sensor-oriented natural buffer dimensions, apply only negative display rotation, then fit without cropping. A DisplayListener handles 180-degree changes. This display transformation does not resample recorded video.

Window geometry: Android WindowManager.LayoutParams API reference, https://developer.android.com/reference/android/view/WindowManager.LayoutParams . Full-screen dialogs explicitly clear fit-inset types on API30+, allow display cutout layout with safe content padding, and hold the screen awake only while visible. This fixes a Xiaomi window frame beginning at y=130 while content retained full screen height.
