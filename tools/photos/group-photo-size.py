#!/usr/bin/env python3
"""Weight of a waypoint photo reduced for the group (P41.14, docs/specs/waypoint-photos.md § 10).

A photo sent to the group must fit in the shape of one POINT message: 12 KiB at most (GroupShape.MAX_BYTES, ADR-113),
of which about 11.5 KiB for the image once the bearing, the date and the header of the photo block are counted. This
script measures, for each image given, what the rule of the spec gives (WebP, long side 480 px then 400, 320, 240,
quality 60 down to 20: what the app would send, Bitmap.CompressFormat.WEBP_LOSSY, decoded by every Android since
API 14), then the largest long side that fits at any quality in WebP and, for comparison, in JPEG and AVIF.
Pillow uses the same libraries as Android (libwebp, libjpeg-turbo): the sizes are close, not identical.

Usage: python3 -I tools/photos/group-photo-size.py <image> [<image> ...] [--out <folder>]
With --out, the WebP of the rule is written there for each image, for the previews.
"""
import io
import os
import sys

from PIL import Image

BUDGET = int(11.5 * 1024)
SIDES = [640, 560, 512, 480, 448, 400, 360, 320, 280, 240]
QUALITIES = [70, 60, 50, 45, 40, 35, 30, 25, 20]
# The rule of docs/specs/waypoint-photos.md § 10: a sharper picture at 480 px before a larger, blurrier one.
RULE_SIDES = [480, 400, 320, 240]
RULE_QUALITIES = [60, 50, 40, 30, 20]


def encoded(image, fmt, quality):
    buffer = io.BytesIO()
    if fmt == "WEBP":
        image.save(buffer, "WEBP", quality=quality, method=4)
    elif fmt == "AVIF":
        image.save(buffer, "AVIF", quality=quality)
    else:
        image.save(buffer, "JPEG", quality=quality, optimize=True)
    return buffer.getvalue()


def reduced(image, side):
    w, h = image.size
    k = side / max(w, h)
    if k >= 1:
        return image
    return image.resize((round(w * k), round(h * k)), Image.LANCZOS)


def best(image, fmt, sides=SIDES, qualities=QUALITIES):
    """The largest long side (then the highest quality) whose file fits the budget."""
    for side in sides:
        small = reduced(image, side)
        for q in qualities:
            data = encoded(small, fmt, q)
            if len(data) <= BUDGET:
                return side, q, len(data), small.size, data
    return None


def main(argv):
    out = None
    if "--out" in argv:
        i = argv.index("--out")
        out = argv[i + 1]
        argv = argv[:i] + argv[i + 2:]
        os.makedirs(out, exist_ok=True)
    print(f"Budget : {BUDGET} octets ({BUDGET / 1024:.1f} Kio)")
    print("image | règle de l'appli (WebP) | WebP, plus grand côté | JPEG | AVIF | WebP 480 px q50 | JPEG 1280 px q80")
    for path in argv:
        image = Image.open(path).convert("RGB")
        row = [os.path.basename(path)]
        rule = best(image, "WEBP", RULE_SIDES, RULE_QUALITIES)
        row.append("—" if rule is None else f"{rule[3][0]}×{rule[3][1]} q{rule[1]} {rule[2]} o")
        if rule is not None and out:
            name = os.path.splitext(os.path.basename(path))[0] + f"-groupe-{rule[2]}o.webp"
            with open(os.path.join(out, name), "wb") as f:
                f.write(rule[4])
        for fmt in ("WEBP", "JPEG", "AVIF"):
            b = best(image, fmt)
            row.append("—" if b is None else f"{b[3][0]}×{b[3][1]} q{b[1]} {b[2]} o")
        row.append(f"{len(encoded(reduced(image, 480), 'WEBP', 50))} o")
        row.append(f"{len(encoded(reduced(image, 1280), 'JPEG', 80))} o")
        print(" | ".join(row))


if __name__ == "__main__":
    main(sys.argv[1:])
