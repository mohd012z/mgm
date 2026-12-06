# Observer integration contract
Source: MGO Roll 6.1.8 APK, assets/observer.html
APK SHA256: bd39569270b7a1b8372c103ef57f71b8b99561bf817cf182b57c3acc6ef70692

Observed functions: addRoll, loadSession, tick, nativeStart, liveTick, hookRoll, hookNext, hookVerify.
The source uses a 39-position board and time-based debounce. Neither is independently validated against MGO.
Reuse completed-session replay and explicit user-entered observations only. Do not treat hookNext as an independently verified prediction: it displays supplied values.
Native library ABI and JNI compatibility remain unverified.
