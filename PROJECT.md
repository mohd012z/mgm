// MGS C++ ModMenu — standalone IDE project (Android Studio / AIDE compatible)
//
// This is the SOURCE PROJECT for the C++ floating modmenu that ships inside the
// MYS 1.81.0 Monopoly GO repack (A9.CPP build). It is written like the
// LGLTeam Android-Mod-Menu 2.9 tutorial: Java UI layer + C++ (JNI) engine.
//
// ── WHAT EACH PIECE IS ─────────────────────────────────────────────────────────
// src/main/java/com/mymenu/MyMenu.java
//     Java bootstrap: loadLibrary("mymenu") + attach(Activity) + the two
//     listener interfaces the C++ UI instantiates (Click / Check).
// src/main/jni/mymenu.h
//     Shared header: global state (feature list, engine-ready flag, crash log
//     path) + JNI helper macros.
// src/main/jni/mymenu_engine.cpp
//     The ENGINE primitives: every call into the MYS game engine (v9.k2.F /
//     libl7.so) is here, via JNI — arm/disarm features, set speed, next-roll
//     prediction read, engine-ready poll. Plus the single engine thread that
//     applies pending feature changes safely (never at board-load).
// src/main/jni/mymenu_ui.cpp
//     The UI: JNI_OnLoad + the floating "M" button + the expandable panel
//     (prediction line, feature rows with ban-risk color, SAFE AUTO, AUTO
//     GUARD, Speed +/-). Built entirely with WindowManager.addView —
//     window type/flags copied verbatim from MYS's own menu (j7/x/g.smali):
//     type=17, flags=0x1000308, format=-3 (TRANSLUCENT).
// src/main/jniLibs/arm64-v8a/libmymenu.so
//     Prebuilt binary (already in the shipping APK). Rebuild with the
//     one-liner in README.md if you change the C++.
//
// ── HOW IT GETS INTO THE GAME (no root, no LSPatch) ───────────────────────────
// 1. Decompile the MYS repack (apktool d).
// 2. Copy this project's smali (com/mymenu) → the game's smali_classes5/.
//    (Prebuilt classes5.dex already exists in the shipping APK.)
// 3. Copy libmymenu.so → the game's lib/arm64-v8a/.
// 4. In the game's j7/x/a$a.smali onActivityResumed (first Activity resume,
//    AFTER MYS's own loadLibrary("l7")), the bootstrap is invoked:
//        :try_start_mm
//        const-string v0, "mymenu"
//        invoke-static {v0}, Ljava/lang/System;->loadLibrary(Ljava/lang/String;)V
//        invoke-static {p1}, Lcom/mymenu/MyMenu;->attach(Landroid/app/Activity;)V
//        goto :mm_done
//        :try_end_mm
//        .catchall {:try_start_mm .. :try_end_mm} :catchall_mm
//        :catchall_mm
//        move-exception v0
//        ... (log the exception, never rethrow) ...
//        :mm_done
//    NOTE THE `goto :mm_done` — without it the success path falls through the
//    exception handler and the DEX verifier rejects the method (VerifyError).
//    This is the A9.CPP v4 fix.
//
// ── DESIGN RULES (hard-won) ───────────────────────────────────────────────────
// • Zero engine writes at board-load. All feature application happens on the
//   engine std::thread, gated by an atomic "dirty" flag set from the UI.
// • excClear() after EVERY fallible JNI call (uncaught Java exception during
//   JNI = "JNI DETECTED ERROR IN APPLICATION" = process death = white screen).
// • No FindClass in JNI_OnLoad — app classes are not resolvable at dlopen
//   time; they are resolved lazily in nativeAttach (main thread).
// • 16 KB page alignment for the POCO (Android 16): -z max-page-size=16384.
// • -static-libstdc++ so nothing drags in the app's C++ runtime.
// • The C++ menu drives the PROVEN MYS engine (v9.k2.F → libl7.so) — it does
//   NOT re-resolve il2cpp (stock libil2cpp exports only 2 of ~236 C-API
//   symbols, which is what sank the v1–v14 white-screen saga).
