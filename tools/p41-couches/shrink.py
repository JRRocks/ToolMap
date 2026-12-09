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
3. the other pixels get a palette of their own (median cut, then k-means until fewer than 8 pixels change), with
   N_OUTLIER slots left aside, and the image is dithered with it (Floyd-Steinberg; the reserved pixels keep their
   colour). The result is compared with the render as the eye sees them: both blurred (Gaussian, BLUR px), in CIE
   Lab, mean difference over blocks of BLOCK x BLOCK pixels. In each of the worst blocks beyond OUTLIER_DE (PER_ROUND
   per round at most, at least 3 blocks apart), the group of close colours (cells of CELL in Lab) that makes most of
   the difference enters the palette as its mean colour (the next group if the palette has it within SAME_DE); then the
   image is dithered again, until no block is beyond OUTLIER_DE, no new colour comes or N_OUTLIER colours have entered
   (a tint that the palette lacked: the light blue-green of a torrent on the map, an icon);
4. when slots are left, the palette of the other pixels is made again with all of them, and kept if its worst block
   stays within OUTLIER_DE or within the worst block of step 3;
5. the blocks still beyond OUTLIER_DE (the dithering carried an error across an edge: stray dark green pixels on a
   dark bar, next to the map) and their neighbours: their pixels go to the nearest colour of the palette, without
   dithering, in each block where that brings it closer to the render; kept if the worst block gets better.
A figure with few colours is saved as it is, as a palette without loss.
A PNG already reduced (a palette) is left untouched: after rendering only some figures, the folder can be reduced again
and only the new renders change (a second pass would re-encode the others, same pixels but other bytes).
Everything is deterministic: Pillow's median cut, k-means and blur, numpy elementwise operations, integer sums,
no randomness.

    python3 -I tools/p41-couches/shrink.py <folder of PNG> [--check]

--check: prints, for each PNG, the reserved colours (marks included) and how many of their pixels changed colour
(0 for each reserved colour), the colours added for blocks (step 3) and the worst block's mean difference.
"""
import os, sys
import numpy as np
from PIL import Image, ImageFilter

MIN_FLAT = 150  # pixels of a colour inside flat areas for it to be kept exactly (a 20-px swatch has ~ 300)
MAX_RESERVED = 112  # flat colours at most (with the legend, the marks and the colours of step 3, room is left)
KMEANS = 8  # k-means after the median cut, until fewer than 8 pixels change: without it, small saturated areas lost
#             their hue (the IGN Pentes thumbnail turned brown, the red disc of the position dark violet)
KMEANS_PROBE = 2000  # the same, stopped earlier, for the first palette that only finds the marks
MIN_MARK = 12  # pixels of one exact colour for it to count as a mark (the hatching of a 13-px swatch has ~ 60)
MARK_DE = 3.0  # CIE76 distance to the nearest colour of the palette beyond which a mark is kept exactly (2.3: just seen)
MAX_MARKS = 32
# the colours of the legends and lines of the previews (pages_core, make_pages), as they are and under the scrim of a
# sheet (rgba(0,0,0,.32)): kept exactly whenever an image has at least MIN_MARK pixels of one of them, whatever the
# palette would do (an edge, or the ground between two hatch lines, is a thin strip, never a flat area)
LEGEND = (
    # network, palette A: fills, edges (the fill under rgba(0,0,0,.16)), hatching of « aucun »; the same under the scrim
    0xBDD9FA, 0xD6EAFC, 0xEBF5FE, 0xFCEBEB, 0x9EB6D1, 0xB3C4D3, 0xC5CDD5, 0xD3C5C5, 0xEA6161,
    0x8093A9, 0x919EAA, 0x9FA6AC, 0xAA9F9F, 0x6B7B8D, 0x79848F, 0x9E4242,
    # palette B: fills and edges; palette C: edge of the white swatches, hatching of « faible »
    0xB3E0B5, 0xEDEFA0, 0xFFD39A, 0xF7A6A4, 0x96BC98, 0xC7C886, 0xD6B181, 0xCF8B89, 0xD6D6D6, 0xFC9D26,
    # quiet zones: « en vigueur » dots, edge, ground (on the pill #FAFAF8, on white); « autre saison » dashes, edge of
    # its zones; « règle » hatching and edge, ground (on the pill, on white); the same under the scrim
    0x43A047, 0x2E7D32, 0xDCEBDB, 0xE1F0E1, 0x6B7478, 0x5F686C, 0x8E24AA, 0xF2EBF2, 0xF3EBF3, 0xF7F0F9, 0xF7EFF9,
    0x2D6C30, 0x1F5422, 0x959F94, 0x484E51, 0x601873, 0xA49FA4,
    # lines: end « B » and recording, zone to avoid, route of the editor
    0xE53935, 0xD32F2F, 0xFF6F00)
BLUR = 1.2  # Gaussian blur (px) of both images before they are compared: what the eye does with the dithering
BLOCK = 6  # side (px) of the blocks over which the difference is averaged
OUTLIER_DE = 6.0  # a block whose mean difference (CIE76) is beyond this gets a colour of its own
N_OUTLIER = 32  # colours added that way at most: slots left aside from the palette of the other pixels
PER_ROUND = 8  # blocks handled per round of dithering, the worst first
CELL = 5.0  # side, in CIE Lab, of the groups of close colours among which a block's colour is chosen
SAME_DE = 2.0  # a colour this close to one of the palette is not added again
SCALE = 1024  # the differences are summed as integers (1/1024): the same sums on any machine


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
    """Returns (palette image, reserved colours as an (n, 3) array, how many of them are marks, how many colours were
    added for blocks, the worst block's mean difference)."""
    a = np.asarray(im.convert("RGB"))
    flat = a.reshape(-1, 3)
    key = (flat[:, 0].astype(np.uint32) << 16) | (flat[:, 1].astype(np.uint32) << 8) | flat[:, 2]
    uniq, inv, counts = np.unique(key, return_inverse=True, return_counts=True)
    if len(uniq) <= 256:  # nothing to lose
        pal = rgb_of(uniq)
        out = Image.fromarray(inv.reshape(a.shape[:2]).astype(np.uint8), "P")
        out.putpalette(pal.ravel().tolist() + [0] * (768 - 3 * len(pal)))
        return out, pal, 0, 0, 0.0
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
    # 3. the other pixels' palette, N_OUTLIER slots aside; then the blocks that the dithering moves too far, as the
    # eye sees them, get the colour that they lack
    free = free_palette(flat, key, reserved_keys, 256 - len(reserved_keys) - N_OUTLIER, KMEANS)
    seen0 = seen(im)
    extra = np.zeros((0, 3), np.uint8)
    while True:
        out = dither(im, np.concatenate([reserved, extra, free]), key, reserved_keys)
        diff, sums = block_difference(seen0, out)
        if len(extra) >= N_OUTLIER:
            break
        new = lacking(a, diff, sums, np.concatenate([reserved, extra, free]), N_OUTLIER - len(extra))
        if not len(new):
            break
        extra = np.concatenate([extra, new])
    # 4. the slots left: the other pixels' palette with all of them, if it keeps the blocks as close
    if len(extra) < N_OUTLIER:
        full = free_palette(flat, key, reserved_keys, 256 - len(reserved_keys) - len(extra), KMEANS)
        out2 = dither(im, np.concatenate([reserved, extra, full]), key, reserved_keys)
        sums2 = block_difference(seen0, out2)[1]
        if sums2.max() <= max(sums.max(), OUTLIER_DE * SCALE * BLOCK * BLOCK):
            out, sums = out2, sums2
    # 5. the blocks still beyond OUTLIER_DE (the dithering carried an error across an edge) and their neighbours:
    # their pixels mapped to the nearest colour, without dithering, in each block where that brings it closer
    limit = OUTLIER_DE * SCALE * BLOCK * BLOCK
    if sums.max() > limit:
        pal = np.asarray(out.getpalette()[:768], np.uint8).reshape(-1, 3)
        dithered = np.asarray(out)
        plain = np.asarray(dither(im, pal, key, reserved_keys, Image.Dither.NONE))
        near = np.zeros(sums.shape, bool)
        for by, bx in np.argwhere(sums > limit):
            near[max(by - 1, 0):by + 2, max(bx - 1, 0):bx + 2] = True
        tried = block_difference(seen0, as_palette(np.where(pixels_of(near, plain.shape), plain, dithered), pal))[1]
        out3 = as_palette(np.where(pixels_of(near & (tried < sums), plain.shape), plain, dithered), pal)
        sums3 = block_difference(seen0, out3)[1]
        if sums3.max() < sums.max():
            out, sums = out3, sums3
    return out, reserved, int(legend.sum()) + len(marks), len(extra), sums.max() / (SCALE * BLOCK * BLOCK)


def dither(im, pal, key, reserved_keys, how=Image.Dither.FLOYDSTEINBERG):
    """im (RGB) dithered with the palette pal (Floyd-Steinberg; how=NONE: each pixel to the nearest colour), whose
    first colours are reserved_keys: the pixels of a reserved colour keep its exact index, whatever the dithering did
    around them."""
    pal_img = Image.new("P", (1, 1))
    pal_img.putpalette(pal.ravel().tolist() + [0] * (768 - 3 * len(pal)))
    idx = np.asarray(im.quantize(palette=pal_img, dither=how)).reshape(-1).copy()
    order = np.argsort(reserved_keys, kind="stable")
    pos = np.nonzero(np.isin(key, reserved_keys))[0]
    idx[pos] = order[np.searchsorted(reserved_keys[order], key[pos])].astype(np.uint8)
    out = Image.fromarray(idx.reshape(im.size[1], im.size[0]), "P")
    out.putpalette(pal.ravel().tolist() + [0] * (768 - 3 * len(pal)))
    return out


def as_palette(idx, pal):
    """A palette image of the indices idx (h, w) and the palette pal (256, 3)."""
    out = Image.fromarray(idx.astype(np.uint8), "P")
    out.putpalette(pal.ravel().tolist())
    return out


def pixels_of(blocks, shape):
    """The pixels (a mask of the given shape) of the blocks of BLOCK x BLOCK pixels set in blocks."""
    mask = np.zeros(shape, bool)
    hb, wb = blocks.shape
    mask[:hb * BLOCK, :wb * BLOCK] = np.repeat(np.repeat(blocks, BLOCK, 0), BLOCK, 1)
    return mask


def seen(im):
    """The image as the eye sees it: blurred (Gaussian, BLUR px), in CIE Lab, as an (h, w, 3) array."""
    a = np.asarray(im.convert("RGB").filter(ImageFilter.GaussianBlur(BLUR)), np.float64)
    return lab(a.reshape(-1, 3)).reshape(a.shape)


def block_difference(seen0, im):
    """The difference (CIE76, in 1/SCALE, integers) between seen0 and the image as the eye sees it, per pixel, and its
    sum over each block of BLOCK x BLOCK pixels."""
    d = seen0 - seen(im)
    diff = np.round(np.sqrt((d * d).sum(-1)) * SCALE).astype(np.int64)
    h, w = diff.shape
    hb, wb = h // BLOCK, w // BLOCK
    return diff, diff[:hb * BLOCK, :wb * BLOCK].reshape(hb, BLOCK, wb, BLOCK).sum((1, 3))


def lacking(a, diff, sums, pal, room):
    """The colours that the worst blocks beyond OUTLIER_DE lack: in each (PER_ROUND at most, at least 3 blocks apart),
    the mean colour of the group of close colours of the render (cells of CELL in Lab) that makes most of the
    difference; when the palette (or an earlier block of the round) has it within SAME_DE, the next group."""
    limit = OUTLIER_DE * SCALE * BLOCK * BLOCK
    wb = sums.shape[1]
    have = lab(pal)
    new, taken = [], []
    for j in np.argsort(-sums, axis=None, kind="stable"):
        if sums.flat[j] <= limit or len(new) >= min(PER_ROUND, room):
            break
        by, bx = divmod(int(j), wb)
        if any(abs(by - y) < 3 and abs(bx - x) < 3 for y, x in taken):
            continue
        taken.append((by, bx))
        ys, xs = slice(by * BLOCK, (by + 1) * BLOCK), slice(bx * BLOCK, (bx + 1) * BLOCK)
        px = a[ys, xs].reshape(-1, 3)
        cell = np.unique(np.floor(lab(px) / CELL).astype(np.int64), axis=0, return_inverse=True)[1].reshape(-1)
        weight = np.bincount(cell, weights=diff[ys, xs].reshape(-1))
        for g in np.argsort(-weight, kind="stable"):  # the group that makes most of the difference, else the next
            if weight[g] <= 0:
                break
            group = px[cell == g].astype(np.int64)
            c = ((group.sum(0) + len(group) // 2) // len(group)).astype(np.uint8)
            cl = lab(c[None])
            if distance_to(cl, have)[0] >= SAME_DE:
                new.append(c)
                have = np.concatenate([have, cl])
                break
    return np.array(new, np.uint8).reshape(-1, 3)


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
        out, reserved, n_marks, n_added, worst = shrink(im)
        if do_check:
            print(f"{f}: {len(reserved)} couleurs gardées telles quelles (dont {n_marks} de marques), "
                  f"{check(im, out, reserved)} pixel(s) changé(s) ; {n_added} couleur(s) ajoutée(s) pour des blocs, "
                  f"pire bloc {worst:.1f}")
        out.save(p, optimize=True)
        after += os.path.getsize(p)
    print(f"{before / 1e6:.1f} Mo -> {after / 1e6:.1f} Mo")
