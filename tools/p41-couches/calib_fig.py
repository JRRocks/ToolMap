"""Images of the calibration figure (Cervières): ARCEP « no network », computed « aucun », agreement map.
Each image is 720 x 760 px (360 x 380 CSS px at scale 2), relief in grey, outside of the analysed area veiled."""
import json, sys, os
import numpy as np
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from reseau2 import classify
D = sys.argv[1]
hs = np.load(os.path.join(D, "hs.npy"))
A = np.load(os.path.join(D, "A.npy"))
NN = np.load(os.path.join(D, "NN.npy"))
tous = np.load(os.path.join(D, "tous.npy"))
cal = json.load(open(os.path.join(D, "calib.json")))
W, H = 720, 760


def up(a, nearest=True):
    im = Image.fromarray(a.astype(np.uint8) * (255 if a.dtype == bool else 1))
    return np.asarray(im.resize((W, H), Image.NEAREST if nearest else Image.BILINEAR))


base = up((150 + 105 * hs).astype(np.uint8), nearest=False).astype(np.float64)
inA = up(A) > 127
yy, xx = np.mgrid[0:H, 0:W]
hatch = ((xx + yy) % 11) < 3


def compose(layers):
    rgb = np.stack([base] * 3, axis=-1)
    for mask, color, alpha, hatched in layers:
        m = mask & inA
        a = np.where(hatched & ~hatch, alpha * 0.25, alpha)
        for c in range(3):
            rgb[..., c] = np.where(m, rgb[..., c] * (1 - a) + color[c] * a, rgb[..., c])
    veil = ~inA
    rgb[veil] = rgb[veil] * 0.45 + 255 * 0.55
    return Image.fromarray(np.clip(rgb, 0, 255).astype(np.uint8))


red, orange, blue = (211, 47, 47), (239, 108, 0), (30, 136, 229)
arcep = up(NN) > 127
model = up(classify(tous) == 0) > 127
compose([(arcep, red, 0.85, True)]).save(os.path.join(D, "calage-arcep.png"), optimize=True)
compose([(model, red, 0.85, True)]).save(os.path.join(D, "calage-calcul.png"), optimize=True)
compose([(arcep & model, red, 0.8, False), (arcep & ~model, orange, 0.8, True), (model & ~arcep, blue, 0.8, True)]).save(os.path.join(D, "calage-accord.png"), optimize=True)
print("ok", cal["tous_default"])
