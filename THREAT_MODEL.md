# Threat model — working draft
Assets: original observations, session metadata, scientific master precision and reproducible processing history.

Boundaries: user-selected content provider → bounded private copy → Android codec → validated luminance/JNI → versioned result → explicitly selected export provider. Imported metadata is not trusted as a claim about camera quality, seeing, calibration or sensor RAW.

Considered failures: malformed/truncated video, oversized dimensions/frames, invalid plane strides, storage exhaustion, cancellation/process death, stale camera callbacks, duplicate recorder stops, source mutation and native handle misuse. Implemented controls are described in SECURITY.md and exercised only to the extent recorded in TEST_PLAN.md.

Remaining risks: codec/platform defects, OEM camera behavior, extreme native memory pressure/thermal throttling, full document-picker behavior, parser fuzzing, unmeasured true lunar alignment quality and unsigned production governance. Camera data can be lost when power/process termination prevents MediaRecorder finalization; recoverable files are retained, but recovery of every interrupted MP4 is not promised.
