#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:=${ANDROID_SDK_ROOT:-}}"
if [[ -z "$ANDROID_HOME" ]]; then echo 'ANDROID_HOME or ANDROID_SDK_ROOT required' >&2; exit 1; fi
export ANDROID_HOME
for t in java gradle node python3; do command -v "$t" >/dev/null || { echo "Missing $t" >&2; exit 1; }; done
sdk="$ANDROID_HOME/build-tools/34.0.0"
for t in apksigner aapt zipalign; do test -x "$sdk/$t" || { echo "Missing $sdk/$t" >&2; exit 1; }; done
test -f "$ANDROID_HOME/platforms/android-34/android.jar"
node tests/test_engine.cjs
python3 tests/test_native_source.py
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
javac -d "$classes" app/src/main/java/com/msa/rollobserver/GridPolicy.java tests/GridPolicyTest.java
java -cp "$classes" GridPolicyTest
gradle --no-daemon --stacktrace :app:assembleDebug
apk=app/build/outputs/apk/debug/app-debug.apk
test -s "$apk"
mkdir -p verified
"$sdk/apksigner" verify --verbose --print-certs "$apk" | tee verified/signature.txt
grep -Eq 'Verified using v2 scheme.*: true' verified/signature.txt
"$sdk/aapt" dump badging "$apk" | tee verified/manifest.txt
grep -Fq "package: name='com.msa.rollobserver58'" verified/manifest.txt
grep -Fq "versionName='6.0'" verified/manifest.txt
grep -Fq "launchable-activity: name='com.msa.rollobserver.MainActivity'" verified/manifest.txt
"$sdk/aapt" dump permissions "$apk" | tee verified/permissions.txt
if grep -Fq 'android.permission.INTERNET' verified/permissions.txt; then echo 'Unexpected Internet permission' >&2; exit 1; fi
"$sdk/zipalign" -c -v 4 "$apk" > verified/alignment.txt
python3 - "$apk" <<'PY'
import sys,zipfile,pathlib
with zipfile.ZipFile(sys.argv[1]) as z:
    assert z.testzip() is None
    assert z.read('assets/observer.html')==pathlib.Path('app/src/main/assets/observer.html').read_bytes()
    assert any(n.startswith('classes') and n.endswith('.dex') and b'ObserverService' in z.read(n) for n in z.namelist())
PY
cp "$apk" verified/MGM_Roll_V60_Debug.apk
(cd verified && sha256sum MGM_Roll_V60_Debug.apk > SHA256SUMS.txt)
echo 'Built and verified: verified/MGM_Roll_V60_Debug.apk'
