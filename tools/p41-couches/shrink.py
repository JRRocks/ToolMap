"""Reduces the rendered PNGs to 256 colours without changing the flat colours of the screens.

A plain quantization moves every colour, the flat surfaces of the interface included (#FFFFFF cards on a #F1F5F6
page became #F6F8F8 and the cards vanished). Here the colours of the flat areas (cards, panels, pages, bars, swatches,
text: pixels equal to their right and lower neighbours) are reserved: they enter the palette as they are and their
pixels keep them exactly. Only the other pixels (the map of the captures, the edges of the letters) share the rest of
the palette, with Floyd-Steinberg dithering. A figure with few colours is saved as it is, as a palette without loss.
A PNG already reduced (a palette) is left untouched: after rendering only some figures, the folder can be reduced again
and only the new renders change (a second pass would re-encode the others, same pixels but other bytes).

    python3 -I tools/p41-couches/shrink.py <folder of PNG> [--check]

--check: prints, for each PNG, the reserved colours and how many pixels changed colour (0 for each reserved colour).
"""
import os, sys
import numpy as np
from PIL import Image

MIN_FLAT = 150  # pixels of a colour inside flat areas for it to be kept exactly (a 20-px swatch has ~ 300)
MAX_RESERVED = 112  # leaves at least 144 entries for the map and the edges of the letters


def shrink(im):
    """Returns (palette image, reserved colours as an (n, 3) array)."""
    a = np.asarray(im.convert("RGB"))
    flat = a.reshape(-1, 3)
    key = (flat[:, 0].astype(np.uint32) << 16) | (flat[:, 1].astype(np.uint32) << 8) | flat[:, 2]
    uniq, inv, counts = np.unique(key, return_inverse=True, return_counts=True)
    if len(uniq) <= 256:  # nothing to lose
        pal = np.stack([(uniq >> 16) & 255, (uniq >> 8) & 255, uniq & 255], 1).astype(np.uint8)
        out = Image.fromarray(inv.reshape(a.shape[:2]).astype(np.uint8), "P")
        out.putpalette(pal.ravel().tolist() + [0] * (768 - 3 * len(pal)))
        return out, pal
    k2 = key.reshape(a.shape[:2])
    flat_px = np.zeros(a.shape[:2], bool)
    flat_px[:-1, :-1] = (k2[:-1, :-1] == k2[:-1, 1:]) & (k2[:-1, :-1] == k2[1:, :-1])
    flat_counts = np.bincount(inv.reshape(-1), weights=flat_px.reshape(-1), minlength=len(uniq))
    order = np.argsort(-flat_counts)
    res = order[:MAX_RESERVED][flat_counts[order[:MAX_RESERVED]] >= MIN_FLAT]
    reserved_keys = uniq[res]
    reserved = np.stack([(reserved_keys >> 16) & 255, (reserved_keys >> 8) & 255, reserved_keys & 255], 1).astype(np.uint8)
    is_res = np.isin(key, reserved_keys)
    # the palette of the other pixels, made from them alone
    rest = flat[~is_res]
    n_free = 256 - len(reserved)
    side = int(np.ceil(np.sqrt(len(rest))))
    pad = np.zeros((side * side, 3), np.uint8)
    pad[:len(rest)] = rest
    pad[len(rest):] = rest[0]
    q = Image.fromarray(pad.reshape(side, side, 3), "RGB").quantize(colors=n_free, method=Image.Quantize.MEDIANCUT)
    free = np.array(q.getpalette()[:3 * n_free], np.uint8).reshape(-1, 3)
    pal = np.concatenate([reserved, free])
    pal_img = Image.new("P", (1, 1))
    pal_img.putpalette(pal.ravel().tolist() + [0] * (768 - 3 * len(pal)))
    out = im.convert("RGB").quantize(palette=pal_img, dither=Image.Dither.FLOYDSTEINBERG)
    idx = np.asarray(out).reshape(-1).copy()
    # the reserved colours keep their exact index, whatever the dithering did around them
    lookup = {int(k): i for i, k in enumerate(reserved_keys)}
    res_pos = np.nonzero(is_res)[0]
    idx[res_pos] = np.vectorize(lookup.__getitem__, otypes=[np.uint8])(key[res_pos])
    out = Image.fromarray(idx.reshape(a.shape[:2]), "P")
    out.putpalette(pal.ravel().tolist() + [0] * (768 - 3 * len(pal)))
    return out, reserved


def check(before, after, reserved):
    """Pixels of each reserved colour that changed: must be 0."""
    a = np.asarray(before.convert("RGB")).reshape(-1, 3)
    b = np.asarray(after.convert("RGB")).reshape(-1, 3)
    bad = 0
    for c in reserved:
        m = np.all(a == c, axis=1)
        bad += int(np.any(b[m] != c, axis=1).sum())
    return bad


if __name__ == "__main__":
    D = sys.argv[1]
    do_check = "--check" in sys.argv
    before = after = 0
    for f in sorted(os.listdir(D)):
        if not f.endswith(".png"):
            continue
        p = os.path.join(D, f)
        before += os.path.getsize(p)
        src = Image.open(p)
        if src.mode == "P":  # already reduced: left as it is
            if do_check:
                print(f"{f}: déjà réduit, laissé tel quel")
            after += os.path.getsize(p)
            continue
        im = src.convert("RGB")
        out, reserved = shrink(im)
        if do_check:
            print(f"{f}: {len(reserved)} couleurs gardées telles quelles, {check(im, out, reserved)} pixel(s) changé(s)")
        out.save(p, optimize=True)
        after += os.path.getsize(p)
    print(f"{before / 1e6:.1f} Mo -> {after / 1e6:.1f} Mo")
