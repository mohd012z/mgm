# MGS audit and diagnostic build

Original uploaded ZIP preserved separately. This repaired project is a standalone offline diagnostic launcher, NOT a game mod or injection APK.

## Verified source defects
1. `MyMenu.attach()` called JNI without `System.loadLibrary("mgm")`, producing UnsatisfiedLinkError in standalone use.
2. Native code references game-only classes (`v9/k2/F`, `j7/x/m`) absent from standalone package.
3. Native UI comments and game hooks expect another process's runtime.
4. `nativeShow` calls `applyOffsetPatches()` before showing UI; unsuitable for standalone diagnostics.
5. Original requested INTERNET and SYSTEM_ALERT_WINDOW despite an inert launcher.
6. Original launcher rendered a blank TextView and swallowed failures with printStackTrace.
7. No Gradle wrapper or SDK was bundled; Android SDK/Gradle are not installed in this execution environment.

## Repair scope
This build excludes game-dependent native code and prebuilt libraries, removes unnecessary permissions, provides an informative standalone UI, and modernizes Gradle plugin resolution. The original archive remains untouched.

## Build commands (Android SDK 34 + Gradle 8.4 + JDK 17)
`gradle --no-daemon :app:assembleDebug`
Output: `app/build/outputs/apk/debug/app-debug.apk` (only after successful build).
`apksigner verify --verbose app/build/outputs/apk/debug/app-debug.apk`
`adb install -r app/build/outputs/apk/debug/app-debug.apk`

## Verification limits
Static source checks passed. Compilation, signing and installation cannot be claimed without an Android SDK and Gradle toolchain.
