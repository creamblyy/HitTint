#!/usr/bin/env python3
# SPDX-License-Identifier: LGPL-3.0-or-later
# Copyright (C) 2026 creamblyy
"""Verify HitTint JARs: metadata, icon, translations, and strict zero-dependency bytecode."""

import json
import os
import re
import struct
import subprocess
import sys
import zipfile
from pathlib import Path

REQUIRED_LANGS = {"en_us.json", "ru_ru.json", "uk_ua.json", "de_de.json", "es_es.json", "zh_cn.json"}
FORBIDDEN_CLASS_PREFIXES = ("me/shedaniel/", "com/terraformersmc/")
ALLOWED_OPTIONAL_CLASSES = {
    "creamblyy/hittint/fabric/integration/ModMenuIntegration.class",
}


def find_javap() -> str:
    java_home = os.environ.get("JAVA_HOME")
    if java_home:
        candidate = Path(java_home) / "bin" / ("javap.exe" if os.name == "nt" else "javap")
        if candidate.exists():
            return str(candidate)
    return "javap"


def check_fabric_metadata(zf: zipfile.ZipFile, jar_name: str, errors: list[str]) -> None:
    try:
        data = json.loads(zf.read("fabric.mod.json").decode("utf-8"))
    except Exception as exc:
        errors.append(f"{jar_name}: invalid fabric.mod.json ({exc})")
        return

    depends = data.get("depends") or {}
    for dep_id in depends:
        if "cloth-config" in dep_id or "cloth_config" in dep_id or "fabric-api" in dep_id or dep_id == "fabric":
            errors.append(f"{jar_name}: forbidden required dependency '{dep_id}' in fabric.mod.json")

    if data.get("icon") != "assets/hittint/icon.png":
        errors.append(f"{jar_name}: missing or mismatched 'icon' in fabric.mod.json")


def check_toml_metadata(zf: zipfile.ZipFile, entry: str, jar_name: str, errors: list[str]) -> None:
    text = zf.read(entry).decode("utf-8", errors="replace")
    if not re.search(r'logoFile\s*=\s*"assets/hittint/icon\.png"', text):
        errors.append(f"{jar_name}: missing or mismatched 'logoFile' in {entry}")
    is_neoforge = "neoforge-" in jar_name
    blocks = text.split("[[dependencies.")
    for block in blocks[1:]:
        if is_neoforge and re.search(r"\bmandatory\s*=", block):
            errors.append(f"{jar_name}: NeoForge rejects deprecated 'mandatory' in {entry}")
        if re.search(r'modId\s*=\s*"cloth[-_]config2?"', block):
            if re.search(r"mandatory\s*=\s*true", block) or re.search(r'type\s*=\s*"required"', block):
                errors.append(f"{jar_name}: cloth_config is still marked required in {entry}")


def check_bytecode_zero_dep(jar_path: Path, zf: zipfile.ZipFile, javap: str, errors: list[str]) -> None:
    class_entries = [
        name for name in zf.namelist()
        if name.endswith(".class") and name not in ALLOWED_OPTIONAL_CLASSES
    ]
    if not class_entries:
        errors.append(f"{jar_path.name}: no .class files found")
        return

    class_names = [c[:-6].replace("/", ".") for c in class_entries]
    proc = subprocess.run(
        [javap, "-p", "-v", "-cp", str(jar_path), *class_names],
        capture_output=True,
        text=True,
        encoding="utf-8",
        errors="replace",
    )
    if proc.returncode != 0:
        errors.append(f"{jar_path.name}: javap failed: {proc.stderr.strip()}")
        return

    current_class = "<unknown>"
    for line in proc.stdout.splitlines():
        if line.startswith("Classfile "):
            current_class = line.split("!/")[-1]
            continue
        for prefix in FORBIDDEN_CLASS_PREFIXES:
            if prefix in line:
                errors.append(
                    f"{jar_path.name}: {current_class} directly references optional API '{prefix}' ({line.strip()})"
                )
                break


def verify_jar(jar_path: Path, javap: str) -> list[str]:
    errors: list[str] = []
    with zipfile.ZipFile(jar_path, "r") as zf:
        names = set(zf.namelist())

        if not any(n.startswith("LICENSE") for n in names):
            errors.append(f"{jar_path.name}: missing LICENSE file")

        present_langs = {
            n.split("/")[-1]
            for n in names
            if n.startswith("assets/hittint/lang/") and n.endswith(".json")
        }
        missing_langs = REQUIRED_LANGS - present_langs
        if missing_langs:
            errors.append(f"{jar_path.name}: missing lang files {sorted(missing_langs)}")
        for lang in present_langs:
            try:
                json.loads(zf.read(f"assets/hittint/lang/{lang}").decode("utf-8"))
            except Exception as exc:
                errors.append(f"{jar_path.name}: invalid JSON in {lang} ({exc})")

        icon_entry = "assets/hittint/icon.png"
        if icon_entry not in names:
            errors.append(f"{jar_path.name}: missing {icon_entry}")
        else:
            icon_bytes = zf.read(icon_entry)
            if len(icon_bytes) < 24 or icon_bytes[:8] != b"\x89PNG\r\n\x1a\n" or icon_bytes[12:16] != b"IHDR":
                errors.append(f"{jar_path.name}: invalid PNG in {icon_entry}")
            else:
                w, h = struct.unpack(">II", icon_bytes[16:24])
                if w == 0 or w != h:
                    errors.append(f"{jar_path.name}: icon must be square PNG, got {w}x{h}")

        audit_leaks = [n for n in names if "hittint/audit/" in n]
        if audit_leaks:
            errors.append(f"{jar_path.name}: audit classes leaked into JAR: {audit_leaks}")

        if "fabric.mod.json" in names:
            check_fabric_metadata(zf, jar_path.name, errors)
        if "META-INF/neoforge.mods.toml" in names:
            check_toml_metadata(zf, "META-INF/neoforge.mods.toml", jar_path.name, errors)
        if "META-INF/mods.toml" in names:
            check_toml_metadata(zf, "META-INF/mods.toml", jar_path.name, errors)

        check_bytecode_zero_dep(jar_path, zf, javap, errors)

    return errors


def main() -> int:
    if len(sys.argv) < 2:
        print("Usage: verify_jars.py <dir-or-jar> [more...]", file=sys.stderr)
        return 2

    jars: list[Path] = []
    for arg in sys.argv[1:]:
        p = Path(arg)
        if p.is_dir():
            jars.extend(sorted(p.rglob("*.jar")))
        elif p.is_file() and p.suffix == ".jar":
            jars.append(p)

    jars = [j for j in jars if not j.name.endswith("-sources.jar") and not j.name.endswith("-dev.jar")]
    if not jars:
        print("No JAR files found to verify.", file=sys.stderr)
        return 1

    javap = find_javap()
    all_errors: list[str] = []
    for jar in jars:
        errs = verify_jar(jar, javap)
        if errs:
            all_errors.extend(errs)
            print(f"FAIL: {jar.name}")
            for e in errs:
                print(f"  - {e}")
        else:
            print(f"OK:   {jar.name}")

    print(f"\nVerified {len(jars)} JAR(s): {len(jars) - len({e.split(':')[0] for e in all_errors})} passed, {len(all_errors)} error(s).")
    return 1 if all_errors else 0


if __name__ == "__main__":
    sys.exit(main())
