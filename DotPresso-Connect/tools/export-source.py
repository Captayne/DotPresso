# Copyright (c) 2026 Dr.-Ing. Andreas Keibel
# SPDX-License-Identifier: Apache-2.0

"""Prepare a reviewed Connect source snapshot. Never exports the development Git history."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--output", type=Path, required=True)
parser.add_argument("--draft", action="store_true", help="Allow a local draft before a publication license is selected.")
args = parser.parse_args()
root = Path(__file__).resolve().parents[1]
if not args.draft and not (root / "LICENSE").is_file():
    parser.error("The owner has not selected a publication license. Only --draft export is allowed.")
destination = args.output.resolve()
if destination.exists() and any(destination.iterdir()):
    parser.error("Output must be new or empty; existing files are never deleted or merged.")

allowed_roots = {"connectors", "transport-kotlin", "examples", "docs", "tools"}
allowed_files = {"README.md", "README.de.md", "LICENSE", "NOTICE", "THIRD-PARTY-NOTICES.md",
                 "CHANGELOG.md", "CONTRIBUTING.md", "SECURITY.md", ".gitignore", ".gitattributes"}
excluded = {"connectors/android/tools/check-python-compat.py", "transport-kotlin/tools/generate-invite-vector.py"}
blocked_names = {"dotpresso.py", "dp_online.py", "agents.md", "local.properties", "secrets.properties", ".env"}
blocked_parts = {".git", ".gradle", ".kotlin", "build", "testordner", "tokens", ".publication", "__pycache__"}
blocked_suffixes = {".apk", ".exe", ".dll", ".class", ".pyc", ".jks", ".keystore", ".p12", ".pem", ".zip", ".db", ".sqlite"}
wrapper_jars = {"connectors/android/gradle/wrapper/gradle-wrapper.jar", "transport-kotlin/gradle/wrapper/gradle-wrapper.jar"}
secret = re.compile(rb"(?:github_pat_[A-Za-z0-9_]{20,}|gh[pousr]_[A-Za-z0-9]{30,}|-----BEGIN (?:RSA |EC |OPENSSH )?PRIVATE KEY-----)")
tracked = subprocess.run(["git", "-C", str(root), "ls-files", "--cached", "-z", "--", "."],
                         check=True, stdout=subprocess.PIPE).stdout.decode("utf-8").split("\0")
selected = []
for name in sorted(filter(None, tracked)):
    relative = Path(name)
    if name in excluded or relative.parts[0] not in allowed_roots and name not in allowed_files:
        continue
    if (any(p.lower() in blocked_parts for p in relative.parts) or relative.name.lower() in blocked_names
            or relative.name.lower().startswith(".env") and not relative.name.endswith(".example")
            or relative.suffix.lower() in blocked_suffixes or relative.suffix.lower() == ".jar" and name not in wrapper_jars):
        raise SystemExit("Forbidden publication path: " + name)
    path = root / relative
    if path.is_symlink() or root not in path.resolve().parents:
        raise SystemExit("Source must be a regular file inside Connect: " + name)
    data = path.read_bytes()
    if secret.search(data):
        raise SystemExit("Credential/private-key pattern detected; export stopped: " + name)
    selected.append((name, data))
if not selected:
    raise SystemExit("No staged/tracked publication files found.")
destination.mkdir(parents=True, exist_ok=True)
manifest = []
for name, data in selected:
    target = destination / name
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(data)
    manifest.append({"path": name, "bytes": len(data), "sha256": hashlib.sha256(data).hexdigest(),
                     "git_mode": "100755" if target.name == "gradlew" else "100644"})
(destination / "publication-manifest.json").write_text(json.dumps({"draft": args.draft,
    "license_selected": (root / "LICENSE").is_file(), "files": manifest}, indent=2) + "\n", encoding="utf-8")
print(f"Exported {len(manifest)} selected Connect files and SHA-256 manifest to {destination}")
print("No Git history, Core files, local configuration or test photos were exported.")
