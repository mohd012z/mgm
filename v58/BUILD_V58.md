# V5.8 build entry point

Imported under v58/ to preserve the existing MGM Android app. The APK is an offline replay overlay, not a live-game detector or injector.

Local prerequisites: JDK 17, Gradle 8.4, Android SDK platform 34, Build Tools 34.0.0, Node.js and Python 3. Set ANDROID_HOME and run bash v58/scripts/build-apk.sh from the repository root. Output: v58/verified/MGM_Roll_V60_Debug.apk with signature, manifest, permission, alignment and SHA-256 evidence.

The manual-only workflow at .github/workflows/v58-apk.yml intentionally skips private repositories to avoid unverified billable runner usage. MGM is private; do not change visibility just to build. Workflow dispatch from a feature branch may also require registration on the default branch. No runner was dispatched. A successful build still requires physical device testing.

V6.0 update: see V60.md. The project keeps the v58 directory for workflow compatibility; version code 60. The build script also runs the pure Java dimension policy test.
