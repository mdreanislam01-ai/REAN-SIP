#!/usr/bin/env python3
"""Regenerate every CallerX launcher icon from one square source image.

Android adaptive icons use a 108x108dp canvas where the outer 18dp on each side is reserved
for parallax / launcher masks and only the inner 66-72dp viewport is visible on screen (just
like Google, YouTube, Facebook and other standard Android apps).

In the source CallerX artwork (`scripts/callerx-logo-source.png`), the white-and-cyan glyph
occupies ~64.1% of the navy tile. Setting `GLYPH_FRACTION = 0.43` on the 108dp canvas places
the glyph at ~46.4dp, which is ~64.5% of the 72dp squircle viewport and ~70% of the 66dp
circle safe zone — matching the exact proportions of the designed icon without any zooming
or edge clipping on any Android launcher mask (circle, squircle, teardrop, rounded square).

Usage
-----
    python3 scripts/make-launcher-icon.py scripts/callerx-logo-source.png

Writes:
    res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher_foreground.png  (transparent bg)
    res/mipmap-{...}/ic_launcher_monochrome.png                             (monochrome silhouette)
    res/mipmap-{...}/ic_launcher.png                                        (legacy, navy rounded square)
    res/mipmap-{...}/ic_launcher_round.png                                  (legacy, navy circle)
"""
from __future__ import annotations

import os
import sys

from PIL import Image

# Adaptive icon: 108dp canvas. 0.43 * 108dp = 46.44dp, which sits comfortably inside Android's
# 66dp safe zone and matches the 64% glyph-to-tile proportion of the original CallerX artwork.
GLYPH_FRACTION = 0.43

BACKGROUND = (18, 35, 63, 255)          # #12233F - same colour as @color/ic_launcher_background
CYAN_STROKE = (0, 168, 252)             # #00A8FC - cyan stroke of the CallerX X-mark
WHITE_STROKE = (255, 255, 255)
LEGACY_CORNER = 0.225
LEGACY_GLYPH = 0.64                     # matches the 64% glyph-to-plate ratio of the source logo
LEGACY_ROUND_GLYPH = 0.62               # slightly inset so diagonal tips sit cleanly inside a circle
DENSITIES = {                           # density -> (legacy px, adaptive canvas px)
    "mdpi": (48, 108),
    "hdpi": (72, 162),
    "xhdpi": (96, 216),
    "xxhdpi": (144, 324),
    "xxxhdpi": (192, 432),
}

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "android", "app", "src", "main", "res")


def _is_background(px: tuple[int, int, int, int]) -> bool:
    r, g, b = px[:3]
    return abs(r - BACKGROUND[0]) < 26 and abs(g - BACKGROUND[1]) < 26 and abs(b - BACKGROUND[2]) < 30


def find_plate(img: Image.Image) -> tuple[int, int, int, int]:
    """Bounding box of the navy plate inside the (white/transparent padded) source image."""
    w, h = img.size
    px = img.load()
    minx, miny, maxx, maxy = w, h, -1, -1
    for y in range(h):
        for x in range(w):
            p = px[x, y]
            if p[3] < 40:
                continue
            if _is_background(p):
                minx = min(minx, x)
                maxx = max(maxx, x)
                miny = min(miny, y)
                maxy = max(maxy, y)
    if maxx < 0:
        return (0, 0, w, h)
    return (minx, miny, maxx + 1, maxy + 1)


def extract_clean_glyph(plate: Image.Image) -> Image.Image:
    """Extract the white-and-cyan glyph on a transparent background with clean anti-aliased alpha.

    Unmixes each pixel inside the plate against the #12233F navy background so JPEG compression
    ringing is stripped and stroke edges stay razor-sharp on any adaptive background.
    """
    pw, ph = plate.size
    px = plate.load()
    out = Image.new("RGBA", (pw, ph), (0, 0, 0, 0))
    opx = out.load()

    bg_r, bg_g, bg_b = BACKGROUND[:3]
    dw_r, dw_g, dw_b = WHITE_STROKE[0] - bg_r, WHITE_STROKE[1] - bg_g, WHITE_STROKE[2] - bg_b
    dw_norm = dw_r * dw_r + dw_g * dw_g + dw_b * dw_b
    dc_r, dc_g, dc_b = CYAN_STROKE[0] - bg_r, CYAN_STROKE[1] - bg_g, CYAN_STROKE[2] - bg_b
    dc_norm = dc_r * dc_r + dc_g * dc_g + dc_b * dc_b

    # Stay clear of the plate's outer rounded corners (which blend into the white page).
    margin = int(round(min(pw, ph) * 0.11))
    minx, miny, maxx, maxy = pw, ph, -1, -1

    for y in range(margin, ph - margin):
        for x in range(margin, pw - margin):
            p = px[x, y]
            if p[3] < 40:
                continue
            r, g, b = p[:3]
            dr, dg, db = r - bg_r, g - bg_g, b - bg_b
            if dr < 12 and dg < 12 and db < 12:
                continue

            aw = max(0.0, min(1.0, (dr * dw_r + dg * dw_g + db * dw_b) / dw_norm))
            err_w = (
                (r - (bg_r + aw * dw_r)) ** 2
                + (g - (bg_g + aw * dw_g)) ** 2
                + (b - (bg_b + aw * dw_b)) ** 2
            )

            ac = max(0.0, min(1.0, (dr * dc_r + dg * dc_g + db * dc_b) / dc_norm))
            err_c = (
                (r - (bg_r + ac * dc_r)) ** 2
                + (g - (bg_g + ac * dc_g)) ** 2
                + (b - (bg_b + ac * dc_b)) ** 2
            )

            a, fg = (aw, WHITE_STROKE) if err_w <= err_c else (ac, CYAN_STROKE)
            if a > 0.04:
                alpha_int = int(round(min(1.0, a) * 255))
                opx[x, y] = (fg[0], fg[1], fg[2], alpha_int)
                if alpha_int > 25:
                    minx = min(minx, x)
                    maxx = max(maxx, x)
                    miny = min(miny, y)
                    maxy = max(maxy, y)

    if maxx < 0:
        return out
    return out.crop((minx, miny, maxx + 1, maxy + 1))


def build_foreground(glyph: Image.Image, canvas: int) -> Image.Image:
    """Centre the glyph on a transparent adaptive canvas inside the safe zone."""
    target = int(round(canvas * GLYPH_FRACTION))
    gw, gh = glyph.size
    scale = min(target / gw, target / gh)
    size = (max(1, int(round(gw * scale))), max(1, int(round(gh * scale))))
    scaled = glyph.resize(size, Image.LANCZOS)
    out = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    out.alpha_composite(scaled, ((canvas - size[0]) // 2, (canvas - size[1]) // 2))
    return out


def build_monochrome(fg: Image.Image) -> Image.Image:
    """Single-colour white silhouette for Android 13+ themed icons."""
    _, _, _, a = fg.split()
    white = Image.new("L", fg.size, 255)
    return Image.merge("RGBA", (white, white, white, a))


def rounded_mask(size: int, radius: int) -> Image.Image:
    from PIL import ImageDraw

    mask = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).rounded_rectangle(
        (0, 0, size * 4 - 1, size * 4 - 1), radius=radius * 4, fill=255
    )
    return mask.resize((size, size), Image.LANCZOS)


def circle_mask(size: int) -> Image.Image:
    from PIL import ImageDraw

    mask = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size * 4 - 1, size * 4 - 1), fill=255)
    return mask.resize((size, size), Image.LANCZOS)


def build_legacy(glyph: Image.Image, size: int, glyph_fraction: float, circular: bool) -> Image.Image:
    """Navy rounded square or circle with the glyph proportioned like the source artwork."""
    tile = Image.new("RGBA", (size, size), BACKGROUND)
    target = max(1, int(round(size * glyph_fraction)))
    gw, gh = glyph.size
    scale = min(target / gw, target / gh)
    gsize = (max(1, int(round(gw * scale))), max(1, int(round(gh * scale))))
    scaled = glyph.resize(gsize, Image.LANCZOS)
    tile.alpha_composite(scaled, ((size - gsize[0]) // 2, (size - gsize[1]) // 2))
    if circular:
        tile.putalpha(circle_mask(size))
    else:
        tile.putalpha(rounded_mask(size, int(round(size * LEGACY_CORNER))))
    return tile


def main(src_path: str) -> int:
    src = Image.open(src_path).convert("RGBA")
    w, h = src.size
    side = min(w, h)
    src = src.crop(((w - side) // 2, (h - side) // 2, (w - side) // 2 + side, (h - side) // 2 + side))

    plate = src.crop(find_plate(src))
    glyph = extract_clean_glyph(plate)
    print(f"source {w}x{h} -> plate {plate.size} -> glyph {glyph.size}")

    for density, (legacy_px, canvas_px) in DENSITIES.items():
        folder = os.path.join(RES, f"mipmap-{density}")
        os.makedirs(folder, exist_ok=True)
        fg = build_foreground(glyph, canvas_px)
        fg.save(os.path.join(folder, "ic_launcher_foreground.png"))
        build_monochrome(fg).save(os.path.join(folder, "ic_launcher_monochrome.png"))
        build_legacy(glyph, legacy_px, LEGACY_GLYPH, circular=False).save(
            os.path.join(folder, "ic_launcher.png")
        )
        build_legacy(glyph, legacy_px, LEGACY_ROUND_GLYPH, circular=True).save(
            os.path.join(folder, "ic_launcher_round.png")
        )
        print(f"  mipmap-{density}: foreground/monochrome {canvas_px}px, legacy {legacy_px}px")
    return 0


if __name__ == "__main__":
    if len(sys.argv) != 2:
        print(__doc__)
        raise SystemExit(2)
    raise SystemExit(main(sys.argv[1]))
