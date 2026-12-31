# Implemented processing and limits

The current path sequentially decodes supported SDR 8-bit video to the codec's Y plane. Native C++ calculates full-frame Laplacian population variance, unscaled Sobel energy, mean, standard deviation, a 256-bin histogram and a bright-code-value fraction. Borders are excluded only for derivative metrics. No gamma linearization, sensor calibration or invented detail is applied.

Quality ranking is relative to frames of the same video. Noise, camera edge enhancement and compression artifacts can inflate the score. Scores are not a physical seeing scale. Unknown Y range is labeled; bright fraction uses 235 for reported limited range and 255 otherwise. The best single-frame Y reference is retained byte-for-byte; its PNG thumbnail is an 8-bit display derivative, not a stacked scientific master.

Analysis versions live separately from recordings. Each report records source SHA-256, algorithm version, frame timestamps and metrics, dimensions, rotation, color range and reference index. A completed version is published only after all frames and the reference have been saved. Cancellation leaves previous versions and source files unchanged.

Bounds: 1 GiB input, 3840×2160 maximum coded frame size (also memory-budget dependent), 20,000 decoded frames, 1-hour maximum timestamp, 15-second stalled-decoder timeout. Reported HDR/high-bit-depth formats and non-YUV_420_888 decoder images are rejected in this initial path. Compressed video and decoded Y are never labeled sensor RAW. A frame's dimensions/color range cannot change midstream.

Subpixel/multipoint registration, stacking, drizzle, wavelets, restoration, color processing, ROI quality ranking and calibrated astronomy remain separate pending milestones. See BUILD_PLAN.md and SCIENTIFIC_REFERENCES.md.

## Global registered mean
The current stack path verifies the analysis source hash, chooses the highest-ranked selected reference and streams selected frames again. An original normalized-correlation search uses block-averaged coarse matching, sampled full-resolution refinement and a three-sample quadratic peak estimate. Matches with low correlation, ambiguous coarse peaks or search-boundary maxima are rejected. The effective radius can be smaller than requested for small images and is recorded/displayed.

Accepted samples are bilinearly mapped to the reference grid and accumulated in double precision. Only the common overlap is retained. The immutable master is a 32-bit floating FITS image with source hash and stack count; its sidecar records selection, shifts, correlations, rejection codes, reference, crop and algorithm version. This is global translation and mean averaging, not multipoint registration, rotation/scale correction, sigma clipping or drizzle.

## Six-scale wavelets
Six B3-spline à trous difference planes use dyadic holes and reflect-101 boundaries. Each layer has gain and soft threshold controls; the final coarse residual is retained. An explicit mean-preserving offset is applied, using double accumulation and float image buffers. A unity/zero-threshold recipe reconstructs input within the tested float tolerance. The approximate reduced preview has different pixel scales; applying always uses full-resolution master pixels. Native cancellation is checked within processing loops.

Every saved edit has its own FITS file, preview and recipe; the master is unchanged. The FITS header includes all six gains/thresholds. Preview pixels clip to 0–255, while floating FITS retains values outside that range. Strong settings can amplify noise/halos. No algorithm inserts atlas detail or generative content. Deconvolution, color processing, alternative wavelet families and advanced noise models remain pending.

## Gaussian Richardson–Lucy (development)
Original double-precision CPU implementation, normalized separable Gaussian with sigma 0.4–4 original pixels and 1–30 iterations. Reflect-101 forward operator; exact scatter adjoint; division by A-transpose(1) handles boundary normalization. No blind PSF fitting or hidden regularizer. Native cancellation and finite/nonnegative bounds are enforced. The zero image is unchanged.

Restoration starts from the immutable, unsharpened master, not the wavelet result. Each application creates a new UUID result, JSON recipe and float FITS (PSFSIGMA/RLITER cards); originals and earlier edits remain. The central 256-pixel preview is unscaled, so PSF sigma has the same pixel units; cropped boundaries can differ from full-frame processing. Saved preview clips only for display. Video Y is compressed/nonlinear; this is not calibrated Poisson photometry or evidence of newly resolved lunar features. More iterations may amplify noise and ringing.

Independent host dense-matrix forward/adjoint and RL tests passed, including objective monotonicity on the selected fixture. Known synthetic blur MSE improved from 3.0991 to 0.148372; this is fixture-specific, not a physical lunar performance claim.
