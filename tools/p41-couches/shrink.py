"""Reduces the rendered PNGs to 256 colours without changing the flat colours of the screens nor losing the hue of
the small marks.

A plain quantization moves every colour, the flat surfaces of the interface included (#FFFFFF cards on a #F1F5F6
page became #F6F8F8 and the cards vanished), and gives no colour to the small saturated areas (the hatching of the
swatches turned grey, the IGN Pentes thumbnail brown). Here, in this order:
1. the colours of the flat areas (cards, panels, pages, bars, swatches, text: pixels equal to their right and lower
   neighbours) are reserved: they enter the palette as they are and their pixels keep them exactly;
2. the colours of the legend (LEGEND: hatching, dots, dashes and outlines of the swatches) that the image has are
   reserved too; then a first palette of the other pixels (median cut, then k-means) is made with room left aside,
   and the marks are found against it: an exact colour of at least MIN_MARK pixels that it would move by more than
   MARK_DE (CIE76), the most frequent and most moved first; they are reserved as well;
3. the outliers, colours that this palette and the marks still move by more than OUTLIER_DE (a small icon of the map,
   the end of a line), enter the palette as they are, one at a time, the largest pixels x distance² first;
4. the other pixels get the rest of the palette (median cut, then k-means until fewer than 8 pixels change),
   with Floyd-Steinberg dithering.
A figure with few colours is saved as it is, as a palette without loss.
A PNG already reduced (a palette) is left untouched: after rendering only some figures, the folder can be reduced again
and only the new renders change (a second pass would re-encode the others, same pixels but other bytes).
Everything is deterministic: Pillow's median cut and k-means, numpy elementwise operations, no randomness.

    python3 -I tools/p41-couches/shrink.py <folder of PNG> [--check]

--check: prints, for each PNG, the reserved colours (marks included) and how many of their pixels changed colour
(0 for each reserved colour).
"""
import os, sys
import numpy as np
from PIL import Image

MIN_FLAT = 150  # pixels of a colour inside flat areas for it to be kept exactly (a 20-px swatch has ~ 300)
MAX_RESERVED = 112  # flat colours at most; with the legend, the marks and the outliers, at least 69 entries stay
KMEANS = 8  # k-means after the median cut, until fewer than 8 pixels change: without it, small saturated areas lost
#             their hue (the IGN Pentes thumbnail turned brown, the red disc of the position dark violet)
KMEANS_PROBE = 2000  # the same, stopped earlier, for the first palette that only finds the marks
MIN_MARK = 12  # pixels of one exact colour for it to count as a mark (the hatching of a 13-px swatch has ~ 60)
MARK_DE = 3.0  # CIE76 distance to the nearest colour of the palette beyond which a mark is kept exactly (2.3: just seen)
MAX_MARKS = 32
# the colours of the swatches, hatching, dots, dashes and outlines of the previews (pages_core, compose_captures):
# kept exactly whenever an image has at least MIN_MARK pixels of one of them, whatever the palette would do
LEGEND = (0xEA6161, 0xFCEBEB, 0xFC9D26, 0x8E24AA, 0x43A047, 0x2E7D32, 0x6B7478, 0x5F686C, 0xE53935, 0xD32F2F, 0xFF6F00)
OUTLIER_DE = 10.0  # a colour that the first palette would move by more than this is an outlier
N_OUTLIER = 32  # outliers added to the palette at most


def lab(rgb):
    """CIE Lab (D65) of an (n, 3) array of sRGB colours; elementwise operations only, so the same on any machine."""
    c = np.asarray(rgb, np.float64) / 255.0
    c = np.where(c <= 0.04045, c / 12.92, ((c + 0.055) / 1.055) ** 2.4)
    x = (c[:, 0] * 0.4124 + c[:, 1] * 0.3576 + c[:, 2] * 0.1805) / 0.95047
    y = c[:, 0] * 0.2126 + c[:, 1] * 0.7152 + c[:, 2] * 0.0722
    z = (c[:, 0] * 0.0193 + c[:, 1] * 0.1192 + c[:, 2] * 0.9505) / 1.08883
    f = [np.where(t > (6 / 29) ** 3, np.cbrt(t), t / (3 * (6 / 29) ** 2) + 4 / 29) for t in (x, y, z)]
    return np.stack([116 * f[1] - 16, 500 * (f[0] - f[1]), 200 * (f[1] - f[2])], 1)


def distance_to(cols, pal):
    """CIE76 distance from each colour of cols to the nearest colour of pal (both (n, 3) Lab arrays)."""
    out = np.empty(len(cols))
    for i in range(0, len(cols), 4096):
        d = cols[i:i + 4096, None, :] - pal[None, :, :]
        out[i:i + 4096] = np.sqrt((d * d).sum(-1)).min(1)
    return out


def rgb_of(keys):
    return np.stack([(keys >> 16) & 255, (keys >> 8) & 255, keys & 255], 1).astype(np.uint8)


def free_palette(flat, key, reserved_keys, n_free, kmeans):
    """The palette of the pixels that are not reserved, made from them alone: median cut, then k-means."""
    rest = flat[~np.isin(key, reserved_keys)]
    side = int(np.ceil(np.sqrt(len(rest))))
    pad = np.zeros((side * side, 3), np.uint8)
    pad[:len(rest)] = rest
    pad[len(rest):] = rest[0]
    q = Image.fromarray(pad.reshape(side, side, 3), "RGB").quantize(colors=n_free, method=Image.Quantize.MEDIANCUT,
                                                                    kmeans=kmeans)
    return np.array(q.getpalette()[:3 * n_free], np.uint8).reshape(-1, 3)


def shrink(im):
    """Returns (palette image, reserved colours as an (n, 3) array, how many of them are marks)."""
    a = np.asarray(im.convert("RGB"))
    flat = a.reshape(-1, 3)
    key = (flat[:, 0].astype(np.uint32) << 16) | (flat[:, 1].astype(np.uint32) << 8) | flat[:, 2]
    uniq, inv, counts = np.unique(key, return_inverse=True, return_counts=True)
    if len(uniq) <= 256:  # nothing to lose
        pal = rgb_of(uniq)
        out = Image.fromarray(inv.reshape(a.shape[:2]).astype(np.uint8), "P")
        out.putpalette(pal.ravel().tolist() + [0] * (768 - 3 * len(pal)))
        return out, pal, 0
    # 1. the colours of the flat areas
    k2 = key.reshape(a.shape[:2])
    flat_px = np.zeros(a.shape[:2], bool)
    flat_px[:-1, :-1] = (k2[:-1, :-1] == k2[:-1, 1:]) & (k2[:-1, :-1] == k2[1:, :-1])
    flat_counts = np.bincount(inv.reshape(-1), weights=flat_px.reshape(-1), minlength=len(uniq))
    order = np.argsort(-flat_counts)
    res = order[:MAX_RESERVED][flat_counts[order[:MAX_RESERVED]] >= MIN_FLAT]
    flat_keys = uniq[res]
    # 2. the colours of the legend that the image has, then the marks: thin hatching, outlines and dots of the
    # swatches, small icons; an exact colour of at least MIN_MARK pixels that a first palette (the slots of the marks
    # left aside) would move by more than MARK_DE, the most frequent and most moved first; each chosen mark also
    # serves the candidates close to it
    legend = (np.isin(uniq, np.array(LEGEND, uniq.dtype)) & (counts >= MIN_MARK)) & ~np.isin(uniq, flat_keys)
    fixed_keys = np.concatenate([flat_keys, uniq[legend]]).astype(uniq.dtype)
    probe = free_palette(flat, key, fixed_keys, 256 - len(fixed_keys) - MAX_MARKS, KMEANS_PROBE)
    cand = (~np.isin(uniq, fixed_keys)) & (counts >= MIN_MARK)
    cl = lab(rgb_of(uniq[cand]))
    d = distance_to(cl, lab(np.concatenate([rgb_of(fixed_keys), probe])))
    cc = counts[cand]
    marks = []
    while len(marks) < MAX_MARKS:
        score = np.where(d > MARK_DE, cc * d, 0)
        i = int(np.argmax(score))
        if score[i] <= 0:
            break
        marks.append(i)
        d = np.minimum(d, distance_to(cl, cl[i:i + 1]))
    reserved_keys = np.concatenate([fixed_keys, uniq[cand][marks]]).astype(uniq.dtype)
    reserved = rgb_of(reserved_keys)
    # 3. the outliers: colours (exact or not) that the first palette and the marks would still move by more than
    # OUTLIER_DE (a small icon of the map, the end of a line). One at a time, the colour with the largest
    # pixels x distance² enters the palette as it is, until none is that far or N_OUTLIER have entered
    others = ~np.isin(uniq, reserved_keys)
    ok = rgb_of(uniq[others])
    ol = lab(ok)
    oc = counts[others].astype(np.float64)
    dd = distance_to(ol, lab(np.concatenate([reserved, probe])))
    picked = []
    while len(picked) < N_OUTLIER:
        score = np.where(dd > OUTLIER_DE, oc * dd * dd, 0)
        i = int(np.argmax(score))
        if score[i] <= 0:
            break
        picked.append(i)
        dd = np.minimum(dd, distance_to(ol, ol[i:i + 1]))
    extra = ok[picked].reshape(-1, 3)
    # 4. the palette of the other pixels, the final one, with every slot left
    free = free_palette(flat, key, reserved_keys, 256 - len(reserved_keys) - len(extra), KMEANS)
    pal = np.concatenate([reserved, extra, free])
    pal_img = Image.new("P", (1, 1))
    pal_img.putpalette(pal.ravel().tolist() + [0] * (768 - 3 * len(pal)))
    out = im.convert("RGB").quantize(palette=pal_img, dither=Image.Dither.FLOYDSTEINBERG)
    idx = np.asarray(out).reshape(-1).copy()
    # the reserved colours keep their exact index, whatever the dithering did around them
    is_res = np.isin(key, reserved_keys)
    lookup = {int(k): i for i, k in enumerate(reserved_keys)}
    res_pos = np.nonzero(is_res)[0]
    idx[res_pos] = np.vectorize(lookup.__getitem__, otypes=[np.uint8])(key[res_pos])
    out = Image.fromarray(idx.reshape(a.shape[:2]), "P")
    out.putpalette(pal.ravel().tolist() + [0] * (768 - 3 * len(pal)))
    return out, reserved, int(legend.sum()) + len(marks)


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
        out, reserved, n_marks = shrink(im)
        if do_check:
            print(f"{f}: {len(reserved)} couleurs gardées telles quelles (dont {n_marks} de marques), "
                  f"{check(im, out, reserved)} pixel(s) changé(s)")
        out.save(p, optimize=True)
        after += os.path.getsize(p)
    print(f"{before / 1e6:.1f} Mo -> {after / 1e6:.1f} Mo")
