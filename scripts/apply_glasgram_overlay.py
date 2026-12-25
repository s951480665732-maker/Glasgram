#!/usr/bin/env python3
"""
Apply the Glasgram overlay onto a clean checkout of exteraSquad/exteraGram (13.2.2).

Usage:
    python3 scripts/apply_glasgram_overlay.py /path/to/exteraGram
"""

from __future__ import annotations

import shutil
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OVERLAY_ROOT = ROOT / "overlay"
ICONS_ROOT = ROOT / "assets" / "icons"
BADGE_PNG = ROOT / "assets" / "branding" / "glasgram_badge.png"

ICON_ALIASES = [
    # (folder, filename_stem, alias_class_name, label, enabled_by_default)
    # Frutiger Aero (16)
    ("frutiger_aero", "aero_red", "org.telegram.messenger.GlasgramAeroRedAlias", "Glasgram", False),
    ("frutiger_aero", "aero_navy", "org.telegram.messenger.GlasgramAeroNavyAlias", "Glasgram", False),
    ("frutiger_aero", "aero_green", "org.telegram.messenger.GlasgramAeroGreenAlias", "Glasgram", False),
    ("frutiger_aero", "aero_yellow", "org.telegram.messenger.GlasgramAeroYellowAlias", "Glasgram", False),
    ("frutiger_aero", "aero_pink", "org.telegram.messenger.GlasgramAeroPinkAlias", "Glasgram", False),
    ("frutiger_aero", "aero_purple", "org.telegram.messenger.GlasgramAeroPurpleAlias", "Glasgram", False),
    ("frutiger_aero", "aero_orange", "org.telegram.messenger.GlasgramAeroOrangeAlias", "Glasgram", False),
    ("frutiger_aero", "aero_teal", "org.telegram.messenger.GlasgramAeroTealAlias", "Glasgram", False),
    ("frutiger_aero", "aero_cyan", "org.telegram.messenger.GlasgramAeroCyanAlias", "Glasgram", False),
    ("frutiger_aero", "aero_lime", "org.telegram.messenger.GlasgramAeroLimeAlias", "Glasgram", False),
    ("frutiger_aero", "aero_indigo", "org.telegram.messenger.GlasgramAeroIndigoAlias", "Glasgram", False),
    ("frutiger_aero", "aero_magenta", "org.telegram.messenger.GlasgramAeroMagentaAlias", "Glasgram", False),
    ("frutiger_aero", "aero_gold", "org.telegram.messenger.GlasgramAeroGoldAlias", "Glasgram", False),
    ("frutiger_aero", "aero_coral", "org.telegram.messenger.GlasgramAeroCoralAlias", "Glasgram", False),
    ("frutiger_aero", "aero_mint", "org.telegram.messenger.GlasgramAeroMintAlias", "Glasgram", False),
    ("frutiger_aero", "aero_cobalt", "org.telegram.messenger.GlasgramAeroCobaltAlias", "Glasgram", False),
    # Liquid Glass 3 (16)
    ("liquid_glass_3", "lg3_ice", "org.telegram.messenger.GlasgramLg3IceAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_obsidian", "org.telegram.messenger.GlasgramLg3ObsidianAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_aurora", "org.telegram.messenger.GlasgramLg3AuroraAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_prism", "org.telegram.messenger.GlasgramLg3PrismAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_sunset", "org.telegram.messenger.GlasgramLg3SunsetAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_mint", "org.telegram.messenger.GlasgramLg3MintAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_rose", "org.telegram.messenger.GlasgramLg3RoseAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_cobalt", "org.telegram.messenger.GlasgramLg3CobaltAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_emerald", "org.telegram.messenger.GlasgramLg3EmeraldAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_amber", "org.telegram.messenger.GlasgramLg3AmberAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_violet", "org.telegram.messenger.GlasgramLg3VioletAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_cyber", "org.telegram.messenger.GlasgramLg3CyberAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_pearl", "org.telegram.messenger.GlasgramLg3PearlAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_lagoon", "org.telegram.messenger.GlasgramLg3LagoonAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_crimson", "org.telegram.messenger.GlasgramLg3CrimsonAlias", "Glasgram", False),
    ("liquid_glass_3", "lg3_neon", "org.telegram.messenger.GlasgramLg3NeonAlias", "Glasgram", False),
    # Material Design 3 (16)
    ("material_3", "md3_lavender", "org.telegram.messenger.GlasgramMd3LavenderAlias", "Glasgram", False),
    ("material_3", "md3_ocean", "org.telegram.messenger.GlasgramMd3OceanAlias", "Glasgram", False),
    ("material_3", "md3_sage", "org.telegram.messenger.GlasgramMd3SageAlias", "Glasgram", False),
    ("material_3", "md3_coral", "org.telegram.messenger.GlasgramMd3CoralAlias", "Glasgram", False),
    ("material_3", "md3_amber", "org.telegram.messenger.GlasgramMd3AmberAlias", "Glasgram", False),
    ("material_3", "md3_sky", "org.telegram.messenger.GlasgramMd3SkyAlias", "Glasgram", False),
    ("material_3", "md3_rose", "org.telegram.messenger.GlasgramMd3RoseAlias", "Glasgram", False),
    ("material_3", "md3_mint", "org.telegram.messenger.GlasgramMd3MintAlias", "Glasgram", False),
    ("material_3", "md3_indigo", "org.telegram.messenger.GlasgramMd3IndigoAlias", "Glasgram", False),
    ("material_3", "md3_terracotta", "org.telegram.messenger.GlasgramMd3TerracottaAlias", "Glasgram", False),
    ("material_3", "md3_teal", "org.telegram.messenger.GlasgramMd3TealAlias", "Glasgram", False),
    ("material_3", "md3_plum", "org.telegram.messenger.GlasgramMd3PlumAlias", "Glasgram", False),
    ("material_3", "md3_lime", "org.telegram.messenger.GlasgramMd3LimeAlias", "Glasgram", False),
    ("material_3", "md3_berry", "org.telegram.messenger.GlasgramMd3BerryAlias", "Glasgram", False),
    ("material_3", "md3_gold", "org.telegram.messenger.GlasgramMd3GoldAlias", "Glasgram", False),
    ("material_3", "md3_cobalt", "org.telegram.messenger.GlasgramMd3CobaltAlias", "Glasgram", False),
]


def copy_overlay_sources(target: Path) -> None:
    src_java = OVERLAY_ROOT / "TMessagesProj" / "src" / "main" / "java"
    dst_java = target / "TMessagesProj" / "src" / "main" / "java"
    shutil.copytree(src_java, dst_java, dirs_exist_ok=True)
    print(f"[ok] Copied Java/Kotlin overlay -> {dst_java}")

    src_res = OVERLAY_ROOT / "TMessagesProj" / "src" / "main" / "res"
    dst_res = target / "TMessagesProj" / "src" / "main" / "res"
    shutil.copytree(src_res, dst_res, dirs_exist_ok=True)
    print(f"[ok] Copied string resources -> {dst_res}")

    dst_nodpi = dst_res / "drawable-nodpi"
    dst_nodpi.mkdir(parents=True, exist_ok=True)
    for folder, stem, _, _, _ in ICON_ALIASES:
        src_png = ICONS_ROOT / folder / f"{stem}.png"
        if not src_png.exists():
            raise FileNotFoundError(f"Missing icon asset: {src_png}")
        shutil.copy2(src_png, dst_nodpi / f"glasgram_icon_{stem}.png")
    if BADGE_PNG.exists():
        shutil.copy2(BADGE_PNG, dst_nodpi / "glasgram_badge.png")
    print(f"[ok] Copied {len(ICON_ALIASES)} icons + badge -> {dst_nodpi}")


def write_manifest_aliases(target: Path) -> None:
    lines = [
        '<?xml version="1.0" encoding="utf-8"?>',
        '<manifest xmlns:android="http://schemas.android.com/apk/res/android">',
        "    <application>",
    ]
    for _, stem, alias_name, label, enabled in ICON_ALIASES:
        en = "true" if enabled else "false"
        lines.extend([
            f'        <activity-alias',
            f'            android:name="{alias_name}"',
            f'            android:enabled="{en}"',
            f'            android:exported="true"',
            f'            android:icon="@drawable/glasgram_icon_{stem}"',
            f'            android:label="{label}"',
            f'            android:targetActivity="org.telegram.ui.LaunchActivity">',
            f'            <intent-filter>',
            f'                <action android:name="android.intent.action.MAIN" />',
            f'                <category android:name="android.intent.category.LAUNCHER" />',
            f'            </intent-filter>',
            f'        </activity-alias>',
        ])
    lines.extend(["    </application>", "</manifest>", ""])
    manifest_path = target / "TMessagesProj" / "src" / "main" / "AndroidManifest-glasgram.xml"
    manifest_path.write_text("\n".join(lines), encoding="utf-8")
    print(f"[ok] Generated {manifest_path}")

    # Register static manifest file in TMessagesProj/gradle/extera-appicons.gradle (idempotent)
    appicons_gradle = target / "TMessagesProj" / "gradle" / "extera-appicons.gradle"
    if appicons_gradle.exists():
        content = appicons_gradle.read_text(encoding="utf-8")
        marker = "AndroidManifest-glasgram.xml"
        if marker not in content:
            snippet = (
                '\nif (file("$projectDir/src/main/AndroidManifest-glasgram.xml").exists()) {\n'
                '    androidComponents {\n'
                '        onVariants(selector().all()) { variant ->\n'
                '            variant.sources.manifests.addStaticManifestFile("src/main/AndroidManifest-glasgram.xml")\n'
                '        }\n'
                '    }\n'
                '}\n'
            )
            appicons_gradle.write_text(content + snippet, encoding="utf-8")
            print(f"[ok] Registered {marker} in {appicons_gradle.name}")


def patch_file(path: Path, old: str, new: str, label: str) -> None:
    text = path.read_text(encoding="utf-8")
    if new in text:
        print(f"[skip] {label} already applied in {path.name}")
        return
    if old not in text:
        print(f"[warn] Anchor not found for {label} in {path.name} — upstream changed?")
        return
    path.write_text(text.replace(old, new, 1), encoding="utf-8")
    print(f"[ok] Patched {label} in {path.name}")


def patch_upstream_hooks(target: Path) -> None:
    # 1. ApplicationLoader.java -> bootstrap GlasgramInit.init()
    app_loader = target / "TMessagesProj" / "src" / "main" / "java" / "org" / "telegram" / "messenger" / "ApplicationLoader.java"
    if app_loader.exists():
        patch_file(
            app_loader,
            "package org.telegram.messenger;",
            "package org.telegram.messenger;\n\nimport app.glasgram.GlasgramInit;",
            "GlasgramInit import",
        )
        patch_file(
            app_loader,
            "        MediaController.getInstance();",
            "        GlasgramInit.init();\n        MediaController.getInstance();",
            "GlasgramInit.init()",
        )

    # 2. MainPreferencesActivity.kt -> add Glasgram entry item at top of Categories
    prefs = target / "TMessagesProj" / "src" / "main" / "java" / "com" / "exteragram" / "messenger" / "preferences" / "MainPreferencesActivity.kt"
    if prefs.exists():
        patch_file(
            prefs,
            "import com.exteragram.messenger.plugins.PluginsController",
            "import app.glasgram.ui.GlasgramPreferencesActivity\nimport com.exteragram.messenger.plugins.PluginsController",
            "GlasgramPreferencesActivity import",
        )
        patch_file(
            prefs,
            "        GENERAL_CATEGORY,",
            "        GLASGRAM_CATEGORY,\n        GENERAL_CATEGORY,",
            "GLASGRAM_CATEGORY enum",
        )
        patch_file(
            prefs,
            '        items.add(UItem.asHeader(getString(R.string.Categories)))',
            '        items.add(UItem.asHeader(getString(R.string.Categories)))\n        items.add(uButton(PreferenceItem.GLASGRAM_CATEGORY, "Glasgram", R.drawable.msg_theme, value = "Aero / LG3 / MD3", linkAlias = "glasgram"))',
            "Glasgram button in MainPreferencesActivity",
        )
        patch_file(
            prefs,
            "            PreferenceItem.GENERAL_CATEGORY -> presentFragment(GeneralPreferencesActivity())",
            "            PreferenceItem.GLASGRAM_CATEGORY -> presentFragment(GlasgramPreferencesActivity())\n            PreferenceItem.GENERAL_CATEGORY -> presentFragment(GeneralPreferencesActivity())",
            "Glasgram click handler",
        )

    # 3. ConnectionsManager.java -> Ghost Mode outgoing request filter
    conn_mgr = target / "TMessagesProj" / "src" / "main" / "java" / "org" / "telegram" / "tgnet" / "ConnectionsManager.java"
    if conn_mgr.exists():
        patch_file(
            conn_mgr,
            "    private void sendRequestInternal(TLObject object, RequestDelegate onComplete, RequestDelegateTimestamp onCompleteTimestamp, QuickAckDelegate onQuickAck, WriteToSocketDelegate onWriteToSocket, int flags, int datacenterId, int connectionType, boolean immediate, int requestToken) {",
            "    private void sendRequestInternal(TLObject object, RequestDelegate onComplete, RequestDelegateTimestamp onCompleteTimestamp, QuickAckDelegate onQuickAck, WriteToSocketDelegate onWriteToSocket, int flags, int datacenterId, int connectionType, boolean immediate, int requestToken) {\n        if (app.glasgram.privacy.GhostModeManager.shouldBlockRequest(object)) {\n            return;\n        }",
            "GhostModeManager.shouldBlockRequest()",
        )

    # 4. DialogCell.java -> Glasgram inline badge next to mod users' names
    dialog_cell = target / "TMessagesProj" / "src" / "main" / "java" / "org" / "telegram" / "ui" / "Cells" / "DialogCell.java"
    if dialog_cell.exists():
        patch_file(
            dialog_cell,
            "                        nameString = AndroidUtilities.escape(UserObject.getUserName(user));",
            "                        nameString = app.glasgram.badges.GlasgramBadgeDrawable.decorateUserName(getContext(), user.id, AndroidUtilities.escape(UserObject.getUserName(user)));",
            "GlasgramBadgeDrawable.decorateUserName()",
        )

    # 5. AvatarDrawable.java -> Glasgram glossy bevel / frosted rim / MD3 ring on placeholder avatars
    avatar_drawable = target / "TMessagesProj" / "src" / "main" / "java" / "org" / "telegram" / "ui" / "Components" / "AvatarDrawable.java"
    if avatar_drawable.exists():
        patch_file(
            avatar_drawable,
            "            if (rotate45Background) {\n                canvas.restore();\n            }\n        }",
            "            if (rotate45Background) {\n                canvas.restore();\n            }\n            app.glasgram.theme.GlasgramAvatarStyle.drawAvatarOverlay(canvas, 0f, 0f, size, size);\n        }",
            "GlasgramAvatarStyle.drawAvatarOverlay()",
        )


def main() -> int:
    if len(sys.argv) != 2:
        print(f"Usage: {sys.argv[0]} /path/to/exteraGram", file=sys.stderr)
        return 2
    target = Path(sys.argv[1]).resolve()
    if not (target / "TMessagesProj").is_dir():
        print(f"Error: {target} does not look like an exteraGram checkout (missing TMessagesProj/)", file=sys.stderr)
        return 1

    copy_overlay_sources(target)
    write_manifest_aliases(target)
    patch_upstream_hooks(target)
    print("[done] Glasgram overlay applied successfully!")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
