# Copyright (c) 2026 Dr.-Ing. Andreas Keibel
# SPDX-License-Identifier: Apache-2.0

"""Independent DP1/DPINV1 checks. No Core source, network, real credentials or printer needed."""
import base64
import json
from pathlib import Path
import zlib

from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from cryptography.hazmat.primitives.kdf.scrypt import Scrypt

root = Path(__file__).resolve().parents[1]
resources = root / "transport-kotlin/src/test/resources"
un64 = lambda value: base64.b64decode(value).decode("utf-8")
count = 0
for line in (resources / "dp1-vectors.tsv").read_text(encoding="utf-8").splitlines():
    if not line or line.startswith("#"):
        continue
    name, password, channel, text, nonce, blob = line.split("\t")
    channel = un64(channel).lower().encode("utf-8")
    key = Scrypt(salt=b"DotPresso-Online|" + channel, length=32, n=16384, r=8, p=1).derive(un64(password).encode())
    packet = bytes.fromhex(blob)
    assert packet[0] == 0x10 and packet[1:13] == bytes.fromhex(nonce), name
    result = AESGCM(key).decrypt(packet[1:13], packet[13:], packet[:1] + channel)
    assert result.decode("utf-8") == un64(text), name
    count += 1

code, pin, expected = (resources / "invite-vector.tsv").read_text(encoding="utf-8").strip().split("\t")
encoded = code.removeprefix("DPINV1:")
packet = base64.urlsafe_b64decode(encoded + "=" * (-len(encoded) % 4))
normalized = "".join(c for c in pin.upper() if c.isalnum()).encode()
key = Scrypt(salt=packet[:16], length=32, n=32768, r=8, p=1).derive(normalized)
plain = zlib.decompress(AESGCM(key).decrypt(packet[16:28], packet[28:], b"DPINV1:"))
assert json.loads(plain) == json.loads(base64.b64decode(expected))
print(f"OK: {count} independent DP1 vectors and one DPINV1 vector; Core source not required.")
