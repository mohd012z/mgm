> Current revision: V6.0 adaptive grid. See [V60.md](V60.md). The following describes the V5.8 baseline, with Android runtime testing still pending.

# MGM Replay 5.8 — collapsible overlay
Independent completed-session replay only; no game process injection, memory access, live capture, game automation or future-roll prediction. This is source, not a compiled APK.

## Changes
- Starts in a dedicated 44 × 44 dp circular dice icon on first launch; tap to open the panel, tap minus to hide. The icon is a local vector drawable, not an extracted mod asset.
- Drag either the icon or title bar. Android touch slop separates taps from drags. Window bounds are clamped to reported display metrics. Collapsed state, location, panel size and resize mode are saved in preferences.
- Collapsing hides the entire panel, including the WebView and resize handle. The native window becomes 44 × 44 dp with a transparent background. Replay is not deliberately stopped when hidden, although WebView scheduling while hidden is unverified.
- Expanded window retains automatic content wrapping and manual resize controls from V5.7. Mode is read from imported completed-session records; the 8/11 multiplier layout is a research configuration, not a verified game rule.
- No manual dice input, no Internet permission, no JS bridge. Application ID com.msa.rollobserver58; no migration of old app data.

## Build
Use JDK 17, Android SDK 34 and Gradle compatible with AGP 8.2.2. From this folder: `gradle --no-daemon :app:assembleDebug`. The expected output is app/build/outputs/apk/debug/app-debug.apk. Verify with the SDK apksigner before installation. In the current container gradle, Android SDK, D8 and apksigner are absent; dl.google.com fails DNS resolution. No compiled V5.8 APK was produced. No fixed-host APK substitute is included. No GitHub Actions run or production deployment was performed.

## Tests
See tests/results_v58.txt. Browser tests use mocked localStorage; source contract checks do not compile or execute Android. Physical bubble tap, dragging, wrap, permission lifecycle and storage persistence remain pending. The dice-image prototype only tests cropped synthetic images offline; it is not integrated into the Android app.
