"""Create the signed Android update.json after the release APK has passed apksigner."""
import argparse
import base64
import hashlib
import json
import os
from pathlib import Path
import re

from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import padding
from cryptography.hazmat.primitives.serialization import pkcs12

p = argparse.ArgumentParser(description=__doc__)
p.add_argument("apk", type=Path)
p.add_argument("output", type=Path)
p.add_argument("--version-code", required=True, type=int)
p.add_argument("--notes", required=True, type=Path)
args = p.parse_args()
match = re.fullmatch(r"KCL-Android-(\d{1,5}\.\d{1,5}\.\d{1,5})-arm64\.apk", args.apk.name)
if not match or args.version_code < 1 or not 0 < args.apk.stat().st_size <= 768 * 1024 * 1024:
    p.error("Expected a valid ARM64 release APK and positive Android versionCode")
key, cert, _ = pkcs12.load_key_and_certificates(
    Path(os.environ["KCL_SIGNING_FILE"]).read_bytes(),
    os.environ["KCL_SIGNING_PASSWORD"].encode(),
)
if key is None or cert is None:
    p.error("Expected a signing key and certificate")
pin = re.search(r'private const val KEY = "([^"]+)"', (Path(__file__).resolve().parents[1] /
    "FCL/src/main/java/com/tungsten/fcl/kcl/KclUpdates.kt").read_text(encoding="utf-8")).group(1)
public = cert.public_key().public_bytes(serialization.Encoding.DER, serialization.PublicFormat.SubjectPublicKeyInfo)
if base64.b64encode(public).decode() != pin:
    p.error("The signing key does not match the public key pinned by KCL")
with args.apk.open("rb") as f:
    digest = hashlib.file_digest(f, "sha256").hexdigest()
notes = args.notes.read_text(encoding="utf-8").strip()
if len(notes) > 4000:
    p.error("Please limit release notes to 4000 characters")
payload = json.dumps({
    "schema": 1, "platform": "android-arm64", "version": match.group(1), "versionCode": args.version_code,
    "apk": args.apk.name, "size": args.apk.stat().st_size, "sha256": digest, "notes": notes,
}, ensure_ascii=False, separators=(",", ":")).encode()
sig = key.sign(payload, padding.PKCS1v15(), hashes.SHA256())
cert.public_key().verify(sig, payload, padding.PKCS1v15(), hashes.SHA256())
document = {"payload": base64.b64encode(payload).decode(), "signature": base64.b64encode(sig).decode()}
args.output.write_text(json.dumps(document, separators=(",", ":")) + "\n", encoding="utf-8", newline="\n")
