# Architecture
MainActivity owns saved navigation state and observes retained AndroidViewModels. Compose renders StateFlow updates; I/O, decoding and native processing run off the UI thread. Hilt and further module decomposition remain open roadmap work.

Room v3 stores sessions and recording metadata. Migrations 1→2→3 preserve existing IDs, Unicode names and timestamps; no destructive fallback is enabled. DataStore migrates display preferences once and bounds values. Media and processing outputs live in app-private storage. SAF/ContentResolver handles explicit imports/exports without broad storage permission.

CameraCapture serializes Camera2/MediaRecorder ownership on an application HandlerThread. Generation tokens reject stale camera/session callbacks; timeouts and lifecycle disposal close resources and finalize recordings. Camera/encoder metadata creates candidates; session creation validates actual combinations. Requested controls are recorded separately from measured file metadata. Pending files are excluded from orphan recovery while actively being written.

FrameDecoder uses synchronous MediaExtractor/MediaCodec dequeue loops with cancellation, bounds and a stalled-decoder timeout. A reusable Y-plane buffer is consumed before codec output release. NativeQuality returns scalar metrics and a histogram. The video is never loaded as an array of frames.

Analysis versions contain source SHA-256, timestamps, metrics, a byte-preserved single-frame Y reference and a display thumbnail. A completed directory is published through an AtomicFile pointer; cancellation removes only that operation's staging directory. Frame-selection overrides have their own atomic file. Original video files are never overwritten by processing.

NativeStack owns double accumulators and sample counts through validated opaque handles. A mutex-protected registry prevents use-after-close, and Kotlin closes handles in finally. Frames are decoded again incrementally, aligned globally and averaged over their common overlap. Each stack saves its source analysis ID, selected indices, shifts/correlations/rejection reasons, crop and algorithm version. Floating FITS is the unsharpened immutable master.

NativeWavelet performs six separable B3-spline smoothing/difference stages with float buffers and double accumulation. A shared AtomicBoolean is checked from native loops for cancellation. Original-resolution application creates a new FITS/recipe/preview version. Preview jobs use a bounded reduced image, cancellation and debounce; previews do not replace scientific master data.

liblunar.so builds for ARM64 and debug x86_64 with C++17, static libc++ and 16 KiB ELF alignment. Native host numerical tests use ASan/UBSan. Android JNI paths have independent emulator tests. Physical-camera throughput, API29, NEON/GPU acceleration and large-data stress remain unverified.

## Rotation and deletion (0.3.0)
MainActivity handles orientation/screen size configuration updates in place. Compose uses the new configuration and view dimensions; the Camera2 SurfaceTexture remains attached and adjusts its display matrix. Orientation metadata is chosen when recording begins. A true stop/background/recreation still safely finalizes recording.

Room v4 adds deleted_clip tombstones through an additive migration. A transaction writes the tombstone and removes clip metadata before file cleanup. Recovery skips tombstoned IDs and retries removal of app-private video, recipe and derived analysis tree. This prevents a crash between database commit and file deletion from resurrecting an item. Session deletion atomically clears clip associations before removing the session. Capture save/recovery revalidates the associated session inside its insertion transaction.

Swipe-right opens a localized confirmation and does not itself destroy data. Cancellation preserves data. Accessibility offers an equivalent custom delete action. Clip deletion is disabled during processing; selection jobs are canceled/joined and their persistence guarded before cleanup.
