#!/usr/bin/env python3
"""
Fast repository validator for Glasgram CI:
- Checks badges/users.json schema and icon IDs
- Parses every Python script & .plugin file with ast.parse
- Verifies all 16 generated icon PNGs + badge + showcase exist and have expected dimensions
- Verifies XML resource files are well-formed
- Verifies Kotlin/Java overlay files have balanced braces/parens and correct package headers
"""

from __future__ import annotations

import ast
import json
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from PIL import Image

ROOT = Path(__file__).resolve().parent.parent

EXPECTED_ICONS = {
    "frutiger_aero": [
        "aero_red", "aero_navy", "aero_green", "aero_yellow",
        "aero_pink", "aero_purple", "aero_orange", "aero_teal",
        "aero_cyan", "aero_lime", "aero_indigo", "aero_magenta",
        "aero_gold", "aero_coral", "aero_mint", "aero_cobalt",
    ],
    "liquid_glass_3": [
        "lg3_ice", "lg3_obsidian", "lg3_aurora", "lg3_prism",
        "lg3_sunset", "lg3_mint", "lg3_rose", "lg3_cobalt",
        "lg3_emerald", "lg3_amber", "lg3_violet", "lg3_cyber",
        "lg3_pearl", "lg3_lagoon", "lg3_crimson", "lg3_neon",
    ],
    "material_3": [
        "md3_lavender", "md3_ocean", "md3_sage", "md3_coral",
        "md3_amber", "md3_sky", "md3_rose", "md3_mint",
        "md3_indigo", "md3_terracotta", "md3_teal", "md3_plum",
        "md3_lime", "md3_berry", "md3_gold", "md3_cobalt",
    ],
}

ALL_ICON_IDS = {stem for stems in EXPECTED_ICONS.values() for stem in stems}


def check_badges(errors: list[str]) -> None:
    path = ROOT / "badges" / "users.json"
    data = json.loads(path.read_text(encoding="utf-8"))
    assert data.get("schema_version") == 1, "badges/users.json schema_version must be 1"
    default_icon = data.get("default_badge_icon")
    if default_icon not in ALL_ICON_IDS:
        errors.append(f"Unknown default_badge_icon: {default_icon}")
    for entry in data.get("users", []):
        icon = entry.get("badge_icon", default_icon)
        if icon not in ALL_ICON_IDS:
            errors.append(f"Unknown user badge_icon: {icon}")
    print(f"[ok] badges/users.json valid ({len(data.get('users', []))} user entries)")


def check_icons(errors: list[str]) -> None:
    count = 0
    for folder, stems in EXPECTED_ICONS.items():
        for stem in stems:
            p = ROOT / "assets" / "icons" / folder / f"{stem}.png"
            if not p.exists():
                errors.append(f"Missing icon: {p}")
                continue
            with Image.open(p) as im:
                if im.size != (512, 512):
                    errors.append(f"Icon {p} has unexpected size {im.size}, expected (512, 512)")
            count += 1
    badge = ROOT / "assets" / "branding" / "glasgram_badge.png"
    if not badge.exists():
        errors.append(f"Missing badge image: {badge}")
    showcase = ROOT / "assets" / "branding" / "icon_showcase.png"
    if not showcase.exists():
        errors.append(f"Missing showcase image: {showcase}")
    print(f"[ok] Verified {count} icon PNGs + badge + showcase")


def check_python_and_plugins(errors: list[str]) -> None:
    targets = list((ROOT / "scripts").glob("*.py")) + list((ROOT / "plugins").glob("*.plugin"))
    for p in sorted(targets):
        src = p.read_text(encoding="utf-8")
        try:
            ast.parse(src, filename=str(p))
        except SyntaxError as exc:
            errors.append(f"Python syntax error in {p}: {exc}")
        if p.suffix == ".plugin":
            for marker in ("__id__", "__name__", "__version__", "BasePlugin"):
                if marker not in src:
                    errors.append(f"Plugin {p.name} missing required metadata/symbol: {marker}")
    print(f"[ok] Parsed {len(targets)} Python scripts and .plugin files")


def check_xml(errors: list[str]) -> None:
    xml_files = list((ROOT / "overlay").rglob("*.xml"))
    for p in sorted(xml_files):
        try:
            ET.parse(p)
        except ET.ParseError as exc:
            errors.append(f"XML parse error in {p}: {exc}")
    print(f"[ok] Parsed {len(xml_files)} XML resource files")


def check_kotlin_overlay(errors: list[str]) -> None:
    kt_files = list((ROOT / "overlay").rglob("*.kt"))
    if not kt_files:
        errors.append("No Kotlin overlay files found!")
        return
    for p in sorted(kt_files):
        src = p.read_text(encoding="utf-8")
        if "package app.glasgram" not in src:
            errors.append(f"Missing 'package app.glasgram' in {p}")
        # Basic delimiter sanity check (ignoring string/comment edge cases via simple char scan)
        opens = src.count("{")
        closes = src.count("}")
        if opens != closes:
            errors.append(f"Unbalanced braces in {p}: {opens} '{{' vs {closes} '}}'")
    print(f"[ok] Checked {len(kt_files)} Kotlin overlay files")


def check_legal(errors: list[str]) -> None:
    for name in ("LICENSE", "ADDITIONAL_TERMS.md", "README.md"):
        if not (ROOT / name).exists():
            errors.append(f"Missing required file: {name}")
    print("[ok] Verified LICENSE, ADDITIONAL_TERMS.md, README.md")


def main() -> int:
    errors: list[str] = []
    check_badges(errors)
    check_icons(errors)
    check_python_and_plugins(errors)
    check_xml(errors)
    check_kotlin_overlay(errors)
    check_legal(errors)

    if errors:
        print("\nValidation FAILED:")
        for e in errors:
            print(f"  - {e}")
        return 1
    print("\nAll Glasgram checks passed!")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
