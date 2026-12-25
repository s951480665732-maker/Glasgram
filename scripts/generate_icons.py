#!/usr/bin/env python3
"""
Generate all Glasgram app & avatar icon packs + showcase sheet:
  - 8 Frutiger Aero glossy silhouette icons (inspired by Nintendo 3DS / Wii U icon picker)
  - 4 Liquid Glass 3 frosted translucent icons
  - 4 Material Design 3 expressive tonal icons
  - 1 crisp Glasgram inline badge icon
  - 1 icon showcase contact sheet PNG

All icons are rendered at 2x supersampling (1024x1024 -> 512x512) for razor-sharp edges.
"""

from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter, ImageFont
import math

ROOT = Path(__file__).resolve().parent.parent
ICONS_DIR = ROOT / "assets" / "icons"
BRANDING_DIR = ROOT / "assets" / "branding"
SIZE = 512
SS = 2
W = SIZE * SS

AERO_PALETTES = {
    "aero_red":     {"bg1": (255, 224, 218), "bg2": (255, 165, 150), "fg1": (255, 92, 66),  "fg2": (208, 18, 18),  "rim": (235, 240, 245), "frame_dark": (148, 158, 168)},
    "aero_navy":    {"bg1": (214, 238, 255), "bg2": (132, 198, 255), "fg1": (44, 156, 255), "fg2": (0, 72, 198),   "rim": (235, 242, 248), "frame_dark": (146, 158, 172)},
    "aero_green":   {"bg1": (226, 250, 220), "bg2": (162, 228, 156), "fg1": (78, 214, 70),  "fg2": (10, 138, 18),  "rim": (235, 240, 245), "frame_dark": (148, 158, 168)},
    "aero_yellow":  {"bg1": (255, 250, 214), "bg2": (255, 222, 122), "fg1": (255, 224, 54), "fg2": (228, 148, 0),  "rim": (238, 242, 246), "frame_dark": (154, 160, 168)},
    "aero_pink":    {"bg1": (255, 228, 242), "bg2": (255, 174, 216), "fg1": (255, 120, 186),"fg2": (218, 38, 118), "rim": (238, 240, 246), "frame_dark": (154, 158, 168)},
    "aero_purple":  {"bg1": (238, 228, 255), "bg2": (198, 168, 255), "fg1": (168, 94, 255), "fg2": (96, 26, 208),  "rim": (238, 240, 248), "frame_dark": (154, 158, 170)},
    "aero_orange":  {"bg1": (255, 236, 214), "bg2": (255, 192, 128), "fg1": (255, 162, 48), "fg2": (224, 82, 0),   "rim": (238, 240, 245), "frame_dark": (156, 158, 166)},
    "aero_teal":    {"bg1": (218, 248, 244), "bg2": (146, 222, 214), "fg1": (36, 208, 188), "fg2": (0, 126, 116),  "rim": (235, 242, 245), "frame_dark": (148, 160, 168)},
    "aero_cyan":    {"bg1": (210, 250, 255), "bg2": (118, 228, 255), "fg1": (18, 210, 255), "fg2": (0, 126, 204),  "rim": (235, 244, 250), "frame_dark": (142, 162, 176)},
    "aero_lime":    {"bg1": (240, 255, 204), "bg2": (186, 240, 112), "fg1": (156, 238, 36), "fg2": (72, 164, 0),   "rim": (238, 244, 238), "frame_dark": (148, 164, 152)},
    "aero_indigo":  {"bg1": (222, 228, 255), "bg2": (152, 172, 255), "fg1": (88, 112, 255), "fg2": (28, 42, 198),  "rim": (236, 240, 248), "frame_dark": (146, 154, 176)},
    "aero_magenta": {"bg1": (255, 220, 248), "bg2": (255, 146, 234), "fg1": (252, 68, 212), "fg2": (176, 12, 144), "rim": (242, 238, 246), "frame_dark": (162, 152, 168)},
    "aero_gold":    {"bg1": (255, 246, 208), "bg2": (255, 208, 108), "fg1": (255, 198, 42), "fg2": (196, 118, 0),  "rim": (244, 242, 236), "frame_dark": (166, 158, 146)},
    "aero_coral":   {"bg1": (255, 228, 222), "bg2": (255, 176, 162), "fg1": (255, 118, 96), "fg2": (212, 54, 38),  "rim": (242, 240, 238), "frame_dark": (164, 156, 152)},
    "aero_mint":    {"bg1": (216, 255, 238), "bg2": (132, 240, 198), "fg1": (48, 226, 164), "fg2": (0, 148, 98),   "rim": (236, 246, 242), "frame_dark": (144, 166, 158)},
    "aero_cobalt":  {"bg1": (210, 232, 255), "bg2": (118, 180, 255), "fg1": (26, 128, 255), "fg2": (0, 52, 176),   "rim": (234, 240, 248), "frame_dark": (142, 156, 176)},
}

LG3_PALETTES = {
    "lg3_ice":      {"top": (196, 236, 255), "bot": (92, 168, 248),  "accent": (255, 255, 255), "tint": (18, 66, 126)},
    "lg3_obsidian": {"top": (78, 92, 124),   "bot": (16, 22, 38),    "accent": (150, 216, 255), "tint": (232, 244, 255)},
    "lg3_aurora":   {"top": (108, 248, 216), "bot": (124, 96, 252),  "accent": (255, 228, 255), "tint": (255, 255, 255)},
    "lg3_prism":    {"top": (255, 168, 226), "bot": (84, 194, 255),  "accent": (255, 252, 220), "tint": (38, 28, 72)},
    "lg3_sunset":   {"top": (255, 178, 108), "bot": (236, 72, 153),  "accent": (255, 244, 200), "tint": (88, 18, 48)},
    "lg3_mint":     {"top": (168, 255, 224), "bot": (16, 185, 148),  "accent": (255, 255, 255), "tint": (8, 78, 62)},
    "lg3_rose":     {"top": (255, 196, 220), "bot": (225, 29, 104),  "accent": (255, 240, 248), "tint": (86, 12, 46)},
    "lg3_cobalt":   {"top": (96, 184, 255),  "bot": (24, 72, 216),   "accent": (210, 238, 255), "tint": (255, 255, 255)},
    "lg3_emerald":  {"top": (134, 248, 172), "bot": (5, 150, 105),   "accent": (236, 255, 244), "tint": (6, 78, 59)},
    "lg3_amber":    {"top": (255, 232, 128), "bot": (245, 124, 0),   "accent": (255, 252, 228), "tint": (96, 42, 0)},
    "lg3_violet":   {"top": (208, 168, 255), "bot": (109, 40, 217),  "accent": (245, 232, 255), "tint": (255, 255, 255)},
    "lg3_cyber":    {"top": (0, 245, 255),   "bot": (255, 0, 184),   "accent": (255, 255, 255), "tint": (24, 10, 56)},
    "lg3_pearl":    {"top": (244, 248, 255), "bot": (196, 218, 246), "accent": (255, 255, 255), "tint": (42, 74, 124)},
    "lg3_lagoon":   {"top": (98, 240, 255),  "bot": (2, 132, 199),   "accent": (224, 252, 255), "tint": (12, 60, 102)},
    "lg3_crimson":  {"top": (255, 120, 136), "bot": (185, 28, 48),   "accent": (255, 228, 232), "tint": (255, 255, 255)},
    "lg3_neon":     {"top": (190, 255, 80),  "bot": (0, 198, 168),   "accent": (255, 255, 230), "tint": (10, 62, 48)},
}

MD3_PALETTES = {
    "md3_lavender":   {"bg": (234, 221, 255), "container": (103, 80, 164), "on": (255, 255, 255), "accent": (208, 188, 255)},
    "md3_ocean":      {"bg": (194, 231, 255), "container": (0, 97, 164),   "on": (255, 255, 255), "accent": (158, 202, 255)},
    "md3_sage":       {"bg": (202, 238, 208), "container": (28, 107, 62),  "on": (255, 255, 255), "accent": (164, 224, 178)},
    "md3_coral":      {"bg": (255, 218, 214), "container": (186, 46, 56),  "on": (255, 255, 255), "accent": (255, 180, 171)},
    "md3_amber":      {"bg": (255, 238, 194), "container": (166, 98, 0),   "on": (255, 255, 255), "accent": (255, 204, 118)},
    "md3_sky":        {"bg": (206, 238, 255), "container": (2, 119, 189),  "on": (255, 255, 255), "accent": (144, 214, 255)},
    "md3_rose":       {"bg": (255, 216, 232), "container": (176, 36, 96),  "on": (255, 255, 255), "accent": (255, 170, 206)},
    "md3_mint":       {"bg": (198, 248, 232), "container": (0, 116, 92),   "on": (255, 255, 255), "accent": (146, 228, 204)},
    "md3_indigo":     {"bg": (222, 224, 255), "container": (56, 72, 168),  "on": (255, 255, 255), "accent": (182, 190, 255)},
    "md3_terracotta": {"bg": (255, 220, 206), "container": (164, 62, 34),  "on": (255, 255, 255), "accent": (255, 182, 156)},
    "md3_teal":       {"bg": (196, 244, 242), "container": (0, 108, 112),  "on": (255, 255, 255), "accent": (136, 220, 222)},
    "md3_plum":       {"bg": (246, 216, 248), "container": (134, 42, 148), "on": (255, 255, 255), "accent": (228, 166, 236)},
    "md3_lime":       {"bg": (232, 250, 196), "container": (82, 126, 12),  "on": (255, 255, 255), "accent": (198, 232, 134)},
    "md3_berry":      {"bg": (248, 216, 236), "container": (148, 24, 98),  "on": (255, 255, 255), "accent": (236, 164, 208)},
    "md3_gold":       {"bg": (255, 242, 202), "container": (146, 106, 0),  "on": (255, 255, 255), "accent": (244, 214, 120)},
    "md3_cobalt":     {"bg": (210, 228, 255), "container": (16, 76, 184),  "on": (255, 255, 255), "accent": (158, 194, 255)},
}


def lerp_color(c1, c2, t):
    t = max(0.0, min(1.0, t))
    return tuple(int(c1[i] + (c2[i] - c1[i]) * t) for i in range(3))


def vertical_gradient(w, h, top, bot):
    img = Image.new("RGB", (w, h))
    px = img.load()
    for y in range(h):
        c = lerp_color(top, bot, y / max(1, h - 1))
        for x in range(w):
            px[x, y] = c
    return img.convert("RGBA")


def diagonal_gradient(w, h, c1, c2):
    img = Image.new("RGB", (w, h))
    px = img.load()
    denom = float(w + h - 2)
    for y in range(h):
        for x in range(w):
            px[x, y] = lerp_color(c1, c2, (x + y) / denom)
    return img.convert("RGBA")


def rounded_mask(w, h, box, radius):
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    d.rounded_rectangle(box, radius=radius, fill=255)
    return mask


def user_silhouette_mask(w, h, head_cy=0.365, head_r=0.165, body_cy=0.84, body_rx=0.33, body_ry=0.31):
    mask = Image.new("L", (w, h), 0)
    d = ImageDraw.Draw(mask)
    cx = w * 0.5
    hr = w * head_r
    hy = h * head_cy
    d.ellipse([cx - hr, hy - hr, cx + hr, hy + hr], fill=255)
    bx = w * body_rx
    by = h * body_ry
    bcy = h * body_cy
    d.ellipse([cx - bx, bcy - by, cx + bx, bcy + by], fill=255)
    return mask


def add_radial_highlight(layer, cx, cy, rx, ry, color=(255, 255, 255), max_alpha=180):
    overlay = Image.new("RGBA", layer.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(overlay)
    steps = 28
    for i in range(steps, 0, -1):
        frac = i / steps
        alpha = int(max_alpha * ((1.0 - frac) ** 1.9))
        d.ellipse([cx - rx * frac, cy - ry * frac, cx + rx * frac, cy + ry * frac],
                  fill=(color[0], color[1], color[2], alpha))
    layer.alpha_composite(overlay)


def render_aero_icon(name, p):
    img = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    pad = int(W * 0.04)
    outer_box = [pad, pad, W - pad, W - pad]
    outer_r = int(W * 0.19)

    # Outer drop shadow
    shadow = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    sd = ImageDraw.Draw(shadow)
    sd.rounded_rectangle([pad, pad + int(W * 0.015), W - pad, W - pad + int(W * 0.015)],
                         radius=outer_r, fill=(0, 30, 50, 75))
    shadow = shadow.filter(ImageFilter.GaussianBlur(int(W * 0.02)))
    img.alpha_composite(shadow)

    # Metallic bezel rim
    rim_grad = vertical_gradient(W, W, p["rim"], p["frame_dark"])
    rim_mask = rounded_mask(W, W, outer_box, outer_r)
    rim_layer = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    rim_layer.paste(rim_grad, (0, 0), rim_mask)
    img.alpha_composite(rim_layer)

    # Inner bevel
    inset = int(W * 0.088)
    inner_box = [inset, inset, W - inset, W - inset]
    inner_r = int(W * 0.14)
    inner_mask = rounded_mask(W, W, inner_box, inner_r)

    bg = vertical_gradient(W, W, p["bg1"], p["bg2"])

    # Diagonal translucent glass rays in background (authentic Wii U / Aero vibe)
    rays = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    rd = ImageDraw.Draw(rays)
    rd.polygon([(0, 0), (W * 0.42, 0), (W * 0.12, W), (0, W)], fill=(255, 255, 255, 72))
    rd.polygon([(W * 0.62, 0), (W * 0.90, 0), (W * 0.56, W), (W * 0.30, W)], fill=(255, 255, 255, 42))
    bg.alpha_composite(rays)

    # Glossy user silhouette
    sil_mask = user_silhouette_mask(W, W, head_cy=0.355, head_r=0.145, body_cy=0.835, body_rx=0.315, body_ry=0.315)
    # Clip silhouette strictly inside inner glass area
    sil_clipped = Image.new("L", (W, W), 0)
    sil_clipped.paste(sil_mask, (0, 0), inner_mask)

    # Slight inner dark outline behind silhouette
    sil_outline = sil_clipped.filter(ImageFilter.MaxFilter(5))
    outline_layer = Image.new("RGBA", (W, W), (p["fg2"][0], p["fg2"][1], p["fg2"][2], 140))
    bg.paste(outline_layer, (0, 0), sil_outline)

    sil_grad = vertical_gradient(W, W, p["fg1"], p["fg2"])
    # Subtle glass sheen inside silhouette
    add_radial_highlight(sil_grad, W * 0.5, W * 0.285, W * 0.115, W * 0.085, (255, 255, 255), 225)
    add_radial_highlight(sil_grad, W * 0.5, W * 0.62, W * 0.22, W * 0.14, (255, 255, 255), 145)
    # Rim bounce light at bottom
    add_radial_highlight(sil_grad, W * 0.5, W * 0.87, W * 0.28, W * 0.09, (255, 255, 255), 85)
    bg.paste(sil_grad, (0, 0), sil_clipped)

    # Crisp glass inner edge highlight & top dome specular arc
    glass = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glass)
    gd.ellipse([inset - W * 0.08, inset - W * 0.30, W - inset + W * 0.08, inset + W * 0.38],
               fill=(255, 255, 255, 68))
    gd.rounded_rectangle(inner_box, radius=inner_r, outline=(255, 255, 255, 190), width=int(W * 0.012))
    bg.alpha_composite(glass)

    # Composite clipped inner card onto outer bezel
    inner_layer = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    inner_layer.paste(bg, (0, 0), inner_mask)
    img.alpha_composite(inner_layer)

    # Bezel white specular stroke
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([pad + 4, pad + 4, W - pad - 4, W - pad - 4],
                        radius=outer_r - 2, outline=(255, 255, 255, 130), width=int(W * 0.008))

    out = img.resize((SIZE, SIZE), Image.Resampling.LANCZOS)
    out.save(ICONS_DIR / "frutiger_aero" / f"{name}.png", "PNG")
    return out


def render_lg3_icon(name, p):
    img = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    pad = int(W * 0.04)
    box = [pad, pad, W - pad, W - pad]
    rad = int(W * 0.24)
    mask = rounded_mask(W, W, box, rad)

    bg = diagonal_gradient(W, W, p["top"], p["bot"])
    # Ambient floating glass orbs
    add_radial_highlight(bg, W * 0.26, W * 0.24, W * 0.36, W * 0.32, p["accent"], 150)
    add_radial_highlight(bg, W * 0.78, W * 0.76, W * 0.34, W * 0.30, p["accent"], 120)

    # Frosted inner glass lens pill (Liquid Glass 3 signature)
    lens_pad = int(W * 0.145)
    lens_box = [lens_pad, lens_pad, W - lens_pad, W - lens_pad]
    lens_r = int(W * 0.21)
    lens_mask = rounded_mask(W, W, lens_box, lens_r)
    frosted = bg.filter(ImageFilter.GaussianBlur(int(W * 0.04)))
    tint_overlay = Image.new("RGBA", (W, W), (255, 255, 255, 58))
    frosted.alpha_composite(tint_overlay)
    bg.paste(frosted, (0, 0), lens_mask)

    # Liquid glass refraction rings & sleek "G" paper-plane emblem
    overlay = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    od = ImageDraw.Draw(overlay)
    od.rounded_rectangle(lens_box, radius=lens_r, outline=(255, 255, 255, 210), width=int(W * 0.014))

    # Crisp Telegram-inspired glass plane glyph inside lens
    plane = [
        (W * 0.26, W * 0.50),
        (W * 0.72, W * 0.30),
        (W * 0.61, W * 0.72),
        (W * 0.48, W * 0.58),
    ]
    wing = [
        (W * 0.48, W * 0.58),
        (W * 0.72, W * 0.30),
        (W * 0.40, W * 0.53),
    ]
    od.polygon(plane, fill=(p["tint"][0], p["tint"][1], p["tint"][2], 215))
    od.polygon(wing, fill=(255, 255, 255, 195))

    # Outer liquid rim highlight
    od.rounded_rectangle(box, radius=rad, outline=(255, 255, 255, 165), width=int(W * 0.016))
    # Specular top crescent
    od.arc([pad + 22, pad + 18, W - pad - 22, int(W * 0.68)], start=195, end=345,
           fill=(255, 255, 255, 210), width=int(W * 0.016))
    bg.alpha_composite(overlay)

    # Shadow
    shadow = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    ImageDraw.Draw(shadow).rounded_rectangle([pad, pad + 14, W - pad, W - pad + 14], radius=rad, fill=(10, 20, 40, 75))
    shadow = shadow.filter(ImageFilter.GaussianBlur(18))
    img.alpha_composite(shadow)

    clipped = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    clipped.paste(bg, (0, 0), mask)
    img.alpha_composite(clipped)

    out = img.resize((SIZE, SIZE), Image.Resampling.LANCZOS)
    out.save(ICONS_DIR / "liquid_glass_3" / f"{name}.png", "PNG")
    return out


def render_md3_icon(name, p):
    img = Image.new("RGBA", (W, W), (0, 0, 0, 0))
    pad = int(W * 0.05)
    box = [pad, pad, W - pad, W - pad]
    rad = int(W * 0.28)
    mask = rounded_mask(W, W, box, rad)

    bg = Image.new("RGBA", (W, W), p["bg"] + (255,))
    d = ImageDraw.Draw(bg)

    # Material 3 expressive scalloped/rounded container shape
    cx, cy = W * 0.5, W * 0.5
    inner_r = W * 0.29
    # Soft accent halo circle offset for tonal depth
    d.ellipse([cx - inner_r * 1.18, cy - inner_r * 1.04, cx + inner_r * 1.04, cy + inner_r * 1.18],
              fill=p["accent"] + (255,))
    # Squircle badge
    sq_pad = int(W * 0.21)
    d.rounded_rectangle([sq_pad, sq_pad, W - sq_pad, W - sq_pad], radius=int(W * 0.20),
                        fill=p["container"] + (255,))

    # Clean flat MD3 paper-plane icon
    plane = [
        (W * 0.29, W * 0.505),
        (W * 0.69, W * 0.325),
        (W * 0.585, W * 0.705),
        (W * 0.475, W * 0.575),
    ]
    d.polygon(plane, fill=p["on"] + (255,))
    fold = [
        (W * 0.475, W * 0.575),
        (W * 0.69, W * 0.325),
        (W * 0.415, W * 0.535),
    ]
    d.polygon(fold, fill=p["accent"] + (255,))

    img.paste(bg, (0, 0), mask)
    out = img.resize((SIZE, SIZE), Image.Resampling.LANCZOS)
    out.save(ICONS_DIR / "material_3" / f"{name}.png", "PNG")
    return out


def render_badge():
    """Render a crisp 256x256 inline badge icon (shown next to Glasgram users' names)."""
    badge_src = Image.open(ICONS_DIR / "frutiger_aero" / "aero_navy.png").convert("RGBA")
    badge = badge_src.resize((256, 256), Image.Resampling.LANCZOS)
    badge.save(BRANDING_DIR / "glasgram_badge.png", "PNG")


def render_showcase(rendered):
    """Build a polished preview collage showing all 48 icons across 3 styles."""
    cw, ch = 1560, 740
    # Mint-to-aqua Frutiger Aero polka-dot backdrop
    canvas = vertical_gradient(cw, ch, (218, 255, 238), (94, 218, 248))
    d = ImageDraw.Draw(canvas)
    for y in range(210, ch, 26):
        offset = 13 if ((y // 26) % 2 == 1) else 0
        alpha = int(110 * ((y - 210) / max(1, ch - 210)))
        dot = Image.new("RGBA", (cw, ch), (0, 0, 0, 0))
        dd = ImageDraw.Draw(dot)
        for x in range(offset, cw, 26):
            dd.ellipse([x - 5, y - 5, x + 5, y + 5], fill=(255, 255, 255, alpha))
        canvas.alpha_composite(dot)

    try:
        font_title = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 36)
        font_sub = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf", 21)
        font_lbl = ImageFont.truetype("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf", 13)
    except Exception:
        font_title = font_sub = font_lbl = ImageFont.load_default()

    d.text((cw // 2, 30), "Glasgram Icon & Avatar Styles Showcase (48 Icons)", fill=(16, 42, 62), anchor="mt", font=font_title)

    sections = [
        (48, "Frutiger Aero (16)", list(AERO_PALETTES.keys()), "aero_"),
        (556, "Liquid Glass 3 (16)", list(LG3_PALETTES.keys()), "lg3_"),
        (1064, "Material Design 3 (16)", list(MD3_PALETTES.keys()), "md3_"),
    ]
    icon_sz = 96
    col_step = 114
    row_step = 126
    for start_x, heading, names, prefix in sections:
        d.text((start_x, 96), heading, fill=(16, 56, 78), font=font_sub)
        for i, name in enumerate(names):
            col = i % 4
            row = i // 4
            x = start_x + col * col_step
            y = 136 + row * row_step
            ic = rendered[name].resize((icon_sz, icon_sz), Image.Resampling.LANCZOS)
            canvas.alpha_composite(ic, (x, y))
            label_text = "Blue" if name == "aero_navy" else name.replace(prefix, "").title()
            d.text((x + icon_sz // 2, y + icon_sz + 4), label_text, fill=(16, 44, 66), anchor="mt", font=font_lbl)

    # Glossy pill OK button echoing the user's screenshot
    btn_box = [cw // 2 - 110, 650, cw // 2 + 110, 712]
    d.rounded_rectangle(btn_box, radius=31, fill=(148, 224, 246), outline=(255, 255, 255), width=4)
    d.text((cw // 2, 681), "OK", fill=(14, 46, 68), anchor="mm", font=font_sub)

    canvas.convert("RGB").save(BRANDING_DIR / "icon_showcase.png", "PNG", optimize=True)


def main():
    for sub in ("frutiger_aero", "liquid_glass_3", "material_3"):
        (ICONS_DIR / sub).mkdir(parents=True, exist_ok=True)
    BRANDING_DIR.mkdir(parents=True, exist_ok=True)

    rendered = {}
    for name, pal in AERO_PALETTES.items():
        rendered[name] = render_aero_icon(name, pal)
    for name, pal in LG3_PALETTES.items():
        rendered[name] = render_lg3_icon(name, pal)
    for name, pal in MD3_PALETTES.items():
        rendered[name] = render_md3_icon(name, pal)

    render_badge()
    render_showcase(rendered)
    print(f"Generated {len(rendered)} icons + glasgram_badge.png + icon_showcase.png")


if __name__ == "__main__":
    main()
