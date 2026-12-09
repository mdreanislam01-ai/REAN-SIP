#!/usr/bin/env python3
"""Regenerate every CallerX launcher icon from one square source image.

Why this exists
---------------
The previous icon was produced by cropping the artwork edge-to-edge and using it as the
adaptive-icon foreground, so the launcher's own mask zoomed the logo until the phone glyph
touched the mask and looked "zoomed in" (see the v1.5.82 report).

Android adaptive icons are drawn on a 108x108dp canvas where only the middle **66x66dp**
(≈72dp for the safe zone) is guaranteed to be visible: launchers crop to 72dp circles /
squircles and apply parallax. So the artwork must be scaled to fit inside that safe zone and
centred, with the navy background supplied by the icon XML (or baked in for legacy icons).

Usage
-----
    python3 scripts/make-launcher-icon.py path/to/logo.png

A square source is expected; non-square images are centre-cropped to a square first. The
script finds the logo pixels (anything that is not the navy background), crops to them, then
places that crop centred on the adaptive canvas at `GLYPH_FRACTION` of the canvas size, which
keeps the whole glyph inside the 66dp safe zone for every launcher mask.

Writes:
    res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher_foreground.png  (transparent bg)
    res/mipmap-{...}/ic_launcher.png                                        (legacy, navy rounded square)
    res/mipmap-{...}/ic_launcher_round.png                                  (legacy, navy circle)
"""
from __future__ import annotations

import os
import sys

from PIL import Image

# Adaptive icon: 108dp canvas, 72dp guaranteed-visible safe zone, 66dp circle mask.
# 0.62 keeps the glyph comfortably inside the circle/squircle masks with breathing room.
GLYPH_FRACTION = 0.66

BACKGROUND = (18, 35, 63, 255)          # #12233F - same colour as @color/ic_launcher_background
LEGACY_CORNER = 0.22
LEGACY_GLYPH = 0.74                     # corner radius of the legacy square icon (fraction of size)
DENSITIES = {                            # density -> (legacy px, adaptive canvas px)
    "mdpi": (48, 108),
    "hdpi": (72, 162),
    "xhdpi": (96, 216),
    "xxhdpi": (144, 324),
    "xxxhdpi": (192, 432),
}

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "android", "app", "src", "main", "res")


def _is_background(px: tuple[int, int, int]) -> bool:
    r, g, b = px[:3]
    # Everything within a small tolerance of the navy plate counts as background.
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


def find_glyph(img: Image.Image) -> tuple[int, int, int, int]:
    """Bounding box of the logo strokes only.

    The source artwork sits on a white page, and the logo itself contains white strokes - so
    "white pixels" alone is ambiguous. The white page is flood-filled from the border and
    everything it reaches is page background; white islands inside the navy plate are logo.
    Cyan strokes are never background either. Works for transparent sources too (alpha edges
    are treated as page background when they are reachable from the border).
    """
    from collections import deque

    w, h = img.size
    px = img.load()

    def light(p) -> bool:
        if p[3] < 40:
            return True             # transparent = page
        r, g, b = p[:3]
        return r > 170 and g > 170 and b > 170

    page = bytearray(w * h)
    q = deque()
    for x in range(w):
        for y in (0, h - 1):
            if light(px[x, y]) and not page[y * w + x]:
                page[y * w + x] = 1
                q.append((x, y))
    for y in range(h):
        for x in (0, w - 1):
            if light(px[x, y]) and not page[y * w + x]:
                page[y * w + x] = 1
                q.append((x, y))
    while q:
        x, y = q.popleft()
        for nx, ny in ((x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)):
            if 0 <= nx < w and 0 <= ny < h and not page[ny * w + nx] and light(px[nx, ny]):
                page[ny * w + nx] = 1
                q.append((nx, ny))

    minx, miny, maxx, maxy = w, h, -1, -1
    for y in range(h):
        for x in range(w):
            p = px[x, y]
            if p[3] < 40:
                continue
            r, g, b = p[:3]
            cyan = b > 120 and (b - r) > 45
            white = light(p) and not page[y * w + x]
            if cyan or white:
                minx = min(minx, x)
                maxx = max(maxx, x)
                miny = min(miny, y)
                maxy = max(maxy, y)
    if maxx < 0:
        return (0, 0, w, h)
    return (minx, miny, maxx + 1, maxy + 1)


def build_foreground(glyph: Image.Image, canvas: int) -> Image.Image:
    """Centre the glyph on a transparent adaptive canvas at the safe-zone size."""
    target = int(round(canvas * GLYPH_FRACTION))
    gw, gh = glyph.size
    scale = min(target / gw, target / gh)
    size = (max(1, int(round(gw * scale))), max(1, int(round(gh * scale))))
    scaled = glyph.resize(size, Image.LANCZOS)
    out = Image.new("RGBA", (canvas, canvas), (0, 0, 0, 0))
    out.alpha_composite(scaled, ((canvas - size[0]) // 2, (canvas - size[1]) // 2))
    return out


def rounded_mask(size: int, radius: int) -> Image.Image:
    from PIL import ImageDraw

    mask = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, 0, size * 4 - 1, size * 4 - 1), radius=radius * 4, fill=255)
    return mask.resize((size, size), Image.LANCZOS)


def circle_mask(size: int) -> Image.Image:
    from PIL import ImageDraw

    mask = Image.new("L", (size * 4, size * 4), 0)
    ImageDraw.Draw(mask).ellipse((0, 0, size * 4 - 1, size * 4 - 1), fill=255)
    return mask.resize((size, size), Image.LANCZOS)


def build_legacy(glyph: Image.Image, size: int) -> Image.Image:
    """Navy rounded square with the glyph filling most of the tile (pre-Android 8 icon)."""
    tile = Image.new("RGBA", (size, size), BACKGROUND)
    inner = max(1, int(round(size * LEGACY_GLYPH)))
    glyph = glyph.resize((inner, inner), Image.LANCZOS)
    tile.alpha_composite(glyph, ((size - inner) // 2, (size - inner) // 2))
    tile.putalpha(rounded_mask(size, int(round(size * LEGACY_CORNER))))
    return tile


def main(src_path: str) -> int:
    src = Image.open(src_path).convert("RGBA")
    w, h = src.size
    side = min(w, h)
    src = src.crop(((w - side) // 2, (h - side) // 2, (w - side) // 2 + side, (h - side) // 2 + side))

    plate = src.crop(find_plate(src))
    glyph = plate.crop(find_glyph(plate))
    print(f"source {w}x{h} -> plate {plate.size} -> glyph {glyph.size}")

    for density, (legacy_px, canvas_px) in DENSITIES.items():
        folder = os.path.join(RES, f"mipmap-{density}")
        os.makedirs(folder, exist_ok=True)
        fg = build_foreground(glyph, canvas_px)
        fg.save(os.path.join(folder, "ic_launcher_foreground.png"))
        build_legacy(glyph, legacy_px).save(os.path.join(folder, "ic_launcher.png"))
        round_icon = build_legacy(glyph, legacy_px)
        round_icon.putalpha(circle_mask(legacy_px))
        round_icon.save(os.path.join(folder, "ic_launcher_round.png"))
        print(f"  mipmap-{density}: foreground {canvas_px}px, legacy {legacy_px}px")
    return 0


if __name__ == "__main__":
    if len(sys.argv) != 2:
        print(__doc__)
        raise SystemExit(2)
    raise SystemExit(main(sys.argv[1]))
