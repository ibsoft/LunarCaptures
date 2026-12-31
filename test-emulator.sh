#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME}"
serial=${1:?Pass an emulator serial, for example emulator-5554}
[[ "$serial" == emulator-* ]] || { echo 'This fixture runner is emulator-only.' >&2; exit 2; }
adb_bin="$ANDROID_HOME/platform-tools/adb"
"$adb_bin" -s "$serial" emu avd name
"$adb_bin" -s "$serial" install -r app/build/outputs/apk/debug/app-debug.apk
"$adb_bin" -s "$serial" install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
"$adb_bin" -s "$serial" shell pm revoke io.lunarcaptures android.permission.CAMERA
"$adb_bin" -s "$serial" shell pm clear-permission-flags io.lunarcaptures android.permission.CAMERA user-set user-fixed
mkdir -p docs/test-results
log_file="docs/test-results/emulator-$(date -u +%Y%m%dT%H%M%SZ).txt"
"$adb_bin" -s "$serial" shell am instrument -w -r \
 -e class io.lunarcaptures.StorageMigrationTest,io.lunarcaptures.FoundationTest,io.lunarcaptures.CameraPermissionTest,io.lunarcaptures.DesignLayoutTest,io.lunarcaptures.BrandingTest,io.lunarcaptures.SplashLayoutTest,io.lunarcaptures.SplashLifecycleTest,io.lunarcaptures.RecordingTest,io.lunarcaptures.AnalysisTest,io.lunarcaptures.ImportBoundsTest,io.lunarcaptures.StackingTest,io.lunarcaptures.WaveletTest,io.lunarcaptures.RestorationTest,io.lunarcaptures.PreviewGeometryTest,io.lunarcaptures.DocumentIoTest,io.lunarcaptures.DeletionTest,io.lunarcaptures.ProcessingUiTest \
 io.lunarcaptures.test/androidx.test.runner.AndroidJUnitRunner | tee "$log_file"
# Android instrumentation may return shell status 0 even when assertions fail.
grep -q 'OK (32 tests)' "$log_file"
