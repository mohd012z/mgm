MGO V192 / V193 standalone offline QA source patch
Scope: synchronized recording clock and committed synthetic roll history; exhaustive synthetic board checks.
Not an APK. No game capture, token recognition on third-party boards, or hidden-roll prediction is implemented. No changes to live bridge or overlay. This patch is not a full Android source tree.
Source files are based on the original V192 RecordingClock and the prior Offline Tracking Patch. Existing public method signatures and sequence-gap policy are preserved. No additional dependencies.
Build: sh build.sh (JDK 17 or newer). Run: java -jar MGO_V193_Offline_QA.jar.
For Android integration, a separate authorized project build with SDK 35, Build Tools 35.0.0 and AGP 8.7.3 is needed. Android integration and device tests not performed.
