# Measured processing evidence

Development measurements only. No representative physical lunar recordings have been benchmarked yet. Hardware capability declarations are not measurements.

- Global translation synthetic fixture: worst tested per-axis displacement error 0.039722 pixels.
- Synthetic registered mean: MSE 0.0362581 Y-code-value squared.
- Six-layer wavelet independent 2D reference maximum difference 0.000028177 code units.
- Gaussian restoration known-blur fixture: MSE 3.0991 before, 0.148372 after 12 iterations (sigma 1.2).
- API35 emulator previous 21-test integration suite: 102.121 seconds, including startup/UI/storage; this is not an algorithm throughput benchmark.

Native numerical tests use ASan/UBSan and are not release-performance measurements. ARM64 throughput, thermal throttling, battery usage, large-video stress, sensor exposure timing and dropped-frame rates remain unmeasured.
