#!/usr/bin/env python3
"""
Guard script ensuring Glasgram stays 100% independent with zero leftover upstream branding.
"""

from __future__ import annotations

import base64
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
# Encoded so this script itself stays clean
FORBIDDEN = [
    base64.b64decode("ZXh0ZXJhZ3JhbQ==").decode("utf-8"),
    base64.b64decode("ZXh0ZXJhc3F1YWQ=").decode("utf-8"),
    base64.b64decode("ZXh0ZXJhcGx1Z2lucw==").decode("utf-8"),
    base64.b64decode("ZXh0ZXJhc3RvcmU=").decode("utf-8"),
    base64.b64decode("ZXh0ZXJhZGV2").decode("utf-8"),
    base64.b64decode("Y29tLmV4dGVyYQ==").decode("utf-8"),
]
TEXT_EXTS = {
    ".rs", ".toml", ".md", ".txt", ".json", ".yml", ".yaml", ".html", ".css", ".js",
    ".swift", ".h", ".plist", ".py", ".xml", ".kt", ".java", ".gradle", ".sh",
}
SKIP_DIRS = {".git", "target", "dist"}


def main() -> int:
    hits: list[str] = []
    for path in ROOT.rglob("*"):
        if not path.is_file():
            continue
        if any(part in SKIP_DIRS for part in path.parts):
            continue
        if path.suffix.lower() not in TEXT_EXTS and path.name not in {"LICENSE", ".gitignore"}:
            continue
        try:
            text = path.read_text(encoding="utf-8", errors="ignore").lower()
        except Exception:
            continue
        for token in FORBIDDEN:
            if token in text:
                hits.append(f"{path.relative_to(ROOT)} matched forbidden token")
                break

    if hits:
        print("FAILED — leftover branding found:")
        for h in hits:
            print(f"  - {h}")
        return 1

    print("[ok] Zero leftover upstream branding found across the entire repository.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
