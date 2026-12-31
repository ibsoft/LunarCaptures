# Test data
All synthetic spatial patterns, translated fields, blurred frames and noise inputs are test fixtures only. They are never substituted for camera data or included in the main APK. `generate_quality_fixture.py` uses Python and FFmpeg/libx264 to create a 12-frame, 64×64 H.264 video: six sharp frames followed by six blurred frames. Lossy codec metrics are measured on decoded pixels, not asserted equal to pre-encoding values.

Native references are independently structured direct convolutions and analytic intensity fields. FITS verification uses installed host Astropy, not the app's reader. These fixtures establish functional/numerical checks, not real lunar resolution, atmospheric correction or phone-camera throughput.
