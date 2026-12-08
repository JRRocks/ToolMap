"""Quantizes the rendered PNGs (256 colours, Floyd-Steinberg) to keep the public repository light."""
import os, sys
from PIL import Image
D = sys.argv[1]
before = after = 0
for f in sorted(os.listdir(D)):
    if not f.endswith(".png"):
        continue
    p = os.path.join(D, f)
    before += os.path.getsize(p)
    im = Image.open(p).convert("RGB")
    im.quantize(colors=256, method=Image.Quantize.FASTOCTREE, dither=Image.Dither.FLOYDSTEINBERG).save(p, optimize=True)
    after += os.path.getsize(p)
print(f"{before / 1e6:.1f} Mo -> {after / 1e6:.1f} Mo")
