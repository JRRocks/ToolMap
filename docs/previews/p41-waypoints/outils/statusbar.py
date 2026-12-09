"""Status bar glyphs of the real captures as transparent PNG (for the previews' map screens).

The glyphs are taken from bibliotheque-ligne-menu.jpg, where the status bar lies on the flat petrol band: every pixel
is unmixed against that petrol (white glyphs, green battery), then written as white glyphs (dark backgrounds) and as
near-black glyphs (light backgrounds, as on the map of waypoint-fiche-menu.jpg).
"""
import sys
import numpy as np
from PIL import Image

S = 2.625
src, out_dir = sys.argv[1], sys.argv[2]
im = np.asarray(Image.open(src + 'bibliotheque-ligne-menu.jpg').convert('RGB')).astype(float)
h = int(round(24 * S))
strip = im[:h]
bg = np.median(strip[:, 450:700].reshape(-1, 3), axis=0)  # flat petrol between the left and right icons
white = np.array([255.0, 255.0, 255.0])
green = np.array([24.0, 204.0, 71.0])  # the battery's body, #18CC47 on the captures
# alpha against white: share of the way from the petrol to white (luminance based)
lum = lambda a: a @ np.array([0.299, 0.587, 0.114])
a_white = np.clip((lum(strip) - lum(bg)) / (lum(white) - lum(bg)), 0, 1)
# green pixels: the battery body; alpha along petrol -> green
d = strip - bg
g_dir = green - bg
a_green = np.clip((d @ g_dir) / (g_dir @ g_dir), 0, 1)
is_green = (strip[..., 1] - np.maximum(strip[..., 0], strip[..., 2]) > 40)
# every glyph keeps the alpha it has on the capture: the dim signal bars stay dim
def write(name, glyph):
    rgba = np.zeros((h, strip.shape[1], 4))
    rgba[..., :3] = glyph
    rgba[..., 3] = a_white * 255
    rgba[is_green, :3] = green
    rgba[is_green, 3] = np.maximum(a_green[is_green], 0.0) * 255
    Image.fromarray(np.clip(rgba, 0, 255).astype(np.uint8), 'RGBA').save(out_dir + name, optimize=True)
write('barre-etat-blanche.png', white)
write('barre-etat-noire.png', np.array([16.0, 16.0, 16.0]))
print('bg', bg, 'size', strip.shape)
