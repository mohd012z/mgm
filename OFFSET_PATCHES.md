# HOW TO PATCH OFFSETS IN THE SOURCES (stock 1.81.1)

The file to edit is `app/src/main/jni/offset_patch.cpp`.
Everything else in the project already works — this file is a no-op until you
fill in offsets, and it logs every patch it applies to `files/mymenu_boot.txt`.

## Step 1 — Get the game's libil2cpp.so
From a stock 1.81.1 APK:
    unzip MONOPOLY_GO_1.81.1.apks   # (it's an .apks bundle → pick the arm64 split,
                                     # or just unzip base.apk)
    lib/arm64-v8a/libil2cpp.so      # ~137 MB

## Step 2 — Find the method address in Ghidra
1. File → Import → `libil2cpp.so` → AArch64 little-endian, image base `0x0`.
2. Wait for auto-analysis.
3. Window → Search for Strings → type the C# method name, e.g.:
       GetInitialSeed
       get_IsSuspended
       Roll
   The C# names sit in the il2cpp metadata section.
4. Right-click the string → Follow in Code / Cross References → walk the xref
   chain until you reach the **machine code** (starts with `sub sp,sp,#...` /
   `stp x29,x30,[sp...` prologue).
5. That code's **start address = the offset (RVA)**.
   Example: code at `0x000000001A2B340` → offset `0x1A2B340`.

> Tip: for "return a constant" patches you want getters/bool-checks (small
> functions). If the function is big and you only want to flip a branch,
> patch the `cbz/b` instruction instead (1 instruction = safer).

## Step 3 — Fill the table
In `offset_patch.cpp`, the `kPatches[]` array:
    static const HexPatch kPatches[] = {
        // label                      library         offset    bytes                     size
        { "GetInitialSeed -> 999999999", "libil2cpp.so", 0x1A2B340, RET_999999999, sizeof(RET_999999999) },
        { "get_IsSuspended -> false",    "libil2cpp.so", 0x0,           RET_FALSE,     sizeof(RET_FALSE) },
    };
`offset` = the RVA from Ghidra. `0` = skipped (not set yet).

Ready-made byte encodings (ARM64 "return constant"):
    RET_TRUE        return 1             20 00 80 D2 | C0 03 5F D6
    RET_FALSE       return 0             00 00 80 D2 | C0 03 5F D6
    RET_999999999   return 999999999     E0 3F 99 52 | 40 73 A7 72 | C0 03 5F D6
To return your OWN number: encode `MOV W0, #imm` + `RET`.
    imm 0-255   : 52 xx 00 D2  (xx = imm in bits[15:3] of the encoding)
    0-32767    : use MOVZ + MOVK if needed
Quick converter: https://www.armconverter.com (paste `mov w0, 12345` → get hex).

## Step 4 — Rebuild
One command (README.md has the full NDK path):
    aarch64-linux-android24-clang++ -std=c++17 -fPIC -shared -O2 \
        -static-libstdc++ -fvisibility=hidden -z max-page-size=16384 \
        -I$SYSROOT/usr/include \
        -o libmymenu.so mymenu_engine.cpp mymenu_ui.cpp il2cpp_resolver.cpp offset_patch.cpp \
        -llog -landroid -ldl
Drop the new `libmymenu.so` into `jniLibs/arm64-v8a/` and repackage.

## Step 5 — Verify on device
Launch, wait ~20s (patches apply in `nativeShow`, after board-load), then read:
    /sdcard/Android/data/com.scopely.monopolygo/files/mymenu_boot.txt
You'll see, per patch:
    [12:34:56]pid 4321 OFFSET_PATCH: GetInitialSeed +1a2b340 = e0 3f 99 52 (orig 51 f8 40 a9)
- Line present + behavior changed → offset correct.
- Line present + behavior unchanged → wrong offset (or wrong lib).
- `OFFSET_PATCH: lib not found` → the lib name doesn't match the loaded .so.
- No lines → table is empty (all offsets 0).

## Important caveats
- **Offsets are per game version.** 1.81.1 → 1.82 = re-run Step 2. (That's why
  the MYS repack resolves by name — update-proof. The offset table is the
  cheap/fast path for stock builds.)
- **Patch AFTER board-load.** `applyOffsetPatches()` is called in `nativeShow`
  (20s post-launch) on purpose — the v9.x saga showed that writing game code
  during dice/board activity deadlocks.
- **Anti-cheat.** Scopely CRC-checks some .so's (libanogs). Patching
  libil2cpp at RUNTIME in memory is invisible to file-based CRC, but the game
  may still detect behavior changes. Keep patches minimal + use Stealth.
- **mprotect:** the code is in a RX mapping; we flip to RWX for the write,
  back to RX. Standard inline-hook procedure.
