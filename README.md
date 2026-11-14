# MGM Diagnostics — Android debug APK

This is a standalone, offline Android diagnostic launcher, not a modified game APK.

## Android project
- Application ID: `com.mgm`
- Launcher: `com.mgm.MgmLauncher`
- Compile SDK: 34
- Minimum SDK: 24
- Android Gradle Plugin: 8.1.4
- Gradle: 8.4 (provisioned by CI)
- JDK: 17

## Build
```sh
gradle --no-daemon --stacktrace :app:assembleDebug
```
Output after successful build: `app/build/outputs/apk/debug/app-debug.apk`.

## CI
The workflow `.github/workflows/build-debug-apk.yml` is manual-only. It compiles, verifies debug signing and manifest details, calculates SHA-256, and uploads a build artifact. No workflow has been dispatched or deployed.

## Documentation provenance
`PROJECT.md`, `OFFSET_PATCHES.md`, and `BUILD_AND_AUDIT.md` contain historical notes from the original source audit. These are **not implemented in this diagnostic launcher**. Refer to the Android source and Gradle configuration for current behavior.

## Limitations
No APK has been compiled or installed yet. GitHub Actions usage may be subject to account limits. Do not treat historical offset-patching notes as verified instructions or functionality.
