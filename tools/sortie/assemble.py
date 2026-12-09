"""Puts the renders of OutingSceneRenderTest together into the previews of docs/previews/p41-sortie/img/.

Usage: python3 tools/sortie/assemble.py <folder of the renders> <folder of the images>

The test renders the screens at 411 x 914 dp (xhdpi: 822 x 1828 px) with the real code. What a proposal adds inside
a panel, a dialog or a screen of today is rendered on its own and inserted here, the rest moving as the app would move
it:
- in a panel of the bar (images 11 and 17), the panel grows upwards: the top comes from a second render of the same
  screen with the panel raised by the height of the new row, so that the map around it is not moved;
- in the sharing screen (16, 21, 22) and the settings (9, 9c), the page grows downwards under the new block, as the
  whole page scrolls; only the « Inviter » button floats and stays where it is;
- in the detail of the recording chip (13) and the dialog « Enregistrer une trace » (18), the window grows; a popup or
  a dialog is a window of its own, rendered apart and put back where Android shows it.
A part comes with a transparent margin (its .room.json: the margin on the sides and above and below, in pixels), where
the outline and the « NOUVEAU » tag of its marks may go: the part is inserted without it, then the margin is laid over
what surrounds the part, so that the marks are whole.
Nothing here draws text: every word comes from the renders.
"""

import json
import os
import shutil
import sys

from PIL import Image, ImageDraw

DENSITY = 2  # xhdpi
W, H = 411 * DENSITY, 914 * DENSITY


def px(dp):
    return int(round(dp * DENSITY))


class Renders:
    def __init__(self, folder):
        self.folder = folder

    def image(self, name):
        return Image.open(os.path.join(self.folder, name + ".png")).convert("RGBA")

    def bounds(self, name):
        with open(os.path.join(self.folder, name + ".json")) as f:
            return json.load(f)

    def part(self, name):
        with open(os.path.join(self.folder, name + ".room.json")) as f:
            mx, my = json.load(f)
        return Part(self.image(name), mx, my)


class Part:
    """A part with its margin: content is what gets inserted, marks_on() lays the margin over the result."""

    def __init__(self, full, mx, my):
        self.mx, self.my = mx, my
        box = (mx, my, full.width - mx, full.height - my)
        self.content = full.crop(box)
        self.ring = full.copy()
        self.ring.paste((0, 0, 0, 0), box)

    def marks_on(self, image, x, y):
        """Lays the margin over image, the content of the part being at x, y."""
        left, top = x - self.mx, y - self.my
        crop = (max(0, -left), max(0, -top), self.ring.width, self.ring.height)
        image.alpha_composite(self.ring.crop(crop), (max(0, left), max(0, top)))


def page_background(image, y):
    """The colour of the page at the left edge of row y, to fill what a block leaves."""
    return image.getpixel((2, y))


def insert_down(page, block, y, gap_dp=12, floating=None, bottom_dp=24, corner_dp=16):
    """Inserts block under row y of a page with a gap, the rest of the page moving down above the gesture area of the
    phone; floating (the bounds of a floating button, its corners rounded by corner_dp) stays where it is. Returns the
    page and where the block is."""
    out = page.copy()
    gap = px(gap_dp)
    shift = block.height + gap
    limit = page.height - px(bottom_dp)
    below = page.crop((0, y, page.width, limit - shift))
    fill = Image.new("RGBA", (page.width, shift), page_background(page, y + 1))
    out.paste(fill, (0, y))
    out.paste(below, (0, y + shift))
    x = (page.width - block.width) // 2
    out.alpha_composite(block, (x, y + gap))
    if floating is not None:
        left, top, right, bottom = [int(round(v)) for v in floating]
        mask = Image.new("L", (right - left, bottom - top), 0)
        ImageDraw.Draw(mask).rounded_rectangle((0, 0, right - left - 1, bottom - top - 1), radius=px(corner_dp), fill=255)
        out.paste(page.crop((left, top, right, bottom)), (left, top), mask)
    return out, (x, y + gap)


def insert_row(page, block, y):
    """Inserts block at row y of a page without gap (rows of a settings list), the rest moving down."""
    return insert_down(page, block, y, gap_dp=0)


def grow_up(low, high, row, y, x_dp=12, last=False, width_dp=387, corner_dp=18, bottom_dp=8):
    """A panel anchored at the bottom grows by one row under row y: low is the screen as it is, high the same with the
    panel raised by the height of the row; the new row goes between. Returns the screen and where the row is.

    last: row y is the last of the panel. The new row then comes with the bottom of the panel under it (bottom_dp of
    padding, the rounded corners of ToolMap's extraLarge shape, corner_dp), which falls exactly on the bottom of the
    panel in low. And in high, the bottom of row y already lies in the rounded corners: over that height, the sides of
    the panel (its edge, its shadow and the map beyond) come from low, where the same rows of the screen are straight
    sides of the panel. One panel, rounded at the bottom only."""
    out = low.copy()
    h = row.height - (px(bottom_dp) if last else 0)
    out.paste(high.crop((0, 0, low.width, y - h)), (0, 0))
    if last:
        top = y - h - px(corner_dp)
        left, right = px(x_dp), px(x_dp + width_dp)
        for x0, x1 in ((left - px(8), left + px(6)), (right - px(6), right + px(8))):
            out.paste(low.crop((x0, top, x1, y - h)), (x0, top))
    out.alpha_composite(row, (px(x_dp), y - h))
    return out, (px(x_dp), y - h)


def split_insert(window, strip, y):
    """A window (popup, dialog) taller by strip under its row y; where the strip is narrower than the window, the
    window's own row y is stretched, so that its background and edges go on."""
    out = Image.new("RGBA", (window.width, window.height + strip.height), (0, 0, 0, 0))
    out.paste(window.crop((0, 0, window.width, y)), (0, 0))
    out.paste(window.crop((0, y, window.width, y + 1)).resize((window.width, strip.height)), (0, y))
    x = (window.width - strip.width) // 2
    out.alpha_composite(strip, (x, y))
    out.paste(window.crop((0, y, window.width, window.height)), (0, y + strip.height))
    return out, (x, y)


def dim(image, amount):
    shade = Image.new("RGBA", image.size, (0, 0, 0, int(round(255 * amount))))
    out = image.copy()
    out.alpha_composite(shade)
    return out


# The gesture handle as on the emulator, 108 x 3.8 dp: #636564 on a light screen, #ECEDEF on a dark one (GestureStrip).
HANDLE = (99, 101, 100, 255)
HANDLE_ON_DARK = (236, 237, 239, 255)


def gesture_band(width, height, colour):
    """The gesture area of the phone under a sheet: its colour and the handle, drawn 4 times larger then reduced, for
    edges as smooth as Android's."""
    k = 4
    band = Image.new("RGBA", (width * k, height * k), colour)
    cx, cy = width * k / 2, height * k / 2
    half_w, half_h = 54 * DENSITY * k, 1.9 * DENSITY * k
    light = (0.2126 * colour[0] + 0.7152 * colour[1] + 0.0722 * colour[2]) / 255 > 0.5
    handle = HANDLE if light else HANDLE_ON_DARK
    ImageDraw.Draw(band).rounded_rectangle((cx - half_w, cy - half_h, cx + half_w, cy + half_h), radius=half_h, fill=handle)
    return band.resize((width, height), Image.LANCZOS)


def bottom_corners(width, height, radius):
    """A mask of width x height, opaque but for the two bottom corners, rounded by radius, smooth as Compose draws them
    (4 times larger, then reduced)."""
    k = 4
    mask = Image.new("L", (width * k, height * k), 0)
    ImageDraw.Draw(mask).rounded_rectangle((0, -radius * k, width * k - 1, height * k - 1), radius=radius * k, fill=255)
    return mask.resize((width, height), Image.LANCZOS)


def sheet_on(screen, sheet, lift_dp=24, status=None):
    """A modal sheet (a dialog window: its scrim and the sheet at the bottom) over a screen, lifted above the gesture
    area of the phone, which takes the colour of the sheet and its handle. status: a render whose top 24 dp is the
    status bar as Android draws it over the scrim."""
    out = screen.copy()
    lift = px(lift_dp)
    out.alpha_composite(sheet.crop((0, lift, sheet.width, sheet.height)), (0, 0))
    colour = sheet.getpixel((sheet.width // 2, sheet.height - 2))
    out.paste(gesture_band(screen.width, lift, colour), (0, screen.height - lift))
    if status is not None:
        out.paste(status.crop((0, 0, screen.width, px(24))), (0, 0))
    return out


def save(image, folder, name):
    image.convert("RGB").save(os.path.join(folder, name + ".png"), optimize=True)


def main(src, dst):
    r = Renders(src)
    os.makedirs(dst, exist_ok=True)

    # Straight renders.
    for name in [
        "01-vers-actuel",
        "02-suivi-actuel",
        "03-demi-tour-A",
        "03-demi-tour-A-nuit",
        "03b-demi-tour-A-duree",
        "03b-demi-tour-A-duree-nuit",
        "04-demi-tour-B",
        "04-demi-tour-B-nuit",
        "05-demi-tour-C",
        "05-demi-tour-C-nuit",
        "05a-demi-tour-A-bientot",
        "05a-demi-tour-A-bientot-nuit",
        "05b-demi-tour-C-notification",
        "06-demi-tour-maintenant",
        "06-demi-tour-maintenant-nuit",
        "07-feuille-demi-tour",
        "07-feuille-demi-tour-nuit",
        "07b-feuille-sans-altitudes",
        "07c-zone-actuel",
        "07c-zone-actuel-nuit",
        "07d-zone-altitudes-A",
        "07d-zone-altitudes-A-nuit",
        "07e-zone-altitudes-B",
        "07e-zone-altitudes-B-nuit",
        "08-reglages-actuel",
        "09b-reperes-actuel",
        "10-position-actuel",
        "14-retour-pastille",
        "14a-detour-saute",
        "14b-detour-suivi",
        "15-partage-actuel",
        "19-confier-feuille",
        "20-confier-feuille-suite",
        "21b-ma-sortie-feuille",
        "21b-ma-sortie-feuille-nuit",
        "22b-veilleur-notification",
        "23-alarme-plein-ecran",
        "23-alarme-plein-ecran-nuit",
        "24-alarme-notification",
        "25-que-faire",
    ]:
        save(r.image(name), dst, name)

    # 1b and 1c: the start sheet of « Aller vers » over the map; in 1c the sheet grows upwards by the line of the way
    # back, put under the figures.
    status = r.image("01-statut")
    save(
        sheet_on(r.image("01b-depart-actuel-carte"), r.image("01b-depart-actuel-feuille"), status=status),
        dst,
        "01b-depart-actuel",
    )
    sheet = r.image("01c-depart-propose-feuille")
    band = r.part("01c-bande")
    y = int(round(r.bounds("01c-depart-propose-feuille")["chiffres"][3]))
    h = band.content.height
    grown = Image.new("RGBA", sheet.size, sheet.getpixel((2, 2)))
    grown.paste(sheet.crop((0, h, sheet.width, y)), (0, 0))
    grown.paste(sheet.crop((0, y, sheet.width, y + 1)).resize((sheet.width, h)), (0, y - h))
    x = (sheet.width - band.content.width) // 2
    grown.alpha_composite(band.content, (x, y - h))
    grown.paste(sheet.crop((0, y, sheet.width, sheet.height)), (0, y))
    shot = sheet_on(r.image("01c-depart-propose-carte"), grown, status=status)
    band.marks_on(shot, x, y - h - px(24))
    save(shot, dst, "01c-depart-propose")

    # 1d: what ToolMap shows by default (question 14, B): the sheet of 1b at your pace, without the line of 1c.
    for suffix in ["", "-nuit"]:
        name = "01d-depart-office" + suffix
        save(sheet_on(r.image(name + "-carte"), r.image(name + "-feuille"), status=r.image("01-statut" + suffix)), dst,
             name)

    # 9: two rows more in « Alertes », between « Écart toléré » and « Vibration ».
    rows = r.part("09-lignes")
    y = int(round(r.bounds("08-reglages-actuel")["vibration"][1]))
    page, (x, y) = insert_row(r.image("08-reglages-actuel"), rows.content, y)
    rows.marks_on(page, x, y)
    save(page, dst, "09-reglages-propose")

    # 9a: as it comes (question 14, B): « Heure de demi-tour » only, off; « Rentrer avant » shows once it is on (9).
    row = r.part("09a-ligne")
    y = int(round(r.bounds("08-reglages-actuel")["vibration"][1]))
    page, (x, y) = insert_row(r.image("08-reglages-actuel"), row.content, y)
    row.marks_on(page, x, y)
    save(page, dst, "09a-reglages-coupee")

    # 9c: « Allure de marche » under « Profil » in « Repères ▸ Aller vers un point ».
    row = r.part("09b-ligne")
    y = int(round(r.bounds("09b-reperes-actuel")["profil"][3]))
    page, (x, y) = insert_row(r.image("09b-reperes-actuel"), row.content, y)
    row.marks_on(page, x, y)
    save(page, dst, "09c-reperes-propose")

    # 11 and 17: one row more in the Position menu.
    for low, high, part, key, name, last in [
        ("10-position-actuel", "11-position-haut", "11-ligne", "enregistreur", "11-position-propose", False),
        ("17-position-actuel", "17-position-haut", "17-ligne", "partage", "17-confier-entree-B", True),
    ]:
        row = r.part(part)
        y = int(round(r.bounds(low)[key][3]))
        screen, (x, y) = grow_up(r.image(low), r.image(high), row.content, y, last=last)
        row.marks_on(screen, x, y)
        save(screen, dst, name)

    # 21a: the Position menu during the outing (question 7, B): « Ma sortie », the row of 17 once the outing is
    # entrusted, as its last row; then « Revenir par le même chemin » under « Enregistreur de trace » (question 5, A),
    # the rows above it raised by both rows (21a-position-haut2). The last row stays where the first step put it.
    for suffix in ["", "-nuit"]:
        low = "21a-position" + suffix
        last = r.part("21a-sortie" + suffix)
        y = int(round(r.bounds(low)["partage"][3]))
        screen, (x1, y1) = grow_up(r.image(low), r.image("21a-position-haut" + suffix), last.content, y, last=True)
        row = r.part("21a-revenir" + suffix)
        y = int(round(r.bounds(low)["enregistreur"][3])) - (last.content.height - px(8))
        screen, (x2, y2) = grow_up(screen, r.image("21a-position-haut2" + suffix), row.content, y)
        last.marks_on(screen, x1, y1)
        row.marks_on(screen, x2, y2)
        save(screen, dst, "21a-ma-sortie-menu" + suffix)

    # 21c, the other way of question 16: the menu stops 8 dp under the pill and scrolls. The test draws the panel at
    # that height with the rows of today at its top; the two rows of 21a go in as there, the rows under « Enregistreur
    # de trace » moving down, and what goes past the bottom of the panel is cut, inside its rounded corners (18 dp).
    for suffix in ["", "-nuit"]:
        name = "21c-position" + suffix
        b = r.bounds(name)
        screen = r.image(name)
        left, top, right, bottom = [int(round(v)) for v in b["panneau"]]
        back = r.part("21a-revenir" + suffix)
        mine = r.part("21c-sortie" + suffix)
        y_rec = int(round(b["enregistreur"][3]))
        y_share = int(round(b["partage"][3]))
        colour = screen.getpixel(((left + right) // 2, bottom - px(24)))  # the panel, empty under its rows
        rows = y_share - y_rec
        column = Image.new("RGBA", (right - left, back.content.height + rows + mine.content.height + px(8)), colour)
        column.alpha_composite(back.content, (0, 0))
        column.paste(screen.crop((left, y_rec, right, y_share)), (0, back.content.height))
        y_mine = back.content.height + rows
        column.alpha_composite(mine.content, (0, y_mine))
        h = bottom - y_rec
        assert column.height > h, "the menu of 21c should overflow its panel"
        screen.paste(column.crop((0, 0, column.width, h)), (left, y_rec), bottom_corners(column.width, h, px(18)))
        back.marks_on(screen, left, y_rec)
        mine.marks_on(screen, left, y_rec + y_mine)
        save(screen, dst, "21c-menu-sous-pastille" + suffix)

    # 12 and 13: the detail of the recording chip, a popup put back where Android shows it.
    base = r.image("12-carte")
    detail = r.image("12-detail")
    info = r.bounds("12-detail")
    x0, y0 = [int(round(v)) for v in info["screen"]]
    shot = base.copy()
    shot.alpha_composite(detail, (x0, y0))
    save(shot, dst, "12-enregistrement-actuel")
    button = r.part("13-bouton")
    grown, (x, y) = split_insert(detail, button.content, int(round(info["stop"][3])))
    shot = base.copy()
    shot.alpha_composite(grown, (x0, y0))
    button.marks_on(shot, x0 + x, y0 + y)
    save(shot, dst, "13-enregistrement-propose")

    # 16, 21, 22: a block under « Envoyer une alerte au groupe », the page moving down, « Inviter » floating.
    for screen, part, name in [
        ("15-partage-actuel", "16-bloc", "16-confier-entree-A"),
        ("21-ecran", "21-carte", "21-randonneur-pendant"),
        ("21-ecran-nuit", "21-carte-nuit", "21-randonneur-pendant-nuit"),
        ("22-ecran", "22-carte", "22-veilleur-reception"),
        ("22-ecran-nuit", "22-carte-nuit", "22-veilleur-reception-nuit"),
    ]:
        b = r.bounds(screen)
        block = r.part(part)
        page, (x, y) = insert_down(r.image(screen), block.content, int(round(b["alerte"][3])), floating=b["inviter"])
        block.marks_on(page, x, y)
        save(page, dst, name)

    # 18: the dialog, 320 dp wide, centred over the Position menu dimmed by Android.
    back = dim(r.image("18-fond"), 0.6)
    dialog = r.image("18-dialogue")
    row = r.part("18-ligne")
    y = int(round(r.bounds("18-dialogue")["precision"][1])) - px(16)
    dialog, (x, y) = split_insert(dialog, row.content, y)
    x0, y0 = (W - dialog.width) // 2, (H - dialog.height) // 2
    back.alpha_composite(dialog, (x0, y0))
    row.marks_on(back, x0 + x, y0 + y)
    save(back, dst, "18-confier-entree-C")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
