"""Status bar glyphs of the two fiche captures as transparent PNG, for the proposed fiche screens.

waypoint-fiche-menu.jpg (6:07, location in use, black glyphs) and waypoint-fiche-sombre.jpg (6:19, white glyphs) show
the same map under the same scrim. The bar's background is estimated per column from the rows above and under the
glyphs (rows 1-8 and 55-62 hold none), then each pixel is unmixed: black or white glyph over that background, the
battery's body green over it. Only pixels near a glyph's core keep an alpha (the map's grain would leave specks).
"""
import sys
import numpy as np
from PIL import Image, ImageFilter

src, out = sys.argv[1], sys.argv[2]
H = 63  # 24 dp at 2.625 px/dp
GREEN = np.array([24.0, 204.0, 71.0])  # the battery's body, #18CC47 on the captures
lum = lambda a: a @ np.array([0.299, 0.587, 0.114])


def background(strip):
    top = np.median(strip[1:9], axis=0)
    bot = np.median(strip[55:63], axis=0)
    # a smooth background: each band averaged over 15 columns
    k = np.ones(15) / 15
    sm = lambda b: np.stack([np.convolve(np.pad(b[:, c], 7, mode='edge'), k, 'valid') for c in range(3)], axis=1)
    top, bot = sm(top), sm(bot)
    t = ((np.arange(H) - 4.5) / (59 - 4.5)).clip(0, 1)[:, None, None]
    return top[None] * (1 - t) + bot[None] * t


def make(name, glyph, ranges, outname):
    im = np.asarray(Image.open(src + name).convert('RGB')).astype(float)[:H]
    B = background(im)
    lf, lb = lum(im), lum(B)
    if glyph == 0:
        a = (1 - lf / lb)
    else:
        a = (lf - lb) / (255 - lb)
    a = a.clip(0, 1)
    # the battery: green body, #18CC47 on every capture
    green = GREEN
    isg = (im[..., 1] - np.maximum(im[..., 0], im[..., 2])) > 30
    gd = green[None, None] - B
    ag = (((im - B) * gd).sum(-1) / (gd * gd).sum(-1)).clip(0, 1)
    # keep only the glyphs: their cores (alpha > 0.45) grown by 3 px, inside the given column ranges, rows 6-57
    core = (a > 0.45) | (isg & (ag > 0.45))
    zone = np.zeros_like(core)
    for x0, x1 in ranges:
        zone[6:58, x0:x1] = True
    core &= zone
    grown = np.asarray(Image.fromarray((core * 255).astype(np.uint8)).filter(ImageFilter.MaxFilter(7))) > 0
    grown &= zone
    rgba = np.zeros((H, im.shape[1], 4))
    rgba[..., :3] = glyph
    rgba[..., 3] = np.where(grown, a, 0) * 255
    g = grown & isg
    rgba[g, :3] = green
    rgba[g, 3] = ag[g] * 255
    Image.fromarray(np.clip(rgba, 0, 255).round().astype(np.uint8), 'RGBA').save(out + outname, optimize=True)
    # check: the glyphs over the estimated background, against the capture
    comp = B * (1 - rgba[..., 3:] / 255) + rgba[..., :3] * (rgba[..., 3:] / 255)
    err = np.abs(lum(comp) - lf)
    print(outname, 'max err in glyph zone', err[zone].max().round(1), 'mean', err[zone].mean().round(2))
    return rgba


rgba = make('waypoint-fiche-menu.jpg', 0, [(4, 205), (740, 1012)], 'barre-etat-fiche.png')
# the same bar in white glyphs, for the black screens opened from the fiche (camera, viewer): Android draws light icons
# over a dark background; the battery keeps its green
white = rgba.copy()
notgreen = ~(white[..., :3] == GREEN).all(-1)
white[notgreen, :3] = 255
Image.fromarray(np.clip(white, 0, 255).round().astype(np.uint8), 'RGBA').save(out + 'barre-etat-fiche-blanche.png', optimize=True)
make('waypoint-fiche-sombre.jpg', 255, [(36, 300), (740, 1012)], 'barre-etat-fiche-sombre.png')
