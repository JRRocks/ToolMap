"""bibliotheque-ligne-menu.jpg without its menu, at the capture's own resolution (1080 x 2400).

The rows of the list are exactly 150 px apart on the capture, so a row copied from another one by a whole number of rows
keeps its line on the very same pixels. Rows 0 to 5: right of x 250 dp, row 8 (eye and menu dot of a row, its line,
the card's edge); x 200 to 250 dp (the edge of the menu's shadow), white, with the row's own line carried over sideways
from x 100 to 150 dp. Rows 6 and 7: bibliotheque-dossier-menu.jpg, the same rows without a menu over them.
"""
import sys
import numpy as np
from PIL import Image

src, out = sys.argv[1], sys.argv[2]
bl = np.asarray(Image.open(src + 'bibliotheque-ligne-menu.jpg').convert('RGB')).copy()
bd = np.asarray(Image.open(src + 'bibliotheque-dossier-menu.jpg').convert('RGB'))
P0, R = 641, 150  # the line on top of row 0 (244.38 dp), a row
X200, X250, SHIFT = 525, 657, 263  # x 200 and 250 dp; the sideways copy takes x 262-394 (100-150 dp)
res = bl.copy()
for k in range(6):
    y0, y1 = P0 + k * R - 6, P0 + (k + 1) * R - 6
    s0 = P0 + 8 * R - 6
    res[y0:y1, X250:] = bl[s0:s0 + (y1 - y0), X250:]
    res[y0:y1, X200:X250] = 255
    res[y0:y0 + 12, X200:X250] = bl[y0:y0 + 12, X200 - SHIFT:X250 - SHIFT]
y0, y1 = P0 + 6 * R - 6, P0 + 8 * R - 6
res[y0:y1] = bd[y0:y1]
Image.fromarray(res).save(out, quality=95, subsampling=0, optimize=True)  # JPEG, as the captures
print('saved', out)
