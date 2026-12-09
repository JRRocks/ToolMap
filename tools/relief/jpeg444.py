"""JPEG without chroma subsampling (4:4:4) of the screenshots of shoot.js that lie over a capture of the app: a 2 x 2
subsampling would spread the colours of the slope layer and of the hatching over the pixels around them.

Usage: jpeg444.py <png> <jpg> [<png> <jpg> ...]   (each PNG is removed once its JPEG is written; no metadata)
"""
import os
import sys

from PIL import Image

args = sys.argv[1:]
assert len(args) % 2 == 0, "pairs of <png> <jpg>"
for png, jpg in zip(args[0::2], args[1::2]):
    Image.open(png).convert("RGB").save(jpg, quality=88, optimize=True, subsampling=0)
    os.remove(png)
print("written", len(args) // 2, "JPEG (4:4:4)")
