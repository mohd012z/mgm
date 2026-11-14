# MGM Diagnostics — research-only build instructions

## Preconditions
- Branch: `research/mgm-android-build`; `main` must remain unchanged.
- The workflow uses `workflow_dispatch` only and has a branch guard.
- GitHub normally requires a manually dispatched workflow file to exist on the repository's default branch for UI/API discoverability. Since the workflow exists only on the research branch, the Run workflow button may not appear. Do **not** move the workflow to `main` without separate approval.
- No CI build has been run. Compilation, signature validity and installation are unverified.

## Toolchain
JDK 17; Android Gradle Plugin 8.1.4; Gradle 8.4; compile SDK 34; build-tools 34.0.0.

## Offline / alternate build
In a machine with the Android SDK and Gradle 8.4 installed:
```sh
gradle --no-daemon :app:assembleDebug
```
The expected output after a successful build is `app/build/outputs/apk/debug/app-debug.apk`.

## CI controls and cost
- Explicit read-only repository permissions; checkout credentials are not persisted.
- No deployment, no release signing key, no secrets, no automatic schedule, no external notifications.
- Runner timeout: 20 minutes; artifact retention: 1 day; Gradle action caching disabled.
- GitHub billing, usage limits and free-minute availability depend on the repository/account and can change. This configuration does **not** guarantee zero cost. Check account billing/usage limits before authorizing execution.
- Debug signing is for testing only. Rebuilding with a different debug certificate may prevent updating an installed APK.
- Signature and manifest checks do not substitute for Android device install and launch tests.

## Build verification
If a future authorized run succeeds, download the `MGM-Diagnostics-debug-apk` artifact, check SHA-256, inspect `apk-signature-report.txt`, and test install/launch on an Android device.
