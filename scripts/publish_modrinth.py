#!/usr/bin/env python3
# SPDX-License-Identifier: LGPL-3.0-or-later
# Copyright (C) 2026 creamblyy
# Upload release JARs to Modrinth via v2 API.

import argparse
import json
import os
import sys
import urllib.error
import urllib.request
import uuid
from pathlib import Path

API_BASE = "https://api.modrinth.com/v2"
MODMENU_ID = "mOgUt4GM"


def encode_multipart(data_json: str, file_name: str, file_bytes: bytes) -> tuple[bytes, str]:
    boundary = f"----HitTintBoundary{uuid.uuid4().hex}"
    crlf = b"\r\n"
    parts = [
        f"--{boundary}".encode(),
        b'Content-Disposition: form-data; name="data"',
        b"Content-Type: application/json; charset=utf-8",
        b"",
        data_json.encode("utf-8"),
        f"--{boundary}".encode(),
        f'Content-Disposition: form-data; name="file"; filename="{file_name}"'.encode("utf-8"),
        b"Content-Type: application/java-archive",
        b"",
        file_bytes,
        f"--{boundary}--".encode(),
        b"",
    ]
    return crlf.join(parts), f"multipart/form-data; boundary={boundary}"


def get_existing_versions(project_id: str, user_agent: str, token: str) -> set[str]:
    req = urllib.request.Request(
        f"{API_BASE}/project/{project_id}/version",
        headers={"User-Agent": user_agent, "Authorization": token},
    )
    with urllib.request.urlopen(req, timeout=30) as resp:
        data = json.loads(resp.read().decode("utf-8"))
    return {item["version_number"] for item in data}


def build_metadata(jar_path: Path, mod_version: str, project_id: str, changelog: str) -> dict:
    prefix = f"HitTint-{mod_version}-"
    stem = jar_path.stem
    if not stem.startswith(prefix):
        raise ValueError(f"Unexpected JAR filename (expected prefix '{prefix}'): {jar_path.name}")
    suffix = stem[len(prefix):]

    if suffix.startswith("neoforge-"):
        ver_part = suffix[len("neoforge-"):]
        loaders = ["neoforge"]
        loader_label = "NeoForge"
        deps = []
    else:
        ver_part = suffix
        loaders = ["fabric", "quilt"]
        loader_label = "Fabric/Quilt"
        deps = [{"project_id": MODMENU_ID, "dependency_type": "optional"}]

    return {
        "name": f"HitTint {mod_version} [{loader_label}] ({ver_part})",
        "version_number": f"{mod_version}-{suffix}",
        "changelog": changelog,
        "dependencies": deps,
        "game_versions": [ver_part],
        "version_type": "release",
        "loaders": loaders,
        "featured": ver_part in ("1.21.11", "26.2"),
        "project_id": project_id,
        "file_parts": ["file"],
        "primary_file": "file",
    }


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dir", required=True, help="Directory containing built release JARs")
    parser.add_argument("--version", required=True, help="Mod version (e.g. 1.0.0)")
    parser.add_argument("--project-id", required=True, help="Modrinth project ID")
    parser.add_argument("--changelog", default="", help="Release changelog text")
    args = parser.parse_args()

    token = os.environ.get("MODRINTH_TOKEN", "").strip()
    if not token:
        print("ERROR: MODRINTH_TOKEN environment variable is not set.", file=sys.stderr)
        return 1

    user_agent = f"creamblyy/HitTint/{args.version}"
    existing = get_existing_versions(args.project_id, user_agent, token)

    jars = sorted(
        p for p in Path(args.dir).rglob("*.jar")
        if p.name.startswith(f"HitTint-{args.version}-")
        and not p.name.startswith(".")
        and not p.name.endswith("-sources.jar")
        and not p.name.endswith("-dev.jar")
    )
    if not jars:
        print(f"ERROR: No matching JARs found in {args.dir}", file=sys.stderr)
        return 1

    changelog = args.changelog.strip() or f"initial {args.version} release"
    ok = skip = fail = 0
    for jar in jars:
        meta = build_metadata(jar, args.version, args.project_id, changelog)
        ver_num = meta["version_number"]
        if ver_num in existing:
            print(f"SKIP (already published): {ver_num}")
            skip += 1
            continue

        body, content_type = encode_multipart(json.dumps(meta, ensure_ascii=False), jar.name, jar.read_bytes())
        req = urllib.request.Request(
            f"{API_BASE}/version",
            data=body,
            method="POST",
            headers={
                "User-Agent": user_agent,
                "Authorization": token,
                "Content-Type": content_type,
            },
        )
        try:
            with urllib.request.urlopen(req, timeout=60) as resp:
                created = json.loads(resp.read().decode("utf-8"))
                print(f"OK   {ver_num} -> {created['id']}")
                ok += 1
        except urllib.error.HTTPError as exc:
            err_body = exc.read().decode("utf-8", errors="replace")
            print(f"FAIL {ver_num} [{exc.code}] -> {err_body}", file=sys.stderr)
            fail += 1

    print(f"\nModrinth publish summary: OK={ok} SKIP={skip} FAIL={fail}")
    return 1 if fail > 0 else 0


if __name__ == "__main__":
    raise SystemExit(main())
