# Camera compatibility
The first milestone queries CameraManager.cameraIdList and CameraCharacteristics after explicit permission. Android can hide physical lenses behind logical cameras. A listed MediaRecorder size does not establish support for a particular frame rate, encoder, stabilization setting or simultaneous preview. No capture configuration has been validated on hardware.

Reference https://developer.android.com/reference/android/hardware/camera2/CameraCharacteristics

## Recording continuation
API35 emulator: standard 1280×720 AVC recording, a five-second duration stop and activity-recreation finalization passed. The encoded frame count matched the decoded frame count. These are virtual-camera interoperability checks, not physical sensor/thermal benchmarks.

Camera/encoder capability intersection produces candidate sizes and FPS ranges. Actual simultaneous preview/recorder session creation is authoritative and can still fail. Manual ISO/exposure and lens focus controls are exposed only when reported available. Requested controls are saved as requests, not measured capture results. Standard recording is silent compressed MP4. High-speed sessions, RAW/SER and full live-assistance tools are not yet implemented. Changing orientation or leaving the camera screen ends and saves the active recording; continuous recording across rotation is not claimed.

## Full-screen viewfinder correction
The Xiaomi user confirmed a live preview but reported a small, sideways field. Version 0.3.0 replaces the 240dp card with an immersive viewfinder and 48dp/56dp icon bars. Focus/exposure panels are optional overlays. TextureView already handles sensor orientation; only display rotation and aspect-fit scaling are applied by the app. A display listener handles 180-degree changes. Portrait/landscape changes retain the same activity, camera session and controls; recording orientation metadata stays fixed at its start. Preview remains fit without deliberate cropping. Xiaomi portrait/landscape full-screen bounds and accessible recording controls were verified after correcting its dialog cutout/inset handling. Continuous recording on rotation passed the emulator; physical recording throughput/quality remains unmeasured.
