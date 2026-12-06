"""Inspect MGM's own built APK without executing its contents."""
import hashlib, json, struct, sys, zipfile
from pathlib import Path
p = Path(sys.argv[1])
with zipfile.ZipFile(p) as z:
    names = z.namelist()
    if len(names) != len(set(names)):
        raise ValueError("Duplicate archive entries")
    if z.testzip() is not None:
        raise ValueError("CRC failure")
    name = "lib/arm64-v8a/libmgm_native.so"
    data = z.read(name)
    if len(data) < 64 or data[:6] != b"\x7fELF\x02\x01":
        raise ValueError("Expected little-endian ELF64")
    machine = struct.unpack_from("<H", data, 18)[0]
    if machine != 183:
        raise ValueError("Expected AArch64")
    print(json.dumps({"apk_sha256": hashlib.sha256(p.read_bytes()).hexdigest(),
        "native_sha256": hashlib.sha256(data).hexdigest(),
        "native_bytes": len(data), "machine": machine,
        "dex_entries": [n for n in names if n.startswith("classes") and n.endswith(".dex")],
        "archive_entries": len(names)}, indent=2))
