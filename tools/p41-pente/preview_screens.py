#!/usr/bin/env python3
"""Screens of the P41.1 / P41.2 previews (docs/previews/p41-pente-zone/), fifteenth version (after the user's answers
of 2026-12-09 and 2026-12-12, every question answered: the choices made are tagged « Retenu », the others « Non
retenu »; every slope in degrees).

Every phone is 411 x 914 dp, the size of the captures of the app (docs/previews/p41-captures: 1080 x 2400 px at 420
dpi). The map, the three pills, the centre ring, + − ⇄ and the bottom bar are the real ones: the backgrounds are the
captures of « Rando Hiver » (zoom 14, 11 and 10, dark theme), recomputed by real_maps.py the way the app would draw
them, on free maps only (no image shows the IGN SCAN 25 Touristique since 2026-12-09: SnowBase Map, IGN Pentes, the
traces and pistes, OpenStreetMap as the favourite's base map); where the app lifts the bottom bar above a panel, the
bar and + − ⇄ are cut out of the capture with their own opacity. The catalogue, the quick menu and the favourite once changed start from their captures. What is new is
drawn in HTML with the sizes and colours measured on the captures; « calibrate » draws three real screens the same
way, to lay them over the captures.

    python3 real_maps.py ../../docs/previews/p41-pente-zone/ecrans/img        # backgrounds and pieces (≈ 1 min)
    python3 preview_screens.py write                                          # ecrans/*.html, index.html
    node capture.js ../../docs/previews/p41-pente-zone/ecrans ../../docs/previews/p41-pente-zone
    python3 preview_screens.py pack [name.png …]                              # PNG: 256 colours, UI colours exact
    python3 preview_screens.py check                                          # cross-references, tags, degrees
    python3 preview_screens.py calibrate                                      # ecrans/_calib-*.html
    node capture.js ../../docs/previews/p41-pente-zone/ecrans <dir> --phone 2.625
    python3 preview_screens.py compare <dir>                                  # capture | mean | replica
"""
import html
import json
import math
import os
import re
import subprocess
import sys

from PIL import Image

from md_icons import ICONS

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
OUT = os.path.join(ROOT, "docs", "previews", "p41-pente-zone")
SCREENS = os.path.join(OUT, "ecrans")
IMG = os.path.join(SCREENS, "img")
# the commit of the layers session (p41-couches) that these previews follow: real_maps.COUCHES
COUCHES = "5fefe49"  # the layers session's last commit on 2026-12-12 (real_maps.COUCHES)


def couches_images():
    """The images of the layers session (docs/previews/p41-couches/img at COUCHES), which a text may name as theirs."""
    run = subprocess.run(["git", "-C", ROOT, "ls-tree", "--name-only", f"{COUCHES}:docs/previews/p41-couches/img"],
                         capture_output=True, text=True)
    return {n[:-4] for n in run.stdout.split() if n.endswith(".png")} if run.returncode == 0 else set()

NB = " "  # non-breaking space, as in the app's strings (« 30 % », « 1550 m »)
AP = "’"  # never used: the app writes a straight apostrophe
Q = "'"
DP = 2.625  # px per dp on the captures

# Theme of the app (ui/theme/Theme.kt) and colours measured on the captures.
PET, TQ, PILL, BROWN = "#163A4A", "#14918C", "#7FD6D1", "#9A5B1E"
# Colour sets of the risk layer (slope_proto.PALETTES), level 1 to 5.
SETS = {
    "A": ["#CCFF66", "#FFFF00", "#FF9900", "#FF0000", "#FF0000"],
    "B": ["#FFECA0", "#FFCE40", "#FF8800", "#D62418", "#601050"],
    "C": ["#F9D2D2", "#F4B3B3", "#EE8B8B", "#E76262", "#E13A3A"],
}
# The classes of IGN Pentes, in degrees as every slope of the conditions and of the layers (question 2, answer B).
IGN_LEGEND = [("30-35°", "#FAE128"), ("35-40°", "#F0A523"), ("40-45°", "#CD2323"), ("45°{NB}et{NB}+", "#A02878")]
# The real pills of the capture (px): left, top, right, bottom.
PILL_BOXES = [(32, 31, 429, 116), (32, 132, 505, 216), (32, 232, 379, 316)]


def icon(name, size=24, color="currentColor"):
    return (f'<svg width="{size}" height="{size}" viewBox="0 0 24 24" fill="{color}" aria-hidden="true">'
            f'<path d="{ICONS[name]}"/></svg>')


def esc(text):
    return html.escape(text, quote=False)


TIE = re.compile(r"(?<![\w-])[^\W_]+(?:-[^\W_]+)+(?![\w-])|\d+(?:,\d+)?(?:[-–]\d+(?:,\d+)?)+")


def tie_part(text):
    """The rules of tie() for one piece of text between two tags: a no-break space before « : », « ; », « ? » and
    « ! », so that none starts a line; « SCAN 25 » and a multiplication (« × 0,40 », « 411 × 914 ») kept on one
    line; then each word cut by hyphens (the name of an image, « 15-calques-A », or of a capture,
    « rando-hiver-z14-mode-nuit », a date, « 2026-12-09 », a compound word, « au-dessus ») and each range of numbers
    (« 58-70 % », « 30–35° ») wrapped in a span that does not wrap (.tie)."""
    text = re.sub(r" ([:;?!])", NB + r"\1", text)
    text = re.sub(r"\bSCAN 25\b", "SCAN" + NB + "25", text)
    text = re.sub(r"(\d) ×", r"\1" + NB + "×", text)
    text = re.sub(r"× (?=[\d(])", "×" + NB, text)
    return TIE.sub(lambda m: f'<span class="tie">{m.group(0)}</span>', text)


def tie(text):
    """French typography of the captions and titles (HTML): a no-break space inside « » and between a number and its
    unit, so that no guillemet nor unit ends or starts a line alone, a short quotation (16 characters or less,
    « DD ▾ ») kept on one line, a spaced en dash never at the start of a line (« Chamonix – Zermatt » : a no-break
    space before it); a range of numbers (« 58-70 % », « 30-35° ») and the name of an image (« 15-calques-A ») never
    cut at a hyphen: wrapped in a span that does not wrap (.tie, round 8, point 1), as the name of a capture, a date
    and « SCAN 25 » (round 11, point 4), with the other rules of tie_part(). Not a no-break hyphen U+2011: the
    Roboto of the pages has no glyph for it, Chromium draws it in another font (Liberation Sans here, 4.50 px wide
    instead of 3.73), and a name copied from a caption would not be the name of the file. Not for the texts of the
    phone, which are the app's."""
    text = re.sub(r"« ", "«" + NB, text)
    text = re.sub(r" »", NB + "»", text)
    text = re.sub(r" – ", NB + "– ", text)
    text = re.sub(r"(\d) (%|°|m\b|dp\b|px\b|Mo\b|Ko\b|km\b|h\b|s\b)", r"\1" + NB + r"\2", text)
    text = re.sub("«" + NB + r"([^«»<]{1,16}?)" + NB + "»",
                  lambda m: "«" + NB + m.group(1).replace(" ", NB) + NB + "»", text)
    return "".join(part if part.startswith("<") else tie_part(part) for part in re.split(r"(<[^>]*>)", text))


CSS = """@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');
:root{--pet:#163A4A;--tq:#14918C;--pill:#7FD6D1;--tile:#E2ECEF;--line:#B7C6CC;--mut:#506169;--on:#122027;
--br:#9A5B1E;--sec:#D3EEEC;--onsec:#0B5B57;--shv:#C9D6DC;--div:#D5DEE2;--trk:#E3EDEF;
--nw:#DDF2E3;--nwb:#2E9E6B}
*{box-sizing:border-box}
body{margin:0;background:#DDE5E8;font-family:Roboto,sans-serif;color:var(--on);-webkit-font-smoothing:antialiased}
.card{width:451px;background:#fff;padding:14px 20px 16px}
.tags{display:flex;gap:6px;margin-bottom:6px;flex-wrap:wrap}
.tag{display:inline-flex;align-items:center;height:24px;padding:0 11px;border-radius:12px;font-size:13px;
font-weight:500;white-space:nowrap}
.tag.cur{background:#E2ECEF;color:#163A4A}.tag.new{background:#14918C;color:#fff}
.tag.reco{background:#163A4A;color:#fff}.tag.alt{background:#D3EEEC;color:#0B5B57}
.tag.warn{background:#FBDCC2;color:#3A1E05}.tag.src{background:#F2F5F6;color:#506169;font-weight:400}
.tag.off{background:#EEF1F2;color:#6B7B82}
h1{font-size:18px;line-height:24px;font-weight:500;color:var(--pet);margin:0 0 10px;display:flex;gap:8px;
align-items:baseline}
h1 .no{flex:none;font-size:13px;font-weight:700;color:#fff;background:var(--pet);border-radius:10px;
padding:1px 8px;line-height:20px}
h1 .ti{min-width:0}
.cap{font-size:13.5px;line-height:19px;color:var(--mut);margin:10px 0 0}
.tie{white-space:nowrap}
.cap b{color:var(--on);font-weight:500}
.cap .w{color:#8A3B00}
.phone{position:relative;width:411px;height:914px;overflow:hidden;border-radius:22px;box-shadow:0 0 0 1px #9FB1B8;
background:#d8dde0 0 0/411px 914px no-repeat}
.phone.top{height:330px;border-radius:22px 22px 0 0}
.phone img.full{position:absolute;left:0;top:0;width:411px;height:914px}
.a{position:absolute}
/* the scrim of the app's dialogs: black at 60 % (white → #666666, measured on enregistrer-une-trace-dialogue) */
.scrim{position:absolute;inset:0;background:rgba(0,0,0,.6)}
/* the chrome the app lifts above a panel: + − ⇄, the bar, 12 dp of map, the panel */
.dock{position:absolute;left:0;right:0;bottom:0;display:flex;flex-direction:column}
.dock>.fab{width:68.57px;height:166.86px;align-self:flex-end;margin:0;display:block}
.dock>.nav{width:411px;height:76.2px;display:block}
.dock>.gap{height:12.2px;flex:none}
/* bottom panel (Conditions d'affichage, Zone du calque) */
.cp{background:#fff;border-radius:18px 18px 0 0;overflow:hidden;position:relative}
.hd{background:var(--pet);position:relative;color:#fff}
.cp>.hd{height:56.4px;padding:7.4px 56px 0 16px}
.hd .t{font-size:18.5px;line-height:23px;font-weight:500;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.hd .s{font-size:12.2px;line-height:17px;letter-spacing:.2px;color:var(--shv);white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.hd .x{position:absolute;right:15.4px;top:16.2px}
.hd.back{padding-left:60px!important}
.hd .bk{position:absolute;left:16px;top:16.2px}
.body{padding:0 0 7.3px;position:relative}
.row{position:relative;height:64px}
.row .lb{position:absolute;left:16px;top:3.4px;font-size:12px;line-height:16px;font-weight:500;letter-spacing:.5px;color:var(--mut);
white-space:nowrap}
.pillv{position:absolute;left:16px;top:31.2px;height:26.3px;border:1px solid var(--tq);border-radius:13.2px;
display:flex;align-items:center;gap:4px;padding:0 8.5px 0 10px;color:var(--tq);font-size:14.2px;font-weight:700;
white-space:nowrap;background:#fff}
.pillv svg{width:15.5px;height:15.5px;flex:none}
.bar{position:absolute;left:154.1px;width:187px;top:35.8px;height:0}
.bar .tr{position:absolute;left:0;right:0;top:-2.7px;height:5.4px;border-radius:2.7px;background:var(--trk)}
.bar .ac{position:absolute;top:-2.7px;height:5.4px;background:var(--pet)}
.bar .th{position:absolute;top:-10.5px;width:21px;height:21px;border-radius:10.5px;background:var(--pet);margin-left:-10.5px}
.bar .mk{position:absolute;top:-23.8px;width:2.1px;height:47.6px;background:var(--br);margin-left:-1.05px}
.row .rs{position:absolute;left:371.6px;top:24.2px;color:var(--pet)}
.row .rm{position:absolute;left:371.6px;top:24.2px;color:var(--mut)}
/* the three labels under a bar, spread over the line (SpaceBetween, DisplayConditionsPanel) */
.scale{position:relative;height:21px;display:flex;justify-content:space-between;padding:1.6px 58.6px 0 142.9px}
.scale span{font-size:11.2px;line-height:16px;font-weight:500;letter-spacing:.4px;color:var(--mut);white-space:nowrap}
.scale .c{color:var(--br)}
/* what is new on a screen of today, for the preview only (the app draws no such mark): pale green with a green
bar on the left for a row, a green outline for a button, a chip or a word */
.row.new,.scale.new{background:var(--nw);box-shadow:inset 4px 0 0 var(--nwb)}
.seg{display:flex;height:40px;border:1px solid var(--line);border-radius:20px;overflow:hidden;background:#fff}
.seg>div{flex:1;display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:500;letter-spacing:.1px;color:var(--on);
white-space:nowrap;padding:0 6px}
.seg>.on{background:var(--sec);color:var(--onsec)}
.seg>div+div{border-left:1px solid var(--line)}
.cp .seg.etou{width:167.6px;margin:9.8px auto 0}
.sent{text-align:center;font-size:12px;line-height:16px;letter-spacing:.4px;color:var(--mut);margin-top:6px;padding:0 16px}
.addc{display:flex;align-items:center;gap:8px;height:40px;margin:4px 0 0 8px;padding:0 12px 0 8px;color:var(--pet);
font-size:14px;letter-spacing:.1px;font-weight:500;width:max-content;border-radius:20px;
background:var(--nw);box-shadow:inset 0 0 0 1.5px var(--nwb)}
.rose{position:absolute}
.rose text{font:700 10.5px Roboto,sans-serif;text-anchor:middle;dominant-baseline:central}
.ctr{position:absolute;left:16px;font-size:11.2px;line-height:16px;font-weight:500;letter-spacing:.4px;color:var(--br);white-space:nowrap}
.note{font-size:13.5px;line-height:19px;color:var(--mut)}
.rnote{position:absolute;left:16px;right:16px;font-size:12.6px;line-height:17px;letter-spacing:.2px;color:var(--mut)}
.rnote b{color:var(--on);font-weight:500}
/* menus and dialogs */
.menu{position:absolute;background:#fff;border-radius:12px;box-shadow:0 3px 14px rgba(0,0,0,.30);padding:8px 0}
.menu .it{display:flex;align-items:center;gap:14px;min-height:56px;padding:4px 16px;font-size:16px;color:var(--on)}
.menu .it svg{color:var(--mut);flex:none}
.menu .it .sub{font-size:13.5px;color:var(--mut);display:block;line-height:18px}
.dlg{position:absolute;left:45.7px;width:320px;background:#fff;border-radius:18px;padding:23px 24px 28px}
.dlg .dt{font-size:24px;line-height:32px;color:var(--on);margin:0 0 25px}
.dlg .tx{font-size:15px;line-height:21px;color:var(--mut)}
.dlg .tx b{color:var(--on);font-weight:500}
.dlg .bt{display:flex;justify-content:flex-end;gap:8px;margin-top:26px}
.dlg .bt span{height:40px;display:flex;align-items:center;padding:0 13px;font-size:16px;font-weight:500;color:var(--pet)}
.fld{position:relative;height:56px;border:1px solid #8A9AA1;border-radius:9px;font-size:17px;display:flex;
align-items:center;padding:0 14px;color:var(--on)}
.fld.focus{border:2px solid var(--pet)}
.fld .fl{position:absolute;left:10px;top:-9px;background:#fff;padding:0 4px;font-size:12.5px;color:var(--pet)}
.fld .ph{color:var(--mut);font-size:17px}
.caret{display:inline-block;width:2px;height:22px;background:var(--pet);margin-left:1px;vertical-align:middle}
.help{font-size:13px;line-height:18px;color:var(--mut);margin:7px 0 0 15px}
/* a link in a dialog's text: the primary colour, underlined (the « bulletin complet » of 16, question 18) */
.dlg .tx .lk{color:var(--pet);font-weight:500;text-decoration:underline;text-underline-offset:2.5px}
/* question 20, icons that lead the eye to the link: A, an icon before each sentence (20 dp, 14 dp to the text, on its
first line), grey, the bulletin's in the colour of the link; B, the bulletin's sentence in a box (the grey of the
thumbnails, #E2ECEF), its icon and a chevron in the colour of the link; C, one icon in the sentence, before the link,
part of it (the underline under the words only) */
.dlg .ir{display:flex;gap:14px;align-items:flex-start}
.dlg .ir .ic{flex:none;width:20px;height:21px;display:flex;align-items:center;color:var(--mut)}
.dlg .ir .ic.lc{color:var(--pet)}
.dlg .bx{display:flex;align-items:center;gap:12px;background:var(--tile);border-radius:12px;padding:11px 10px 11px 12px}
.dlg .bx .ic{flex:none;display:flex;color:var(--pet)}
.dlg .tx .lk.wi{text-decoration:none}
.dlg .tx .lk.wi .w{text-decoration:underline;text-underline-offset:2.5px}
.dlg .tx .lk.wi svg{vertical-align:-3px;margin-right:2px}
/* the slider of « Pente minimale » (06-pente-minimale): Material 3, the slider of Opacité in a layer's sheet, with a
tick per degree (on the active track in the colour of the inactive one, and the other way round) */
.dsl{position:relative;height:44px;margin:10px 0 0}
.dsl .a1{position:absolute;left:0;top:13.6px;height:16.8px;border-radius:8.4px 2px 2px 8.4px;background:var(--pet)}
.dsl .t1{position:absolute;top:0;width:4px;height:44px;border-radius:2px;background:var(--pet)}
.dsl .i1{position:absolute;right:0;top:13.6px;height:16.8px;border-radius:2px 8.4px 8.4px 2px;background:var(--sec)}
.dsl i{position:absolute;top:20px;width:4px;height:4px;border-radius:2px;margin-left:-2px}
.dval{font-size:36px;line-height:44px;font-weight:400;color:var(--pet);text-align:center}
.dsc{display:flex;justify-content:space-between;font-size:12.5px;line-height:17px;color:var(--mut);margin-top:4px}
/* the full bulletin (06-bulletin-complet): a page with the status bar and an app bar, like Réglages */
.bc{position:absolute;left:0;right:0;top:88px;bottom:24px;overflow:hidden;padding:4px 0 0}
.bc h3{font-size:14.5px;line-height:20px;font-weight:500;color:var(--pet);margin:14px 16px 3px}
.bc p{font-size:14.5px;line-height:20.5px;color:var(--on);margin:0 16px}
.bc .src{font-size:12.5px;line-height:17px;color:var(--mut);margin:12px 16px 0}
/* floating sheets (Cartes et calques, a layer's sheet) */
.sheet{position:absolute;left:12.2px;width:386.6px;bottom:100.3px;background:#fff;border-radius:18px;overflow:hidden;
box-shadow:0 1px 5px rgba(0,0,0,.22)}
.sheet>.hd.back{padding:7.6px 56px 0 60px;height:56.4px}
.hd .ic{position:absolute;top:50%;margin-top:-12px}
.chips{display:flex;gap:6.9px;padding:16.9px 16px 0 11.4px}
.chips img{height:33.52px;display:block}
/* header to the centre of the first row 114.3 dp, last row centre to the bottom 83.4 dp, button top 40.4 dp under the
last row centre and 101 dp above the bottom: measured on cartes-et-calques-rando-hiver(-modifie) (round 6, point 2) */
.sec{font-size:12.4px;line-height:17px;font-weight:500;letter-spacing:.3px;color:var(--mut);padding:13.9px 16.8px 5px}
.lrow{position:relative;height:56px;display:flex;align-items:center}
/* icons out of the line box (display:flex): on a text baseline they sat 2.1 dp too high (round 7, point 5) */
.lrow .dr{position:absolute;left:11.6px;color:#506169;display:flex}
.lrow img.th{position:absolute;left:47.2px;width:35.6px;height:35.6px;border-radius:9px}
.lrow .nm{position:absolute;left:96.4px;right:70px;font-size:13.8px;line-height:19px;letter-spacing:.2px;color:var(--on);white-space:nowrap;
overflow:hidden;text-overflow:ellipsis}
.lrow .nm small{display:block;font-size:12px;line-height:16px;color:var(--mut)}
/* a line that says how a layer differs from the favourite (StackRows.changedStateLine): accent, medium */
.lrow .nm small.chg{color:var(--tq);font-weight:500}
.lrow .ey{position:absolute;left:322.5px;color:var(--tq);display:flex}
.lrow .cv{position:absolute;left:358.4px;color:#3D4D54;display:flex}
.lrow.new{background:var(--nw);box-shadow:inset 4px 0 0 var(--nwb)}
/* the two text buttons of the foot, as the capture draws them: 20 dp icon, 8 dp to the label, label 14 medium in
the primary colour #163A4A, padding 12 dp before the icon and 16 after the label; letter-spacing 0, not the 0.1 of
labelLarge: Chromium's Roboto Medium is wider than Android's (round 7, point 5) */
.foot{display:flex;align-items:center;height:47.2px;margin-bottom:8.2px;padding:0 0 0 8.2px;font-size:14px;
font-weight:500;letter-spacing:0;color:var(--pet)}
.foot span{display:flex;align-items:center;gap:8px;padding:0 16px 0 12px;height:40px}
.top1{position:relative;display:flex;align-items:center;gap:14px;padding:19.8px 16px 12.2px;min-height:88.3px}
.top1 img{width:56px;height:56px;border-radius:9px;display:block;flex:none}
.top1 .tt{font-size:17px;line-height:23px;color:var(--on)}
.top1 .ts{font-size:12.6px;line-height:17px;letter-spacing:.2px;color:var(--mut)}
.sw{position:absolute;right:16px;width:52px;height:32px;border-radius:16px;background:var(--tq)}
.sw::after{content:"";position:absolute;right:4px;top:4px;width:24px;height:24px;border-radius:12px;background:#fff}
.sw.off{background:#E3EDEF;border:2px solid #73858C}
.sw.off::after{left:6px;right:auto;top:6px;width:16px;height:16px;background:#73858C}
.frow{position:relative;display:flex;align-items:center;min-height:57px;padding:6px 52px 6px 64px}
/* separators of a layer's sheet (capture fiche-ign-pentes): from 16 dp, edge to edge under the top row and under
Opacité */
.frow::before,.opa::before{content:"";position:absolute;left:16px;right:0;top:0;height:1px;background:var(--div)}
.frow.full::before,.opa.full::before{left:0}
.frow .fi{position:absolute;left:16.2px;top:50%;margin-top:-12px;color:var(--on)}
.frow .ft{font-size:16.8px;line-height:22px;color:var(--on)}
.frow .fs{font-size:12.4px;line-height:17px;letter-spacing:.25px;color:var(--mut)}
.frow .fc{position:absolute;right:12.5px;top:50%;margin-top:-12px;color:var(--on)}
.frow.new{background:var(--nw);box-shadow:inset 4px 0 0 var(--nwb)}
.sheet .end{height:7.8px}
.opa{position:relative;height:114.3px}
.opa .ol{position:absolute;left:16px;top:25.8px;font-size:14.4px;line-height:20px;color:var(--on)}
.opa .op{position:absolute;right:16px;top:20.8px;height:30px;border:1px solid var(--tq);border-radius:15px;
color:var(--tq);font-weight:700;font-size:14.2px;display:flex;align-items:center;gap:4px;padding:0 9px 0 11px}
.opa .op svg{width:17px;height:17px}
.sld{position:absolute;left:16px;right:16px;top:75.4px;height:16.8px}
.sld .a1{position:absolute;left:0;top:0;height:16.8px;border-radius:8.4px 2px 2px 8.4px;background:var(--pet)}
.sld .t1{position:absolute;top:-13.6px;width:4px;height:44px;border-radius:2px;background:var(--pet)}
.sld .i1{position:absolute;right:0;top:0;height:16.8px;border-radius:2px 8.4px 8.4px 2px;background:var(--sec)}
.sld .d1{position:absolute;right:6px;top:6.4px;width:4px;height:4px;border-radius:2px;background:var(--pet)}
/* banners under the three pills (the place and the style of the alert banner « Arrivée … Compris ») */
.ban{position:absolute;left:12.2px;width:386.6px;top:128.4px;background:#D3EEEC;border-radius:12px;
padding:9px 14px 10px 16px;color:var(--on);box-shadow:0 1px 3px rgba(0,0,0,.16)}
.ban .b1{font-size:16.5px;line-height:22px;font-weight:500;padding-right:80px}
.ban .b2{font-size:14.5px;line-height:20px;color:var(--on)}
.ban .b3{font-size:13.5px;line-height:18px;color:var(--mut);margin-top:2px}
.ban .act{position:absolute;right:14px;top:9px;font-size:16px;font-weight:500;color:var(--pet);height:22px;
display:flex;align-items:center}
.lv{display:flex;gap:4px;margin:5px 0 4px}
.lv span{width:34px;height:19px;border-radius:4px;font-size:12.5px;font-weight:700;display:flex;align-items:center;
justify-content:center;color:#122027;box-shadow:inset 0 0 0 1px rgba(0,0,0,.22)}
.lv span.dim{box-shadow:inset 0 0 0 1px rgba(0,0,0,.12)}
.lv span.on{box-shadow:inset 0 0 0 2px #122027}
.lv span.e{color:#fff;text-shadow:-1px -1px 0 #000,0 -1px 0 #000,1px -1px 0 #000,-1px 0 0 #000,1px 0 0 #000,
-1px 1px 0 #000,0 1px 0 #000,1px 1px 0 #000}
.lv.ign span{width:auto;padding:0 7px}
.ban.dark{background:#0E4F4B;color:#DDE7EA}
.ban.dark .b2{color:#DDE7EA}.ban.dark .b3{color:#A9BAC1}.ban.dark .act{color:var(--pill)}
.ban.dark .lv span.on{box-shadow:inset 0 0 0 2px #DDE7EA}
/* the planche of the level chips (05-cases): two banners, light and dark, one row per scale and state */
.board{width:411px;padding:4px 0 0}
.ban.pl{position:relative;top:auto;left:auto;margin:0 12.2px 12px;padding-bottom:8px}
.ban.pl .b1{padding-right:0}
.ban.pl .ps{font-size:14.5px;line-height:20px;margin:7px 0 2px}
.ban.pl .pr{display:flex;align-items:center;gap:10px;height:25px}
.ban.pl .pk{width:84px;font-size:13.5px;line-height:18px;color:var(--mut)}
.ban.pl .lv{margin:0}
.ban.pl.dark .pk{color:#A9BAC1}

.ban.grey{background:#E2ECEF}
/* 66: hiding the risk banner. .big: the text 1.3 times larger (the user's phone); .cut: as 0.4.1206 draws it at
   1.3, title on one line cut, the chips 19 dp high whatever the digit (cut at the bottom) */
.ban.big .b1{font-size:21.45px;line-height:28.6px}
.ban.big .b2{font-size:18.85px;line-height:26px}
.ban.big .b3{font-size:17.55px;line-height:23.4px}
.ban.big .act{font-size:20.8px;height:28.6px}
.ban.big .lv span{height:auto;min-height:19px;min-width:34px;width:auto;font-size:16.25px;line-height:19.5px}
.ban.cut .b1{white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.ban.cut .lv span{height:19px;min-height:0;overflow:hidden;align-items:flex-start;line-height:31px}
.ban .ctlb{position:absolute;right:10px;top:33.5px;width:24px;height:24px;color:var(--pet)}
.ban.big .ctlb{top:68.8px}
.ban.big.tb .ctlb{top:40.2px}
.ban.dark .ctlb{color:#DDE7EA}
.fold{position:absolute;left:12.2px;width:386.6px;top:128.4px;background:#D3EEEC;border-radius:12px;color:var(--on);
box-shadow:0 1px 3px rgba(0,0,0,.16);display:flex;align-items:center;gap:8px;padding:7px 10px 7px 12px;
font-size:15.5px;line-height:21px;font-weight:500}
.fold .lv{margin:0;flex:none}.fold .ft{flex:1}.fold svg{flex:none}
.fold.dark{background:#0E4F4B;color:#DDE7EA}
.fold.dark .lv span.on{box-shadow:inset 0 0 0 2px #DDE7EA}
.fold.big{font-size:20.15px;line-height:27px}
.fold.big .lv span{height:auto;min-height:19px;min-width:34px;width:auto;font-size:16.25px;line-height:19.5px}
.ipill{position:absolute;left:12.5px;top:128.4px;height:31px;border-radius:12px;background:rgba(255,255,255,.94);
color:#122027;display:flex;align-items:center;gap:8px;padding:0 12px 0 9px;font-size:15.5px;font-weight:500;
box-shadow:0 1px 3px rgba(0,0,0,.2)}
.ipill svg{color:var(--pet)}
.ipill .lv{margin:0}.ipill .lv span{width:26px;height:19px}
.ipill.dark{background:#1A2831;color:#E6EEF0}.ipill.dark svg{color:var(--pill)}
.ipill.dark .lv span.on{box-shadow:inset 0 0 0 2px #DDE7EA}
.ipill.big{height:40px;font-size:20.15px;gap:10px}
.ipill.big .lv span{height:auto;min-height:19px;min-width:26px;width:auto;font-size:16.25px;line-height:19.5px}
.fabh{position:absolute;left:342.86px;top:659.05px;width:68.57px;height:166.86px}
.lbl{position:absolute;font-size:12.5px;font-weight:700;color:#122027;background:rgba(255,255,255,.88);
border-radius:6px;padding:1px 6px;white-space:nowrap;transform:translate(-50%,-50%)}
.lbl.f{background:rgba(22,58,74,.88);color:#fff}
/* full pages (settings, catalogue) */
.page{position:absolute;inset:0;background:#fff}
.tabs{position:absolute;left:0;right:0;top:88px;height:48px;background:var(--pet);overflow:hidden}
.tabs span{position:absolute;top:0;height:46px;display:flex;align-items:center;font-size:13.7px;font-weight:500;
color:#D5E6F1;white-space:nowrap}
.tabs span.on{color:#fff}
.tabs i{position:absolute;top:45px;height:3px;border-radius:2px 2px 0 0;background:var(--pill)}
.srow{position:relative;display:flex;align-items:center;padding:8px 16px 8px 56px;min-height:56px}
.srow .si{position:absolute;left:16px;top:50%;margin-top:-12px;color:#506169}
.srow .st{font-size:16px;line-height:24px;color:#0A0F13}
.srow .ss{font-size:14px;line-height:20px;color:#48585F}
.srow .sw{top:50%;margin-top:-16px}
.tf{margin:4px 16px 0 56px;height:56px;border:1px solid #8A9AA1;border-radius:9px;position:relative;display:flex;
align-items:center;padding:0 12px;font-size:16px;letter-spacing:1px;color:var(--on)}
.tf .fl{position:absolute;left:10px;top:-9px;background:#fff;padding:0 4px;font-size:12.5px;color:var(--mut);
letter-spacing:0}
.btn{display:inline-flex;align-items:center;gap:8px;height:40px;padding:0 20px;border-radius:20px;font-size:15px;
font-weight:500}
.btn.tonal{background:var(--sec);color:var(--onsec)}
.ok{color:#1B7F4B;display:flex;align-items:center;gap:4px}
.appbar{position:absolute;left:0;right:0;top:24px;height:64px;background:var(--pet);color:#fff}
.appbar .t{position:absolute;left:64px;top:10px;font-size:21px;line-height:26px}
.appbar .s{position:absolute;left:64px;top:36px;font-size:13.5px;line-height:18px;color:var(--shv)}
.ghead{display:flex;align-items:center;gap:8px;padding:14px 18px 6px 18px}
.ghead .gt{font-size:14px;line-height:20px;font-weight:500;color:var(--pet)}
.ghead .gc{font-size:12.5px;line-height:17px;color:var(--mut)}
.grp{margin:0 16px;background:#fff;border-radius:14px;overflow:hidden}
.mrow{display:flex;align-items:center;gap:12px;padding:10px 4px 10px 12px;position:relative}
.mrow img{width:48px;height:48px;border-radius:8px;flex:none;display:block}
.mrow .mt{flex:1;font-size:16px;line-height:21px;color:var(--on)}
.mrow .mt small{display:block;font-size:13px;line-height:17px;color:var(--mut)}
.efab{position:absolute;right:16px;bottom:24px;height:56px;border-radius:16px;background:var(--pet);color:#fff;
display:flex;align-items:center;gap:10px;padding:0 20px 0 16px;font-size:15px;font-weight:500;
box-shadow:0 3px 8px rgba(0,0,0,.3)}
.mtabs{display:flex;margin:8px 16px 0;border-bottom:1px solid var(--div)}
.mtabs span{flex:1;text-align:center;height:42px;display:flex;align-items:center;justify-content:center;
font-size:15.5px;font-weight:500;color:var(--mut);position:relative}
.mtabs span.on{color:var(--pet)}
.mtabs span.on::after{content:"";position:absolute;left:22%;right:22%;bottom:-1px;height:3px;border-radius:2px;
background:var(--pet)}
.crow{display:flex;align-items:center;gap:14px;min-height:48px;padding:4px 16px;font-size:16px;color:var(--on)}
.crow .cb{width:20px;height:20px;border:2px solid #5B6B73;border-radius:3px;flex:none;position:relative}
.crow .cb.on{background:var(--pet);border-color:var(--pet)}
.crow .cb.on::after{content:"";position:absolute;left:5px;top:1px;width:5px;height:10px;border:solid #fff;
border-width:0 2px 2px 0;transform:rotate(45deg)}
.crow .rb{width:20px;height:20px;border:2px solid #5B6B73;border-radius:10px;flex:none;position:relative}
.crow .rb.on{border-color:var(--pet)}
.crow .rb.on::after{content:"";position:absolute;left:3px;top:3px;width:10px;height:10px;border-radius:5px;
background:var(--pet)}
.crow small{display:block;font-size:13px;line-height:17px;color:var(--mut)}
.crow.dis{color:#9AA8AE}.crow.dis .cb{border-color:#B7C3C8}
.chipr{display:flex;flex-wrap:wrap;gap:8px;padding:8px 16px}
.chip{height:32px;border:1px solid var(--line);border-radius:8px;display:flex;align-items:center;padding:0 12px;
font-size:14px;font-weight:500;color:var(--on);gap:6px;background:#fff}
.chip.on{background:var(--sec);border-color:var(--sec);color:var(--onsec)}
.chip.new{background:var(--nw);border:1.5px solid var(--nwb)}
.chip.on.new{background:var(--sec)}
.kbd{position:absolute;left:0;bottom:0;width:411px;height:337.1px}
/* the quick menu of the capture menu-point-central: its second line, rewritten */
.qline{position:absolute;left:90.5px;top:147px;width:262px;height:22px;background:#E2ECEE;font-size:14.5px;
line-height:22px;color:#475457;white-space:nowrap;padding-left:2.4px}
.qline b{color:#122027;font-weight:500;background:var(--nw);box-shadow:inset 0 0 0 1.5px var(--nwb);border-radius:4px;
padding:0 3px}
/* the catalogue of the capture cartes-disponibles-calques: the new group, written over its cleared clone */
.cat{position:absolute;white-space:nowrap}
.cat.gt{left:18.3px;top:646.6px;font-size:13.72px;line-height:16px;font-weight:500;color:#082A34}
.cat.gc{left:18.3px;font-size:12.5px;line-height:17px;color:#4A5355}
.cat.gs{right:44.8px;top:646.4px;font-size:12.5px;line-height:17px;color:#4A5355}
.cat.mt{left:94.2px;top:719.9px;font-size:16px;line-height:20px;color:#0A0F13}
.cat.ms{left:94.2px;font-size:12px;line-height:16px;letter-spacing:.2px;color:#4A5355}
/* the new group of the catalogue, marked green for the preview over the capture */
/* the number of a massif under zoom 12, at its centre */
.mlv{position:absolute;width:24px;height:24px;border-radius:6px;transform:translate(-50%,-50%);display:flex;
align-items:center;justify-content:center;font-size:14px;font-weight:700;color:#122027;
box-shadow:inset 0 0 0 1px rgba(0,0,0,.28),0 1px 2px rgba(0,0,0,.3)}
.idx{max-width:1240px;margin:0 auto;padding:20px}
.idx a{color:inherit}
"""


# ---------------------------------------------------------------------------------------------------------------
# Building blocks
# ---------------------------------------------------------------------------------------------------------------

def phone(inner, bg=None, cls=""):
    style = f' style="background-image:url(img/{bg})"' if bg else ""
    c = f"phone {cls}".strip()
    return f'<div class="{c}"{style}>{inner}</div>'


def dock(panel):
    """+ − ⇄ and the bottom bar lifted by the panel, 12 dp of map, the panel (as the app does)."""
    return (f'<div class="dock"><img class="fab" src="img/fab.png" alt=""><img class="nav" src="img/nav.png" alt="">'
            f'<div class="gap"></div>{panel}</div>')


def head(title, subtitle, back=False, close=True):
    b = f'<span class="bk">{icon("back", color="#fff")}</span>' if back else ""
    x = f'<span class="x">{icon("close", color="#fff")}</span>' if close else ""
    cls = "hd back" if back else "hd"
    return f'<div class="{cls}">{b}<div class="t">{esc(title)}</div><div class="s">{esc(subtitle)}</div>{x}</div>'


def pill(text, pencil=True):
    p = icon("edit") if pencil else ""
    return f'<div class="pillv">{esc(text)}{p}</div>'


def bar(lo, hi, marker):
    """Range bar: thumbs at the fractions lo, hi (0..1) of the run, the brown mark of the centre at [marker] dp."""
    def run(f):
        return 187.0 * f  # thumb centres from 154.1 to 341.1 dp of the screen (measured on the captures)
    a, b = run(lo), run(hi)
    m = f'<div class="mk" style="left:{marker:.1f}px"></div>' if marker is not None else ""
    return (f'<div class="bar"><div class="tr"></div><div class="ac" style="left:{a:.1f}px;width:{b - a:.1f}px"></div>'
            f'<div class="th" style="left:{a:.1f}px"></div><div class="th" style="left:{b:.1f}px"></div>{m}</div>')


def range_row(label, pill_text, lo, hi, marker, reset=True, remove=False, new=False):
    end = ""
    if remove:
        end = f'<span class="rm">{icon("close")}</span>'
    elif reset:
        end = f'<span class="rs">{icon("reset")}</span>'
    cls = "row new" if new else "row"
    return (f'<div class="{cls}"><div class="lb">{esc(label)}</div>{pill(pill_text)}{bar(lo, hi, marker)}{end}'
            '</div>')


def scale_row(left, centre, right, new=False):
    """The three labels under a bar, spread over the line as in the app (they never touch)."""
    cls = "scale new" if new else "scale"
    return f'<div class="{cls}"><span>{esc(left)}</span><span class="c">{esc(centre)}</span><span>{esc(right)}</span></div>'


# Places on the bars measured on the captures (dp from the thumb at 0, at 154.1 dp from the left of the screen).
BAR_LEFT, BAR_RUN = 154.1, 187.0
ZOOM_MARK = 134.5  # the zoom of the map (14.4), on a bar of zooms 0 to 20 ...
ALT_MARK = 72.2  # ... and 1854 m, the centre of the map, on a bar of 0 to 4800 m (and more)
SLOPE_CENTRE = 34.9  # slope of the centre of the map (degrees), facing SW, from the relief


def zoom_row(min_zoom=None):
    if min_zoom is None:
        return range_row("Zoom", "tous", 0, 1, ZOOM_MARK, reset=False)
    return range_row("Zoom", f"dès {min_zoom}", min_zoom / 20.0, 1, ZOOM_MARK)


def altitude_rows(low=None):
    if low is None:
        rows = range_row("Altitude", "toutes", 0, 1, ALT_MARK, reset=False)
    else:
        rows = range_row("Altitude", f"dès {low}{NB}m", low / 4800.0, 1, ALT_MARK)
    return rows + scale_row(f"0{NB}m", f"centre 1854{NB}m", f"4800{NB}m et +")


def slope_rows(low_deg, unit="deg", remove=True, new=True):
    """The new « Pente » line: 0 to 60° (« 60° et + »), the slope of the centre in brown."""
    mark = BAR_RUN * SLOPE_CENTRE / 60.0
    if unit == "deg":
        p, l, c, r = f"dès {low_deg}°", "0°", "centre 35°", "60° et +"
    else:  # « Unité de pente » in percent: tan(35°) = 70 %, tan(60°) = 173 %
        p, l, c, r = f"dès 70{NB}%", f"0{NB}%", f"centre 70{NB}%", f"173{NB}% et +"
    return (range_row("Pente", p, low_deg / 60.0, 1, mark, remove=remove, new=new)
            + scale_row(l, c, r, new=new))


SECT = ["N", "NE", "E", "SE", "S", "SW", "W", "NW"]
SECT_FR = ["N", "NE", "E", "SE", "S", "SO", "O", "NO"]


def rose(selected, size=100.0, centre=None, letters=SECT, fill=PET, empty="#E3EDEF", font=None):
    """Eight sectors, north up; [selected]: their names; [centre]: the sector of the centre, outlined in brown. Each
    letter in the middle of its sector, at least 4 dp from its lines (inner circle at 28 %, letters at 60 % of the
    ring, 10 dp for a rose of 100 dp; measured on the Roboto widths of « NW » and « NO »)."""
    r = size / 2
    ri = r * 0.28
    font = font or size / 10.0
    parts, outline = [], ""
    for i, name in enumerate(SECT):
        a0 = math.radians(-90 + 45 * i - 22.5)
        a1 = math.radians(-90 + 45 * i + 22.5)
        pts = [(r + r * math.cos(a0), r + r * math.sin(a0)), (r + r * math.cos(a1), r + r * math.sin(a1)),
               (r + ri * math.cos(a1), r + ri * math.sin(a1)), (r + ri * math.cos(a0), r + ri * math.sin(a0))]
        on = name in selected
        d = (f"M{pts[0][0]:.2f},{pts[0][1]:.2f} A{r},{r} 0 0 1 {pts[1][0]:.2f},{pts[1][1]:.2f} "
             f"L{pts[2][0]:.2f},{pts[2][1]:.2f} A{ri},{ri} 0 0 0 {pts[3][0]:.2f},{pts[3][1]:.2f} Z")
        parts.append(f'<path d="{d}" fill="{fill if on else empty}" stroke="#fff" stroke-width="1.6"/>')
        am = math.radians(-90 + 45 * i)
        rm = ri + 0.6 * (r - ri)
        colour = "#fff" if on else "#3D5058"
        parts.append(f'<text x="{r + rm * math.cos(am):.2f}" y="{r + rm * math.sin(am):.2f}" fill="{colour}" '
                     f'text-anchor="middle" dominant-baseline="central" '
                     f'style="font:700 {font:.1f}px Roboto,sans-serif">{letters[i]}</text>')
        if centre == name:
            outline = f'<path d="{d}" fill="none" stroke="{BROWN}" stroke-width="2.6"/>'
    # The outline of the centre's sector last: drawn before the next sector, it lost a side under its white line.
    parts.append(outline)
    return f'<svg width="{size:.0f}" height="{size:.0f}" viewBox="0 0 {size} {size}">{"".join(parts)}</svg>'


def aspect_row(selected, text, new=True):
    size = 100.0
    left = BAR_LEFT + BAR_RUN / 2 - size / 2
    cls = "row new" if new else "row"
    return (f'<div class="{cls}" style="height:116px"><div class="lb">Orientation</div>{pill(text)}'
            f'<div class="ctr" style="top:64px">centre SW</div>'
            f'<div class="rose" style="left:{left:.1f}px;top:8px">{rose(selected, size, "SW")}</div>'
            f'<span class="rm" style="top:46px">{icon("close")}</span></div>')


def etou(on="ET"):
    return (f'<div class="seg etou"><div class="{"on" if on == "ET" else ""}">ET</div>'
            f'<div class="{"on" if on == "OU" else ""}">OU</div></div>')


def cond_panel(layer, rows, sentence=None, add=True, body_style=""):
    """The panel « Conditions d'affichage ». ET / OU and the sentence only with a zoom range and another condition,
    as in the app (DisplayConditionsPanel). « Ajouter une condition »: one form everywhere, a text button with « + »."""
    a = f'<div class="addc">{icon("add", 22)}Ajouter une condition</div>' if add else ""
    tail = f'{etou()}<div class="sent">{esc(sentence)}</div>' if sentence else ""
    st = f' style="{body_style}"' if body_style else ""
    return (f'<div class="cp">{head("Conditions d" + Q + "affichage", layer)}<div class="body"{st}>{rows}{a}{tail}'
            f'</div></div>')


def faded(colour, dark=False):
    """A level absent from the bulletin: its colour 62 % towards white, in both themes, the digit #122027 (6.21:1 at
    least, on the grey #9E9E9E of the European 5; 7.42:1 with the colours of B). On the dark banner (#0E4F4B) each faded
    chip stays visible (4.18:1 at least with the colours of B, 3.50:1 for that grey) and keeps its hue; mixed towards
    the dark banner instead, it lost both (round 6, point 1). On the light banner (#D3EEEC) it hardly stands out
    (1.01 to 2.20:1): its filet and its digit show it. One flat colour (a CSS gradient over it is dithered by the
    browser); [dark] is kept for the callers."""
    rgb = [int(colour[i:i + 2], 16) for i in (1, 3, 5)]
    return "#" + "".join(f"{round(c * 0.38 + 255 * 0.62):02X}" for c in rgb)


def contrast(a, b):
    """The WCAG contrast ratio of two colours #RRGGBB."""
    def lum(h):
        c = [int(h[i:i + 2], 16) / 255 for i in (1, 3, 5)]
        c = [x / 12.92 if x <= 0.04045 else ((x + 0.055) / 1.055) ** 2.4 for x in c]
        return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]
    hi, lo = sorted((lum(a), lum(b)), reverse=True)
    return (hi + 0.05) / (lo + 0.05)


INK = "#122027"


def digit_colour(fill):
    """The digit of a full chip (round 7, point 4): the banner's text colour #122027 if it reaches 4.5:1 on the chip,
    else white, else black. So #122027 on the 1 to 3 of every scale and on the 4 of C, white on the 4 and the 5 of B
    (5.09:1, 12.45:1), black on the red 4 of A (5.25:1) and on the 5 of C (4.87:1)."""
    for c in (INK, "#FFFFFF", "#000000"):
        if contrast(c, fill) >= 4.5:
            return c
    raise ValueError(fill)


def level_chips(colours, present=(2, 3), checker5=False, dark=False):
    """The five levels (§ 5.10). Those of the bulletin: their full colour, ringed (.on) in the banner's text colour,
    their digit from digit_colour. The others: their colour faded, a thin filet (.dim), the digit #122027.
    [checker5]: level 5 as a red and black checkerboard (the European scale); present, its digit is white edged in
    black (.e), since no colour reaches 4.5:1 on both red (white 4.00:1, black 5.25:1) and black."""
    cells = []
    for lv in range(1, 6):
        on = lv in present
        fill = colours[lv - 1] if on else faded(colours[lv - 1], dark)
        cls, ink = ("on", digit_colour(fill)) if on else ("dim", INK)
        assert contrast(ink, fill) >= 4.5, (fill, ink)
        style = f"background-color:{fill};color:{ink}"
        if lv == 5 and checker5:
            red, black = ("#FF0000", "#000000") if on else (faded("#FF0000", dark), faded("#000000", dark))
            style = f"background:repeating-conic-gradient({black} 0 25%,{red} 0 50%) 0 0/8px 8px"
            if on:
                cls += " e"
            else:
                assert min(contrast(INK, red), contrast(INK, black)) >= 4.5
                style += f";color:{INK}"
        cells.append(f'<span class="{cls}" style="{style}">{lv}</span>')
    return f'<div class="lv">{"".join(cells)}</div>'


def lvbox(colour, level):
    """A level of the bulletin in its sheet (06-bulletin), 30 x 22 dp: the chip of the banner, full colour, 2 dp ring
    #122027, digit from digit_colour (§ 5.10: banner, sheet, bulletin; round 7, point 2)."""
    return (f'<span style="width:30px;height:22px;border-radius:4px;display:inline-flex;align-items:center;'
            f'justify-content:center;font-size:13px;font-weight:700;box-shadow:inset 0 0 0 2px {INK};'
            f'background:{colour};color:{digit_colour(colour)}">{level}</span>')


def banner(title, lines, chips="", action="Bulletin", cls=""):
    """A banner under the three pills; its action opens the bulletin of the massif of the centre (06-bulletin). Its
    name, « Bulletin », is the user's answer to question 19 (2026-12-12: « a, nommée « Bulletin » »); « Détails », its
    name in the previews until the eighth version (the banner does not exist in the application yet), was choice B
    (05-Q19B-details, not retained)."""
    act = f'<span class="act">{esc(action)}</span>' if action else ""
    body = "".join(f'<div class="{k}">{t}</div>' for k, t in lines)
    return f'<div class="ban {cls}">{act}<div class="b1">{esc(title)}</div>{chips}{body}</div>'


# The sentence of question 13, in degrees whatever Réglages ▸ Unités ▸ Unité de pente says (question 2, answer B).
def warn_line():
    return "Pentes de 30° et plus. Une pente sans couleur n" + Q + "est pas sûre."


def risk_banner(set_name, dark=False, action="Bulletin"):
    return banner("Risque d" + Q + "avalanche · Mont-Blanc",
                  [("b2", f"3 au-dessus de 2200{NB}m, 2 en dessous · surtout NW à E"),
                   ("b3", f"Météo-France, 8 déc. à 16:00 · {warn_line()}")],
                  level_chips(SETS[set_name], checker5=set_name == "A", dark=dark), action=action,
                  cls="dark" if dark else "")


def scrim_dialog(title, body, buttons, top=None, centre=None):
    """A dialog over a scrim; without [top], centred on the screen as the app's dialogs are, or on [centre] (dp from
    the top): the middle of the room above the keyboard."""
    btns = "".join(f"<span>{esc(b)}</span>" for b in buttons)
    if top is not None:
        place = f"top:{top}px"
    elif centre is not None:
        place = f"top:{centre}px;transform:translateY(-50%)"
    else:
        place = "top:50%;transform:translateY(-50%)"
    return (f'<div class="scrim"></div><div class="dlg" style="{place}"><div class="dt">{esc(title)}</div>{body}'
            f'<div class="bt">{btns}</div></div>')


# The status bar and the gesture bar of a page with system bars (the catalogue), above the scrim of a dialog: the
# app dims its window, status bar background included, not the time and icons, and the gesture handle turns light
# (real_maps.system_bars_under_dialog, measured on the capture stockage-tout-effacer-confirmation).
SYSTEM_BARS_UNDER_SCRIM = (
    '<img class="a" src="img/barre-etat-voile.png" style="left:0;top:0;width:411px;height:24px" alt="">'
    '<img class="a" src="img/barre-gestes-voile.png" style="left:0;top:890px;width:411px;height:24px" alt="">')


# Layer rows of « Cartes et calques » (thumbnails cut from the capture cartes-et-calques-rando-hiver-modifie): the
# favourite with OpenStreetMap as its base map, in place of the IGN SCAN 25 Touristique (rule of 2026-12-09).
LAYERS = [("IGN Pentes (montagne)", "vignette-ign-pentes.png"), ("Traces_ski_yeti_api", "vignette-traces-ski.png"),
          ("Pistes Layer", "vignette-pistes.png"), ("SnowBase Map", "vignette-snowbase.png"),
          ("OpenStreetMap", "vignette-osm.png")]


def layer_row(name, thumb, sub=None, new=False, changed=False):
    """A layer of « Cartes et calques »; [changed]: its line says how it differs from the favourite (turquoise)."""
    s = f'<small{" class=chg" if changed else ""}>{esc(sub)}</small>' if sub else ""
    return (f'<div class="lrow{" new" if new else ""}"><span class="dr">{icon("drag", 24)}</span>'
            f'<img class="th" src="img/{thumb}" alt=""><div class="nm">{esc(name)}{s}</div>'
            f'<span class="ey">{icon("eye")}</span><span class="cv">{icon("chevron")}</span></div>')


def layers_sheet(rows_html, band_title, band_count, drawn, modified=False):
    hd = (f'<div class="hd" style="height:64.4px;padding:5px 140px 0 16px"><div class="t">Cartes et calques</div>'
          f'<div class="s" style="line-height:16px">{esc(band_title)} · {band_count} cartes</div>'
          f'<div class="s" style="line-height:16px">{drawn} dessinées au zoom 14</div>'
          f'<span class="ic" style="left:249.8px">{icon("share", color="#fff")}</span>'
          f'<span class="ic" style="left:299.8px">{icon("bookmark", color="#fff")}</span>'
          f'<span class="ic" style="left:346.8px">{icon("help", color="#fff")}</span></div>')
    second = "puce-rando-hiver-modifie.png" if modified else "puce-rando-hiver.png"
    chips = (f'<div class="chips"><img src="img/puce-rando-ete.png" alt=""><img src="img/{second}" '
             'alt=""></div>')
    # « Mettre à jour » and « + Nouveau… » under the list once the favourite is changed (piece of the capture).
    buttons = ('<img src="img/boutons-favori-modifie.png" style="display:block;width:373.3px;height:44.2px;'
               'margin:10.2px 0 3.6px 6.8px" alt="">' if modified else "")
    foot = (f'<div class="foot"><span>{icon("map", 20)}Cartes disponibles</span>'
            f'<span>{icon("cloud_off", 20)}Hors ligne…</span></div>')
    return (f'<div class="sheet">{hd}{chips}<div class="sec">Du dessus vers le dessous</div>'
            f'{rows_html}{buttons}{foot}</div>')


def frow(ic, title, sub, end="chevron", new=False, extra="", style="", full=False):
    """A row of a layer's sheet; [full]: its separator goes edge to edge (under the top row and under Opacité)."""
    e = f'<span class="fc">{icon(end)}</span>' if end else ""
    st = f' style="{style}"' if style else ""
    cls = "frow" + (" new" if new else "") + (" full" if full else "")
    return (f'<div class="{cls}"{st}><span class="fi">{icon(ic)}</span><div><div class="ft">'
            f'{esc(title)}</div><div class="fs">{esc(sub)}</div></div>{e}{extra}</div>')


def opacity_block(percent, frac, full=True):
    w = 354.6 * frac
    return (f'<div class="opa{" full" if full else ""}"><span class="ol">Opacité</span><span class="op">{percent}{NB}%{icon("edit")}</span>'
            f'<div class="sld"><div class="a1" style="width:{w - 6:.1f}px"></div>'
            f'<div class="t1" style="left:{w - 2:.1f}px"></div><div class="i1" style="left:{w + 6:.1f}px"></div>'
            f'<div class="d1"></div></div></div>')


def order_row(rank, count):
    return (f'<div class="frow"><span class="fi">{icon("up")}</span><div><div class="ft">Ordre</div>'
            f'<div class="fs">{rank} sur {count}</div></div><span class="a" style="right:62px;top:16px;color:#3D4D54">'
            f'{icon("up")}</span><span class="a" style="right:14px;top:16px;color:#3D4D54">{icon("down")}</span>'
            f'</div>')


# ---------------------------------------------------------------------------------------------------------------
# Screens
# ---------------------------------------------------------------------------------------------------------------

SCREENS_LIST = []
KINDS = {"Aujourd'hui": "cur", "Proposé": "new", "Retenu": "reco", "Non retenu": "off", "Recommandé": "reco",
         "Variante": "alt", "Approché": "warn", "Déconseillé": "warn", "Exemple": "src", "Dessiné": "src",
         "Capture": "src"}
LABELS = ("Retenu", "Non retenu", "Recommandé", "Variante")


def screen(name, title, tags, body, caption, group):
    assert tags[0] in ("Aujourd'hui", "Proposé"), f"{name}: first tag {tags[0]}"
    num = name.split("-")[0]
    SCREENS_LIST.append({"num": num, "name": name, "title": title, "tags": tags, "body": body, "cap": caption,
                         "group": group})


ANSWER = re.compile(r"\*\*Réponse \((\d{4}-\d{2}-\d{2})\) : ([A-Z])\.")


def question_choices():
    """For each question of questions.md: the user's answer, from its line « **Réponse (2026-12-09) : B.** » (the
    date of the page of choices), if it has one; and its first choice, my recommendation, which counts until the
    question is answered."""
    answer, first, current = {}, {}, None
    for line in open(os.path.join(OUT, "questions.md"), encoding="utf-8"):
        m = re.match(r"\*\*(\d+)\.", line)
        if m:
            current = m.group(1)
        m = re.match(r"- \*\*([A-Z])\.", line)
        if m and current and current not in first:
            first[current] = m.group(1)
        m = ANSWER.match(line)
        if m and current:
            answer[current] = m.group(2)
    return answer, first


def choice_label(q, x, answer, first):
    """« Retenu » or « Non retenu » for a question the user answered, « Recommandé » or « Variante » for the others."""
    if q in answer:
        return "Retenu" if answer[q] == x else "Non retenu"
    return "Recommandé" if first[q] == x else "Variante"


CHOICE = re.compile(r"Q(\d+)-([A-Z])")
# A choice of the layers session (p41-couches) that an image of this session shows: « Couches Q21-B », choice B of
# its question 21, with the user's answer to it as the main session passed it on (2026-12-12: « a, un seul groupe »).
EXT_CHOICE = re.compile(r"Couches Q(\d+)-([A-Z])")
EXT_ANSWER = {"21": "A"}


def ext_label(q, x):
    """« Retenu » or « Non retenu » for a choice of the layers session (all those shown here are answered)."""
    return None if q not in EXT_ANSWER else "Retenu" if EXT_ANSWER[q] == x else "Non retenu"


def tagline(tags):
    """One rule for every image: what it is (Aujourd'hui or Proposé); then each choice it shows, with its letter:
    after « Retenu » the user's answers, after « Non retenu » the other choices of the questions answered; for the
    questions not answered yet, after « Recommandé » my recommendation (their first choice), after « Variante » the
    others; a choice of the layers session (« Couches Q21-A ») after « Retenu » or « Non retenu », as the user
    answered it; then how it is made (Capture, Approché, Dessiné, Exemple)."""
    answer, first = question_choices()
    assert not any(re.fullmatch(r"Q\d+", t) or t in LABELS for t in tags), tags
    groups = {k: [] for k in LABELS}
    for t in tags:
        m = CHOICE.fullmatch(t)
        if m:
            groups[choice_label(*m.groups(), answer, first)].append(t)
        m = EXT_CHOICE.fullmatch(t)
        if m:
            assert ext_label(*m.groups()), t
            groups[ext_label(*m.groups())].append(t)
    seq = [tags[0]]
    for k in LABELS:
        seq += [k] + groups[k] if groups[k] else []
    seq += [t for t in tags[1:] if not CHOICE.fullmatch(t) and not EXT_CHOICE.fullmatch(t)]
    out = []
    for t in seq:
        k = next((v for key, v in KINDS.items() if t.startswith(key)), "src")
        out.append(f'<span class="tag {k}">{esc(t)}</span>')
    return "".join(out)


def capture_img(name):
    """A capture of the app as it is (real_maps.today_shots: only those which show no IGN SCAN 25)."""
    return f'<img class="full" src="img/cap-{name}.jpg" alt="">'


def recomposed_img(name):
    """A capture whose map, above its panel, is redrawn on free maps (real_maps.today_shots, recompose)."""
    return f'<img class="full" src="img/rc-{name}.jpg" alt="">'


# The group « Calculées par ToolMap » in catalogue-base.png (dp): its header, the top of its two rows (each white
# from there; real_maps.catalogue_base).
CAT_HEAD, CAT_ROW1, CAT_ROW2 = 1381 / 2.625, 1539 / 2.625, 1741 / 2.625
# The group « Données ouvertes » in catalogue-base-A.png (question 21 A of the layers session, retained), the list
# scrolled by 202 px as theirs: its header, the tops of its four rows (68, 84, 76 and 76 dp).
CAT_A_HEAD = (1381 - 202) / 2.625
CAT_A_ROWS = [(t - 202) / 2.625 for t in (1539, 1720, 1943, 2145)]
SENTENCE_A = "Visible à partir du zoom 13, sur les pentes dès 35° des versants NW à E seulement."
APPROX_IGN = ("<span class=w>Carte calculée sur des cartes libres : SnowBase Map telle que la capture la dessine à "
              "toutes les altitudes, IGN Pentes posée dessus à son opacité, pixel par pixel (sa couverture et ses "
              "couleurs tirées des captures sans elle et à 100 %, retirées le 2026-12-09) ; pentes et versants tirés du relief Terrarium, "
              "pas de celui de l'application.</span>")


def build():
    SCREENS_LIST.clear()
    g1 = "Aujourd'hui : captures de l'application 0.4.293, sur des cartes libres"
    g2 = "Le panneau « Conditions d'affichage » (questions 1 et 2)"
    g3 = "La couche « Risque d'avalanche » (questions 3, 4, 5, 13, 17, 18 et 19)"
    g4 = "IGN Pentes, SnowBase Map et « Rando Hiver » selon le bulletin (questions 6 à 8)"
    g5 = "Où l'on règle et où l'on trouve (questions 9, 13, 18 et 20)"
    g6 = "Zone et saison (questions 10 à 12)"
    g7 = "Petites décisions (questions 14 et 15)"
    g8 = "Masquer le bandeau du risque (questions 35 et 36)"

    # --- Today -------------------------------------------------------------------------------------------------
    screen("01-actuel-carte", "« Rando Hiver » au zoom 14", ["Aujourd'hui", "Q6-C", "Capture"],
           phone(capture_img("rando-hiver-z14-snowbase-toutes-altitudes")),
           "Capture de l'émulateur près d'Argentière, sur des cartes libres : SnowBase Map réglée à toutes les "
           "altitudes, qui couvre tout ce qui est dessous. Du dessus vers le dessous : <b>IGN Pentes (montagne)</b> "
           "à 30 % dès le zoom 13, <b>Traces_ski_yeti_api</b> (traits bleus), <b>Pistes Layer</b>, <b>SnowBase "
           "Map</b> (dans le favori, au-dessus de 1550 m seulement), puis le fond du favori, IGN SCAN 25 "
           "Touristique, qu'aucune image ne montre plus (règle du 2026-12-09) : les aperçus mettent OpenStreetMap à "
           "sa place. Toutes les cartes proposées partent de cette capture ; le centre (anneau) est à 1854 m, sur "
           "une pente de 35° tournée au SW.", g1)
    screen("01-actuel-conditions", "Conditions d'affichage", ["Aujourd'hui", "Capture", "Approché : carte"],
           phone(recomposed_img("conditions-zoom-altitude-et-ou")),
           "Capture conditions-zoom-altitude-et-ou (capture retirée le 2026-12-09, gardée par l'historique git) : un "
           "calque avec un zoom et une altitude réglés : pastilles en gras « dès 12 », « dès 1550 m », "
           "barres, repère brun du centre, ET / OU et la phrase (seulement quand un zoom et une altitude sont "
           "réglés). La barre du bas et + − ⇄ remontent au-dessus du panneau ; aucun onglet allumé. "
           "<span class=w>Carte refaite sur des cartes libres : SnowBase Map au-dessus de 1550 m, blanc dessous, où "
           "la session n'a pas pu charger le fond du favori (OpenStreetMap dans les aperçus) ; IGN Pentes à "
           "30 %. Le panneau et le reste : la capture.</span>", g1)
    screen("01-actuel-calques", "Cartes et calques", ["Aujourd'hui", "Q8-C", "Capture"],
           phone(capture_img("cartes-et-calques-rando-hiver-modifie")),
           "Capture : le favori « Rando Hiver », OpenStreetMap ajoutée à la place d'IGN SCAN 25 Touristique (la "
           "capture du favori tel quel, cartes-et-calques-rando-hiver, capture retirée le 2026-12-09, montrait le "
           "SCAN 25) ; il devient « Rando Hiver (modifié) · 5 cartes », "
           "puce en pointillé avec un point, « Ajoutée depuis le favori » sous OpenStreetMap, « Mettre à jour » et "
           "« + Nouveau… ». L'onglet Cartes n'est allumé que pendant que cette liste ou une fiche est ouverte.",
           g1)
    screen("01-actuel-fiche", "Fiche d'IGN Pentes (montagne)", ["Aujourd'hui", "Q6-C", "Capture",
                                                                 "Approché : carte"],
           phone(recomposed_img("fiche-ign-pentes")),
           "Capture fiche-ign-pentes (capture retirée le 2026-12-09, gardée par l'historique git) : actif au zoom "
           "14, visible à partir du zoom 13, opacité 30 %, « À partir du zoom 13 · toutes altitudes ». <span "
           "class=w>Carte refaite sur des cartes libres, comme dans le favori : SnowBase Map au-dessus de 1550 m, "
           "blanc dessous, où la session n'a pas pu charger le fond du favori (OpenStreetMap dans les aperçus) ; IGN "
           "Pentes à 30 %. La fiche et le reste : la capture.</span>", g1)

    # --- Q1 and Q14: the panel ---------------------------------------------------------------------------------
    items = [("landscape", "Pente", "de 0° à 60° et +"), ("explore", "Orientation", "les 8 versants"),
             ("public", "Zone", "pays, massif ou zone de Croquis"), ("event", "Saison", "d" + Q + "une date à l"
                                                                                      + Q + "autre"),
             ("snow", "Neige du bulletin", "au-dessus de la limite du jour")]
    menu = ('<div class="menu" style="left:16px;bottom:49px;width:270px">'
            + "".join(f'<div class="it">{icon(i)}<span>{esc(t)}<span class="sub">{esc(s)}</span></span></div>'
                      for i, t, s in items) + '</div>')
    p = cond_panel("IGN Pentes (montagne)", zoom_row(13) + altitude_rows(None))
    screen("02-A-ajout", "A · « Ajouter une condition »", ["Proposé", "Q1-A"],
           phone(dock(p) + menu, "rh.jpg"),
           "Le panneau d'<b>IGN Pentes (montagne)</b> de « Rando Hiver », tel qu'aujourd'hui (zoom « dès 13 », "
           "altitude « toutes », donc ni ET / OU ni phrase), plus le bouton <b>Ajouter une condition</b> (bouton "
           "texte avec « + », le même sur tous les aperçus) et sa liste. "
           "Rien n'est encore ajouté : la carte ne change pas. « Neige du bulletin » n'est proposée que si les "
           "bulletins sont réglés (07-cle). Le bouton est nouveau : marqué en vert ; sa liste ne l'est pas, elle "
           "n'existe que par lui. La pente en degrés, toujours (question 2).", g2)

    rows_a = (zoom_row(13) + altitude_rows(None) + slope_rows(35)
              + aspect_row(["NW", "N", "NE", "E"], "NW à E"))
    p = cond_panel("IGN Pentes (montagne)", rows_a, SENTENCE_A)
    screen("02-A-panneau", "A · Pente et orientation ajoutées", ["Proposé", "Q1-A", "Q2-B", "Approché : carte"],
           phone(dock(p), "rh-ign-conditions.jpg"),
           "Pente « dès 35° » et Orientation « NW à E » ajoutées ; ✕ les retire. Le zoom et une autre condition "
           "étant réglés, ET / OU et la phrase apparaissent, comme aujourd'hui avec l'altitude. La carte suit tout "
           "de suite : IGN Pentes ne reste que sur ces pentes, calculées sur le relief Terrarium comme les bandes "
           "d'altitude. Repères bruns : pente et versant du centre (35°, SW). Lignes nouvelles marquées en vert. "
           "En degrés, quel que soit Réglages ▸ Unités ▸ « Unité de pente », qui ne vaut plus que pour les profils "
           "et les itinéraires (question 2, B). " + APPROX_IGN, g2)

    # In percent: choice A of question 2, not retained (02-A-pourcents).
    rows_pc = (zoom_row(13) + altitude_rows(None) + slope_rows(35, "pct")
               + aspect_row(["NW", "N", "NE", "E"], "NW à E"))
    sentence_pc = f"Visible à partir du zoom 13, sur les pentes dès 70{NB}% des versants NW à E seulement."
    dlg_body = ('<div style="display:flex;gap:16px"><div class="fld focus" style="flex:1"><span class="fl">De</span>'
                '35<span class="caret"></span></div><div class="fld" style="flex:1"><span class="ph">À</span></div>'
                '</div><div class="help">0 à 60° · vide = sans limite</div>')
    # The keyboard takes the bottom 337 dp: the window above it shrinks to 577 dp, the panel keeps its height and
    # pushes the bar up to the top; the map has no room left (capture dialogue-zoom-du-calque: same rule, shorter
    # panel, so some map stays).
    lifted = ('<div class="a" style="left:0;top:0;width:411px;height:577px;overflow:hidden">'
              '<img src="img/nav.png" style="width:411px;height:76.2px;display:block" alt="">'
              '<div style="height:12.2px;background:#d8dde0 url(img/rh-ign-conditions.jpg) 0 -800px/411px 914px">'
              '</div>' + cond_panel("IGN Pentes (montagne)", rows_a, SENTENCE_A,
                                    body_style="height:432px;overflow:hidden") + '</div>')
    screen("02-A-dialogue", "A · Saisie de la pente", ["Proposé", "Q1-A", "Q2-B", "Approché : carte"],
           phone(lifted + scrim_dialog("Pente du calque", dlg_body, ["Annuler", "OK"], 161)
                 + '<img class="kbd" src="img/clavier.png" alt="">'),
           "Le crayon de la pastille ouvre la même fenêtre que « Zoom du calque » (capture "
           "dialogue-zoom-du-calque, capture retirée le 2026-12-09 ; mêmes place et taille : 320 × 255 dp, 161 dp "
           "du haut) : De / À, aide « 0 à "
           "60° · vide = sans limite », Annuler / OK en bleu foncé. En degrés, toujours (question 2) : on tape un "
           "nombre entier de degrés, gardé tel quel (spec, § 4.1). Le clavier numérique (pièce de cette "
           "capture) réduit l'écran : le panneau remonte au-dessus de lui avec la barre du bas, comme dans la "
           "capture ; plus haut que celui de la capture, il ne laisse plus de place à la carte, et sa fin (ET / OU, "
           "phrase) défile sous le clavier. Le voile (noir à 60 %, comme celui des dialogues de l'application) "
           "couvre tout sauf le clavier. Ce que l'image suppose, déduit du code sans essai sur l'émulateur : la "
           "fenêtre se réduit au-dessus du clavier comme dans la capture, le panneau s'arrête au-dessus de lui et "
           "son contenu défile (colonne à verticalScroll de DisplayConditionsPanel.kt).", g2)

    p = cond_panel("IGN Pentes (montagne)", rows_pc, sentence_pc)
    screen("02-A-pourcents", "A · En pourcents (question 2, non retenu)", ["Proposé", "Q1-A", "Q2-A",
                                                                          "Approché : carte"],
           phone(dock(p), "rh-ign-conditions.jpg"),
           "Non retenu (question 2, A) : la pente aurait suivi Réglages ▸ Unités ▸ <b>Unité de pente</b>, réglé "
           "d'office sur « Pourcents (%) » : pastille « dès 70 % », barre « 0 % … 173 % et + », phrase et saisie en "
           "pourcents (35° = 70 %, 60° = 173 %), et de même les légendes de la couche de risque et d'IGN Pentes. "
           "Retenu (B) : toujours en degrés (02-A-panneau) ; le réglage ne vaut plus que pour les profils et les "
           "itinéraires.", g2)

    zone_row = ('<div class="row new" style="height:62px"><div class="lb">Zone</div>' + pill("partout")
                + f'<span class="rs" style="color:#3D4D54">{icon("chevron")}</span></div>')
    season_row = ('<div class="row new" style="height:62px"><div class="lb">Saison</div>' + pill("toute l" + Q + "année")
                  + f'<span class="rs" style="color:#3D4D54">{icon("chevron")}</span></div>')
    snow_row = ('<div class="row new" style="height:62px"><div class="lb">Neige du bulletin</div>' + pill("non suivie")
                + '</div>')
    rows_b = (zoom_row(13) + altitude_rows(None) + slope_rows(35, remove=False).replace(
        f'<span class="rm">{icon("close")}</span>', f'<span class="rs">{icon("reset")}</span>')
              + aspect_row(["NW", "N", "NE", "E"], "NW à E").replace(
        f'<span class="rm" style="top:46px">{icon("close")}</span>',
        f'<span class="rs" style="top:46px">{icon("reset")}</span>') + zone_row + season_row + snow_row)
    p = cond_panel("IGN Pentes (montagne)", rows_b, None, add=False,
                   body_style="height:546px;overflow:hidden")
    p = p.replace('<div class="cp">', '<div class="cp"><div class="a" style="right:3px;top:64px;width:4px;'
                  'height:300px;border-radius:2px;background:#B7C6CC;z-index:2"></div>', 1)
    screen("03-B-panneau", "B · Toutes les lignes, toujours", ["Proposé", "Q1-B", "Approché : carte"],
           phone(dock(p), "rh-ign-conditions.jpg"),
           "Mêmes réglages et même carte que A. Les sept conditions sont toujours là, réglées ou non (↺ remet une "
           "ligne à « toutes ») : rien à chercher, mais le panneau monte presque jusqu'aux pastilles et défile "
           "(barre à droite) ; ET / OU et la phrase sont plus bas, hors de l'écran. Les cinq lignes nouvelles "
           "marquées en vert.", g2)

    chips_c = ('<div class="chipr" style="padding-top:14px">'
               '<span class="chip">Zoom dès 13</span><span class="chip">Altitude toutes</span>'
               '<span class="chip new">Pente dès 35°</span><span class="chip on new">Orientation NW à E</span>'
               '<span class="chip new">Zone partout</span><span class="chip new">Saison toute l' + Q + 'année</span>'
               '<span class="chip new">Neige non suivie</span></div>')
    p = cond_panel("IGN Pentes (montagne)", chips_c + aspect_row(["NW", "N", "NE", "E"], "NW à E"), SENTENCE_A,
                   add=False)
    screen("04-C-panneau", "C · Une puce par condition", ["Proposé", "Q1-C", "Approché : carte"],
           phone(dock(p), "rh-ign-conditions.jpg"),
           "Mêmes réglages et même carte que A. Les conditions en puces ; la puce touchée (Orientation) ouvre sa "
           "ligne dessous. Panneau court, mais deux gestes pour changer une valeur, et Zoom et Altitude ne sont plus "
           "à leur place d'aujourd'hui. Puces et ligne nouvelles marquées en vert.", g2)

    # --- Q2, Q5, Q7, Q12: the risk layer ----------------------------------------------------------------------
    caps = {
        "B": "Crème, jaune, orange, rouge, violet sombre : aucun vert, la couleur fonce du 1 au 5. Pentes de 30° et "
             "plus seulement, la pente minimale par défaut (réglable de 25° à 35° : question 4, C ; "
             "06-pente-minimale), fortes sur les versants du bulletin (NW à E), pâles ailleurs. La légende se pose "
             "<b>sous les trois pastilles</b>, à la place et dans le style du bandeau d'alerte « Arrivée … "
             "Compris » : + − ⇄ et le bas de la carte restent libres. Son action <b>Bulletin</b> (votre réponse "
             "à la question 19 ; « Détails » dans les aperçus jusqu'à la huitième version) ouvre le bulletin du "
             "massif (06-bulletin), dont la ligne « Bulletin "
             "complet » mène à la page du lien (question 18). Dans la légende, les niveaux du bulletin (2 et 3) en couleur pleine cerclée ; les "
             "niveaux absents, leur couleur mêlée à 62 % de blanc, chiffre sombre, fin filet.",
        "A": "Les couleurs du bulletin européen : le 1 vert-jaune se lit « sans danger », le 2 jaune pur se voit mal "
             "sur la neige claire de SnowBase Map. Le 5 en damier rouge et noir, comme sur l'échelle européenne. Dans "
             "la légende, une case pâlie garde sa teinte mais prend la clarté d'un niveau plus bas : le 4 et le 5 "
             "absents (rose) celle du 3 présent (orange, contraste 1,08:1), le 2 absent celle du 1 présent (1,11:1) ; "
             "le 5 absent est un damier rose et gris (planche 05-cases).",
        "C": "Un rouge de plus en plus fort : le 2 et le 3 se distinguent mal, surtout sous IGN Pentes. Dans la "
             "légende, une case pâlie prend la couleur d'un niveau plus bas : le 5 absent a celle du 2 présent "
             "(contraste 1,0:1), le 4 absent en est proche (1,1:1) ; seul l'anneau dit quels niveaux sont au "
             "bulletin.",
    }
    names = {"B": "Échelle chaude, sans vert", "A": "Échelle européenne (EAWS)", "C": "Une seule couleur"}
    for key, tag in (("B", ["Proposé", "Q3-B", "Q4-C", "Q5-A", "Q13-A", "Q19-A", "Approché : carte"]),
                     ("A", ["Proposé", "Q3-A", "Approché : carte"]), ("C", ["Proposé", "Q3-C", "Approché : carte"])):
        screen(f"05-{key}-couleurs", f"Q3 {key} · {names[key]}", tag,
               phone(risk_banner(key), f"rh-risque-{key}.jpg"),
               caps[key] + " Bulletin d'exemple : Mont-Blanc, 3 au-dessus de 2200 m, 2 en dessous, versants NW à E.",
               g3)
    def chips_board(dark):
        """The planche of the chips on one banner: for each scale, the five levels in the bulletin, then absent."""
        rows = []
        for key in ("B", "A", "C"):
            rows.append(f'<div class="ps">{key} · {esc(names[key])}</div>')
            for label, present in (("au bulletin", (1, 2, 3, 4, 5)), ("absents", ())):
                rows.append(f'<div class="pr"><span class="pk">{label}</span>'
                            f'{level_chips(SETS[key], present=present, checker5=key == "A", dark=dark)}</div>')
        title = "Thème sombre · bandeau #0E4F4B" if dark else "Thème clair · bandeau #D3EEEC"
        return f'<div class="ban pl{" dark" if dark else ""}"><div class="b1">{title}</div>{"".join(rows)}</div>'

    screen("05-cases", "Q3 · Les cases des niveaux, au bulletin et absents", ["Proposé", "Q3-B", "Q3-A", "Q3-C",
                                                                              "Dessiné : planche"],
           f'<div class="board">{chips_board(False)}{chips_board(True)}</div>',
           "Les cases de la légende à leur taille (34 × 19 dp), sur le bandeau clair puis sur le sombre ; pour "
           "chaque échelle, les cinq niveaux au bulletin, puis absents. <b>Au bulletin</b> : couleur pleine, anneau "
           "de 2 dp (#122027 en clair, #DDE7EA en sombre), chiffre #122027 s'il y fait 4,5:1 au moins, sinon blanc, "
           "sinon noir : blanc sur le 4 et le 5 de B (5,09:1 et 12,45:1), noir sur le 4 de A (5,25:1) et sur le 5 de "
           "C (4,87:1), blanc cerné de noir sur le damier du 5 de A (aucune couleur ne fait 4,5:1 à la fois sur son "
           "rouge et sur son noir). <b>Absents</b> : couleur mêlée à 62 % de blanc, filet de 1 dp, chiffre #122027 "
           "(6,21:1 au moins, sur le gris #9E9E9E du damier de A). En clair, une case absente se voit à peine sur le "
           "bandeau : 1,01 à 1,84:1, 2,20:1 pour ce gris, 1,16:1 pour le filet du 1 de B ; c'est son filet et son "
           "chiffre qui la montrent. En sombre, elle se voit : 4,18:1 au moins, 3,50:1 pour ce gris. Pâlie, une case "
           "prend la clarté d'un niveau plus bas (parfois sa couleur, dans B et C) : c'est l'anneau qui dit qu'un "
           "niveau est au bulletin.", g3)
    screen("05-E-couleurs", "Q3 E · Méthode de réduction", ["Proposé", "Q3-E", "Déconseillé", "Approché : carte"],
           phone(banner("Pentes trop raides pour le niveau", [
               ("b2", f"Mont-Blanc · 3 au-dessus de 2200{NB}m, 2 en dessous"),
               ("b3", "Rouge au-delà de 35° au niveau 3 et de 40° au niveau 2 sur les versants NW à E, de 40° et "
                      "45° ailleurs")]),
                 "rh-risque-E.jpg"),
           "Rouge seulement au-delà de la pente limite du niveau, la règle de la spécification (§ 5.10) : 2 : 40°, "
           "3 : 35°, 4 : 30° sur les versants signalés, 5° de plus ailleurs. Ici : 35° (niveau 3) ou 40° (niveau 2) "
           "de NW à E, 40° ou 45° ailleurs. Déconseillé : tout ce qui n'est pas rouge paraît permis, et ToolMap "
           "ferait la méthode à la place de l'utilisateur.", g3)
    screen("05-Q4B-versants", "Q4 B · Seulement les versants du bulletin", ["Proposé", "Q4-B", "Approché : carte"],
           phone(risk_banner("B"), "rh-risque-versants.jpg"),
           "La question 4, pas la 3 : les couleurs de 05-B (Q3 B), sans les autres versants. La carte est plus "
           "lisible, mais une pente raide tournée au sud reste sans couleur et peut se lire « sans danger ».", g3)

    def morning_banner(line3):
        return banner("Risque d" + Q + "avalanche · Mont-Blanc",
                      [("b2", f"2 ce matin · 3 dès 12:00 au-dessus de 2200{NB}m · surtout NW à E"),
                       ("b3", line3)],
                      level_chips(SETS["B"]))

    screen("05-Q5B-heure", "Q5 B · Le niveau de l'heure, ici à 10:00", ["Proposé", "Q5-B", "Approché : carte"],
           phone(morning_banner(f"Météo-France, 8 déc. à 16:00 · à 10:00 · {warn_line()}"),
                 "rh-risque-matin.jpg"),
           "La carte de l'heure : le 2 du matin partout à 10:00 ; à 12:00, elle passe au 3 au-dessus de 2200 m (la "
           "carte de 05-B). Juste à l'heure dite, mais elle change pendant la course : on peut partir sur une carte "
           "jaune et arriver dans une carte orange, sans l'avoir regardée. Dans la légende, les deux niveaux du "
           "bulletin du jour sont cerclés, 2 et 3, comme dans toutes les images : l'anneau dit le bulletin, pas "
           "l'heure ; la ligne « 2 ce matin · 3 dès 12:00 au-dessus de 2200 m » dit quand le 3 vient sur la carte.",
           g3)
    screen("05-Q5C-matin", "Q5 C · Le niveau du matin, toute la journée", ["Proposé", "Q5-C", "Approché : carte"],
           phone(morning_banner(f"Météo-France, 8 déc. à 16:00 · l{Q}après-midi : voir le bulletin · "
                                + warn_line()), "rh-risque-matin.jpg"),
           "La même carte qu'en B à 10:00, mais toute la journée : le 3 de l'après-midi n'est que dans le bandeau "
           "(cerclé, comme tout niveau du bulletin, et dans la ligne « 3 dès 12:00 au-dessus de 2200 m ») et dans le "
           "bulletin. La carte sous-estime alors le risque l'après-midi.", g3)
    screen("05-Q19B-details", "Q19 B · L'action du bandeau nommée « Détails »", ["Proposé", "Q19-B",
                                                                              "Approché : carte"],
           phone(risk_banner("B", action="Détails"), "rh-risque-B.jpg"),
           "Non retenu, gardé pour mémoire (question 19 : « a, nommée « Bulletin » », le 2026-12-12) : la carte et "
           "le bandeau de 05-B-couleurs, l'action sous le nom qu'elle avait dans les aperçus jusqu'à la huitième "
           "version, <b>Détails</b> (le bandeau n'existe pas encore dans l'application) ; image redessinée sur des "
           "cartes libres. Elle ouvrait le même bulletin du massif (06-bulletin). « Détails » disait qu'il y a plus "
           "à lire et se confondait avec « Plus ▸ Détails » de la fiche du calque ; « Bulletin » (A, retenu, toutes "
           "les autres images du bandeau) dit ce qui s'ouvre. Même place, même couleur (#163A4A). Bulletin "
           "d'exemple. "
           + APPROX_IGN, g3)

    fiche_risk = (
        '<div class="sheet">' + head("Risque d" + Q + "avalanche", "Rando Hiver (modifié) · 1re carte sur 6",
                                     back=True)
        + '<div class="top1"><img src="img/vignette-risque-grande.png" alt=""><div><div class="tt">Actif au zoom 14'
          '</div><div class="ts">Visible à tous les zooms</div></div><span class="sw" style="top:33px"></span></div>'
        + frow("warning", "Bulletin du Mont-Blanc", f"3 au-dessus de 2200{NB}m, 2 en dessous · 8 déc. à 16:00",
               new=True, full=True)
        + opacity_block(100, 1.0, full=False)
        + frow("tune", "Conditions d" + Q + "affichage", "Tous les zooms · toutes altitudes", full=True)
        + frow("palette", "Couleurs", "Échelle chaude, sans vert · normal", new=True)
        + frow("landscape", "Pente minimale", "30° · les pentes plus douces restent sans couleur", new=True)
        + order_row("1re", 6)
        + frow("more", "Plus", "Détails · mettre à jour · ne plus afficher") + '<div class="end"></div></div>')
    screen("06-fiche-risque", "La fiche de la couche", ["Proposé", "Q4-C", "Approché : carte"],
           phone(risk_banner("B") + fiche_risk, "rh-risque-B-cartes.jpg"),
           "La fiche d'un calque comme aujourd'hui (01-actuel-fiche), pour la couche ajoutée en tête de « Rando "
           "Hiver » (le favori est alors « modifié »). Lignes nouvelles, marquées en vert : <b>Bulletin du "
           "Mont-Blanc</b> (ouvre 06-bulletin), le jeu de couleurs dans « Couleurs » (question 3), et <b>Pente "
           "minimale</b> (question 4, C) : 30° par défaut, de 25° à 35° ; la ligne ouvre 06-pente-minimale. "
           "Séparateurs comme dans la fiche réelle : d'un bord à l'autre sous la ligne du haut et sous "
           "l'Opacité, à 16 dp du bord ailleurs. La fiche monte jusqu'à 183 dp : elle passe sur le bandeau de la "
           "couche (128,4 à 255,4 dp), comme aujourd'hui toute feuille sur les bandeaux du haut de la carte, et on "
           "n'en voit plus que le titre et les chiffres ; il revient en entier quand elle se ferme. Sa ligne Bulletin "
           "en redit l'essentiel.", g3)

    # « Pente minimale »: a slider of 25° to 35° by steps of 1°, a tick per degree, 30° by default. Its track is the
    # slider of Opacité (opacity_block) at the width of the dialog (272 dp): the thumb, a bar of 4 x 44 dp, 6 dp of
    # gap to each track; the ticks 8 dp in from the ends, the thumb on the same places.
    def degree_slider(value, lo=25, hi=35, width=272.0):
        x = lambda d: 8 + (width - 16) * (d - lo) / (hi - lo)
        t = x(value)
        ticks = "".join(f'<i style="left:{x(d):.1f}px;background:{"var(--sec)" if d < value else "var(--pet)"}"></i>'
                        for d in range(lo, hi + 1) if d != value)
        return (f'<div class="dsl"><div class="a1" style="width:{t - 6:.1f}px"></div>'
                f'<div class="i1" style="left:{t + 6:.1f}px"></div>{ticks}'
                f'<div class="t1" style="left:{t - 2:.1f}px"></div></div>')

    minimum = ('<div class="tx">Les pentes plus douces restent sans couleur, quel que soit le bulletin.</div>'
               '<div class="dval" style="margin-top:14px">30°</div>' + degree_slider(30)
               + '<div class="dsc"><span>25°</span><span>35°</span></div>'
               '<div class="help" style="margin-left:0">Un pas de 1° · 30° par défaut</div>')
    screen("06-pente-minimale", "C · Régler la pente minimale", ["Proposé", "Q4-C", "Q17-A", "Approché : carte"],
           phone(risk_banner("B") + fiche_risk + scrim_dialog("Pente minimale", minimum, ["Annuler", "OK"]),
                 "rh-risque-B-cartes.jpg"),
           "La ligne <b>Pente minimale</b> de la fiche (06-fiche-risque) ouvre cette fenêtre : la réponse C à la "
           "question 4, « pente minimale réglable ». Un curseur de 25° à 35°, une coche par degré, la valeur en "
           "grand au-dessus ; 30° par défaut. OK l'applique à la couche, Annuler la laisse. Les pentes plus douces "
           "restent sans couleur, et la légende le redit : « Pentes de 28° et plus » si l'on choisit 28°. Le "
           "curseur est celui de l'Opacité de la fiche (Material 3), à la largeur de la fenêtre ; fenêtre centrée "
           "comme celles de l'application, sous le voile noir à 60 %. Votre réponse à la question 17, le "
           "2026-12-12 : « a, oui, le curseur convient ».", g3)

    # Choice B of question 17, an example: the minimum typed, as « Zoom du calque » and the slope of 02-A-dialogue.
    # With the keyboard (337.1 dp), the box of the maps panel (MapScreen.kt: safeDrawingPadding, then 12 dp) ends
    # 12 dp above it; the sheet keeps 65.3 dp under it for the bar and its gap, so it runs from 12 to 499.6 dp and its
    # rows below are cut; the bar (its 53.3 dp without the gesture strip) sits on the keyboard, from 523.6 dp; the
    # dialog is centred in the 576.9 dp above the keyboard (the capture dialogue-zoom-du-calque: 161 + 255 / 2).
    typed = ('<div class="tx">Les pentes plus douces restent sans couleur, quel que soit le bulletin.</div>'
             '<div class="fld focus" style="margin-top:20px"><span class="fl">Dès</span>30<span class="caret"></span>'
             '</div><div class="help">25 à 35° · 30° par défaut</div>')
    squeezed = fiche_risk.replace('<div class="sheet">', '<div class="sheet" style="top:12px;bottom:414.4px">', 1)
    assert squeezed != fiche_risk
    bar_up = ('<div class="a" style="left:0;top:523.6px;width:411px;height:53.3px;'
              'background:url(img/rh-risque-B-cartes.jpg) 0 -837.8px/411px 914px"></div>')
    screen("06-Q17B-champ", "Q17 B · La pente minimale tapée au clavier", ["Proposé", "Q17-B", "Approché : carte"],
           phone(risk_banner("B") + squeezed + bar_up
                 + scrim_dialog("Pente minimale", typed, ["Annuler", "OK"], centre=288.45)
                 + '<img class="kbd" src="img/clavier.png" alt="">', "rh-risque-B-cartes.jpg"),
           "Non retenu, gardé pour mémoire (question 17 : « a, oui, le curseur convient », le 2026-12-12) : "
           "l'exemple de la variante B (« à revoir »), la pente minimale tapée au clavier, "
           "dans la fenêtre de « Zoom du calque » et de la saisie de la pente (02-A-dialogue) : un seul champ, "
           "« Dès », un nombre entier de degrés, de 25 à 35 (30° par défaut) ; OK l'applique, Annuler la laisse. "
           "Rien à faire glisser, mais le clavier cache plus du tiers de l'écran (337 dp sur 914). Ce que l'image suppose, déduit du code "
           "sans essai sur l'émulateur : la fiche est posée dans une boîte qui s'arrête au-dessus du clavier "
           "(MapScreen.kt, safeDrawingPadding) ; elle va alors du haut de l'écran à 499,6 dp et ses dernières "
           "lignes se cachent ; la barre du bas monte sur le clavier ; la fenêtre se centre au-dessus du clavier, "
           "comme celle de la capture dialogue-zoom-du-calque (capture retirée le 2026-12-09).", g3)

    bulletin = (
        '<div class="sheet">' + head("Bulletin du Mont-Blanc", "Météo-France · risque d" + Q + "avalanche", back=True)
        + '<div style="padding:14px 16px 10px">'
        '<div class="note">Publié le 8 déc. à 16:00 · valable jusqu' + Q + 'au 9 déc. à 16:00</div>'
        '<div style="display:flex;gap:16px;margin-top:12px;align-items:center">'
        f'<div style="flex:none">{rose(["NW", "N", "NE", "E"], 92, None)}</div><div style="flex:1">'
        f'<div style="display:flex;align-items:center;gap:10px;font-size:16.5px;line-height:28px">'
        f'{lvbox(SETS["B"][2], 3)}au-dessus de 2200{NB}m</div>'
        f'<div style="display:flex;align-items:center;gap:10px;font-size:16.5px;line-height:28px">'
        f'{lvbox(SETS["B"][1], 2)}en dessous</div>'
        '<div class="note" style="margin-top:2px">Pentes les plus exposées : NW à E</div></div></div>'
        '<div class="note" style="margin-top:12px"><b style="color:#122027;font-weight:500">Dans la journée :</b> '
        f'2 le matin, 3 l{Q}après-midi au-dessus de 2200{NB}m. La carte montre le plus fort de la journée, 3.</div>'
        f'<div class="note" style="margin-top:8px"><b style="color:#122027;font-weight:500">Neige :</b> dès 1400{NB}m '
        f'au nord, 1800{NB}m au sud.</div>'
        f'<div class="note" style="margin-top:8px"><b style="color:#122027;font-weight:500">Demain :</b> 3, stable.'
        '</div></div>'
        + frow("article", "Bulletin complet", "Le texte de Météo-France, gardé sur ce téléphone")
        + frow("download", "Mettre à jour", "Reçu le 8 déc. à 16:12", end=None) + '<div class="end"></div></div>')
    screen("06-bulletin", "Le bulletin du massif", ["Proposé", "Q5-A", "Q18-A", "Approché : carte"],
           phone(risk_banner("B") + bulletin, "rh-risque-B.jpg"),
           "Le bulletin en clair, heures en HH:mm. « Dans la journée » : la carte garde le niveau le plus fort de la "
           "journée (question 5, A). « Bulletin complet » ouvre le texte entier (06-bulletin-complet). On l'ouvre "
           "par <b>Bulletin</b>, l'action du bandeau (l'image ; le nom retenu à la question 19, « Détails » dans les "
           "aperçus jusqu'à la huitième version), en touchant un "
           "massif ou par la ligne « Bulletin du Mont-Blanc » de la fiche ; ← "
           "revient d'où l'on vient (la carte, ou la fiche). Ouvert depuis la carte, il n'allume aucun onglet de la "
           "barre du bas : Cartes ne s'allume que pendant la liste et les fiches, comme aujourd'hui ; ouvert depuis "
           "la fiche, Cartes reste allumé. La feuille s'arrête à 370 dp : le bandeau de la carte (128,4 à 255,4 dp) "
           "reste visible au-dessus d'elle, sous les pastilles.", g3)

    def part(title, text):
        return f'<h3>{esc(title)}</h3><p>{text}</p>'

    full = (
        '<div class="page"><div class="a" style="left:0;top:0;width:411px;height:24px;overflow:hidden">'
        '<img src="img/reglages-haut.png" style="width:411px;height:88px;display:block" alt=""></div>'
        f'<div class="appbar"><span class="a" style="left:16px;top:20px;display:flex">{icon("back", color="#fff")}'
        '</span><div class="t" style="left:57px;top:9px">Bulletin du Mont-Blanc</div>'
        '<div class="s" style="left:57px;top:35px">Météo-France · bulletin complet</div></div>'
        '<div class="bc"><div style="display:flex;align-items:center;gap:10px;margin:10px 16px 0;font-size:14.5px;'
        f'line-height:22px">{lvbox(SETS["B"][2], 3)}au-dessus de 2200{NB}m{lvbox(SETS["B"][1], 2)}en dessous</div>'
        '<p style="margin-top:6px;color:var(--mut)">Pentes les plus exposées : NW à E · le plus fort de la journée : '
        '3, l' + Q + 'après-midi</p>'
        + part("Départs spontanés", "Avec le réchauffement de l" + Q + "après-midi, coulées et avalanches de taille "
               "moyenne possibles dans les pentes raides au soleil, surtout sous 2500" + NB + "m.")
        + part("Déclenchements provoqués", "Plaques à vent récentes au-dessus de 2200" + NB + "m, sur les versants "
               "nord-ouest à est, près des crêtes, des cols et dans les combes : un seul skieur peut les déclencher. "
               "En dessous, plaques plus rares et plus petites.")
        + part("Stabilité du manteau", "Le vent de sud-ouest de dimanche a formé des accumulations encore mal liées "
               "à la neige ancienne ; elles se stabilisent lentement avec le froid.")
        + part("Neige fraîche", "20 à 30" + NB + "cm à 2000" + NB + "m depuis samedi.")
        + part("Enneigement", "Dès 1400" + NB + "m au nord, 1800" + NB + "m au sud.")
        + part("Météo du 9 déc.", "Nuageux le matin, éclaircies l" + Q + "après-midi ; isotherme 0" + NB + "°C vers "
               "1800" + NB + "m ; vent de nord-ouest modéré en altitude.")
        + part("Tendance", "Le 10 déc. : 3, stable.")
        + '<div style="height:10px"></div>'
        + frow("globe", "Sur meteofrance.com", "La page du bulletin chez Météo-France · réseau nécessaire",
               end="open", full=True)
        + '<div class="src">Bulletin : Météo-France · publié le 8 déc. à 16:00, reçu à 16:12 · gardé 7 jours sur ce '
          'téléphone, lisible hors ligne</div></div>'
        '<img class="a" src="img/barre-gestes.png" style="left:0;top:891.14px;width:411px;height:22.86px" alt="">'
        '</div>')
    screen("06-bulletin-complet", "Le bulletin complet, où mène le lien", ["Proposé", "Q18-A", "Exemple"],
           phone(full),
           "Ce qu'ouvre le lien du bulletin (votre réponse à la question 13 ; question 18, « a, oui, les deux ») : "
           "« bulletin complet » "
           "dans la fenêtre de première activation (16-premiere-fois) et la ligne « Bulletin complet » du bulletin "
           "(06-bulletin). Le texte entier du bulletin du massif du centre, tel que Météo-France le donne (le XML de "
           "son API : résumé, départs spontanés et provoqués, stabilité, neige fraîche, enneigement, météo, "
           "tendance), gardé sur le téléphone avec le bulletin : il se lit hors ligne, 7 jours. <b>Sur "
           "meteofrance.com</b> ouvre dans le navigateur la page du bulletin chez Météo-France (réseau nécessaire), "
           "celle que citait votre demande ; sans bulletin sur le téléphone (pas encore de clé ni de réseau), le "
           "lien de 16 mène droit à cette page. Une page entière, comme Réglages : barre d'état (pièce de la "
           "capture de Réglages), barre de gestes, ← revient d'où l'on vient. Textes d'exemple.", g3)

    screen("06-sans-bulletin", "Pas de bulletin valable", ["Proposé", "Q13-A", "Approché : carte"],
           phone(banner("Bulletin du 7 déc. expiré", [
               ("b2", "Pentes de 30° et plus en gris : aucun niveau sans bulletin valable."),
               ("b3", "Connectez-vous pour le mettre à jour.")], action="Réessayer", cls="grey"),
               "rh-sans-bulletin.jpg"),
           "Bulletin expiré, absent ou illisible : aucune couleur de niveau, les pentes de 30° et plus en "
           "<b>gris</b> uni, sans hachures (dans Croquis, les hachures ont déjà un sens : « Hachures rouges : "
           "Interdit »). Les phrases de la question 13, telles quelles.", g3)

    screen("20-nuit", "Sous le « Mode nuit » du Menu", ["Proposé", "Q13-A", "Approché : carte"],
           phone(risk_banner("B"), "rh-nuit.jpg"),
           "Menu ▸ <b>Mode nuit</b> assombrit les cartes à 60 % ; les traces et les menus restent (AppSettings). Fond : "
           "la carte de 05-B-couleurs, couche de risque comprise, assombrie comme les autres cartes (× 0,40, mesuré "
           "sur la capture rando-hiver-z14-mode-nuit, capture retirée le 2026-12-09) ; pastilles, anneau et + − ⇄ ceux "
           "de cette capture, non "
           "assombris. Le 3 orange reste lisible, le 2 jaune tourne à l'ocre. La légende ne s'assombrit pas.", g3)
    screen("20-sombre", "Thème sombre", ["Proposé", "Q13-A", "Approché : carte"],
           phone(risk_banner("B", dark=True), "rh-sombre.jpg"),
           "En thème sombre, la légende prend les couleurs du thème sombre, comme le bandeau d'alerte : fond #0E4F4B "
           "(secondaryContainer), titre et niveaux #DDE7EA, source #A9BAC1, « Bulletin » #7FD6D1. Pastilles, anneau et "
           "+ − ⇄ : ceux de "
           "la capture conditions-zoom-altitude-sombre (capture retirée le 2026-12-09 ; même lieu, même zoom ; sa boîte "
           "GPS dit « ↑ 1407 m »), + − "
           "⇄ sombres à signe turquoise ramenés à leur place sans le panneau ; la barre du bas est celle de la "
           "capture carte-sombre (#133443, plus sombre que le #163A4A du thème clair). La carte et ses couleurs de "
           "risque ne changent pas.", g3)

    # --- Q3, Q4, Q8 -------------------------------------------------------------------------------------------
    ign_leg = ('<div class="lv ign">' + "".join(
        f'<span class="on" style="background:{c};color:{digit_colour(c)}">{esc(t.format(NB=NB))}</span>'
        for t, c in IGN_LEGEND) + '</div>')
    ign_banner = banner("IGN Pentes · bulletin Mont-Blanc", [
        ("b2", f"Opacité : 75{NB}% sur les versants NW à E au-dessus de 2200{NB}m (niveau 3), 55{NB}% en dessous ; "
               f"30{NB}% ailleurs"),
        ("b3", "Météo-France, 8 déc. à 16:00 · les couleurs disent la pente")], ign_leg)
    ign_pct = ("Légende en degrés, celle d'IGN : 30-35°, 35-40°, 40-45°, 45° et + (question 2). La ligne nomme "
               "l'opacité, comme la fiche (« Opacité … 30 % ») : ses pourcents ne sont pas des pentes. ")
    screen("08-ign-bulletin", "A · IGN Pentes selon le bulletin", ["Proposé", "Q3-D", "Q6-A", "Approché : carte"],
           phone(ign_banner, "rh-ign-bulletin.jpg"),
           "IGN Pentes garde ses couleurs (elles disent la pente) ; le bulletin règle seulement son opacité. Les "
           "autres calques de « Rando Hiver » ne bougent pas ; zoom « dès 13 » inchangé. " + ign_pct + APPROX_IGN, g4)
    screen("08-B-ign-niveaux", "B · IGN Pentes aux couleurs du niveau", ["Proposé", "Q6-B", "Approché : carte"],
           phone(banner("IGN Pentes · bulletin Mont-Blanc", [
               ("b2", f"3 au-dessus de 2200{NB}m, 2 en dessous · surtout NW à E"),
               ("b3", "Météo-France, 8 déc. à 16:00 · les couleurs disent le niveau, non la pente")],
               level_chips(SETS["B"])), "rh-ign-niveaux.jpg"),
           "Les pentes d'IGN Pentes prennent la couleur du niveau, aux opacités de A (75 % sur les versants NW à E "
           "au-dessus de 2200 m, 55 % en dessous, 30 % ailleurs) : la même carte voudrait dire tantôt la pente, "
           "tantôt le risque, et ses quatre classes (30-35°, 35-40°, 40-45°, 45° et +) disparaissent. Le bandeau "
           "dit les niveaux, comme celui de la couche de "
           "risque. <span class=w>Carte calculée comme A, IGN Pentes recoloré là où il dessine.</span>", g4)

    screen("09-neige-actuel", "SnowBase Map aujourd'hui", ["Aujourd'hui", "Q7-B", "Capture", "Approché : carte"],
           phone(recomposed_img("conditions-snowbase")),
           "Capture conditions-snowbase (capture retirée le 2026-12-09, gardée par l'historique git) : dans « Rando "
           "Hiver », SnowBase Map s'affiche à tous les zooms, au-dessus de 1550 m sur tous "
           "les versants. Sans plage de zoom, ni ET / OU ni phrase. <span class=w>Carte refaite sur des cartes "
           "libres : SnowBase Map au-dessus de 1550 m, blanc dessous, où la session n'a pas pu charger le fond du "
           "favori (OpenStreetMap dans les aperçus) ; IGN Pentes à 30 %. Le panneau et le reste : la "
           "capture.</span>", g4)
    snow = ('<div class="row new" style="height:126px"><div class="lb">Neige du bulletin</div>'
            + pill("limite du jour")
            + f'<span class="rm">{icon("close")}</span>'
            '<div class="rnote" style="top:64px"><b>Mont-Blanc, 8 déc. :</b> dès 1400 m au nord, 1800 m au sud, '
            '1600 m à l' + Q + 'est et à l' + Q + 'ouest. Sans bulletin valable : l' + Q + 'altitude ci-dessus, dès '
            '1550 m.</div></div>')
    p = cond_panel("SnowBase Map", zoom_row(None) + altitude_rows(1550) + snow)
    screen("09-neige-propose", "A · SnowBase Map au-dessus de la neige du bulletin",
           ["Proposé", "Q7-A", "Approché : carte"],
           phone(dock(p), "rh-neige.jpg"),
           "La condition <b>Neige du bulletin</b> ajoutée à SnowBase Map (ligne nouvelle, marquée en vert) : sa limite "
           "basse suit l'enneigement du bulletin, versant par versant (1400 m au nord, 1800 m au sud, 1600 m à l'est "
           "et à l'ouest) ; l'altitude « dès 1550 m » reste le repli sans bulletin. <span class=w>Carte calculée sur "
           "des cartes libres : SnowBase Map (capture à toutes les altitudes) au-dessus de la limite, blanc dessous, "
           "où la session n'a pas pu charger le fond du favori (OpenStreetMap dans les aperçus) ; traces, pistes et "
           "IGN Pentes à 30 % partout ; versants tirés du relief Terrarium. Le même calcul à 1550 m redonne la "
           "capture de référence (retirée le 2026-12-09) au-dessus de 1550 m, au pixel près.</span>", g4)

    rows15a = (layer_row(*LAYERS[0], sub="selon le bulletin", new=True) + layer_row(*LAYERS[1])
               + layer_row(*LAYERS[2]) + layer_row(*LAYERS[3], sub="au-dessus de la neige du bulletin", new=True)
               + layer_row(*LAYERS[4]))
    rando_bulletin = ("<span class=w>Carte calculée sur les captures comme 08 et 09 à la fois : IGN Pentes selon le "
                      "bulletin, au-dessus de SnowBase Map selon la neige du bulletin.</span>")
    screen("15-calques-A", "A · « Rando Hiver » suit le bulletin", ["Proposé", "Q8-A", "Approché : carte"],
           phone(ign_banner + layers_sheet(rows15a, "Rando Hiver", 5, 5), "rh-bulletin-cartes.jpg"),
           "Les mêmes cinq cartes, OpenStreetMap à la place d'IGN SCAN 25 Touristique comme dans tous les aperçus. "
           "Proposé : une ligne sous le nom des deux calques qui suivent le bulletin (lignes "
           "marquées en vert), dès que les bulletins sont réglés ; sans bulletin, les réglages d'aujourd'hui. Cette "
           "ligne est grise (#506169) comme « inactif à ce zoom » : le turquoise reste à ce qui diffère du favori "
           "(15-calques-A-modifie). La liste s'arrête sous le bandeau d'IGN Pentes selon le bulletin (celui de 08), "
           "qui reste visible. " + ign_pct
           + rando_bulletin, g4)
    rows15b = layer_row("Risque d" + Q + "avalanche", "vignette-risque.png", new=True) + rows15a
    screen("15-calques-B", "B · … et la couche de risque dans le favori", ["Proposé", "Q8-B", "Approché : carte"],
           phone(risk_banner("B") + layers_sheet(rows15b, "Rando Hiver", 6, 6),
                 "rh-risque-B-bulletin-cartes.jpg"),
           "Comme A, et la couche « Risque d'avalanche » en tête du favori fourni : six cartes. Le favori n'est pas "
           "« modifié » : c'est le favori fourni qui change. Un seul bandeau, celui de la couche la plus haute de la "
           "pile qui en a un : la couche de risque. <span class=w>Carte : celle de 15-calques-A, la couche "
           "de risque de 05-B au-dessus.</span>", g4)
    rows15m = (layer_row("Risque d" + Q + "avalanche", "vignette-risque.png", sub="Ajoutée depuis le favori", new=True,
                         changed=True)
               + rows15a)
    modified = layers_sheet(rows15m, "Rando Hiver (modifié)", 6, 6, modified=True)
    screen("15-calques-A-modifie", "A · La couche ajoutée : « Rando Hiver (modifié) »",
           ["Proposé", "Q8-A", "Approché : carte"],
           phone(risk_banner("B") + modified, "rh-risque-B-bulletin-cartes.jpg"),
           "Avec A, la couche de risque n'est pas dans le favori fourni : l'interrupteur du catalogue (17) l'ajoute en "
           "tête, et le favori devient « modifié », exactement comme aujourd'hui quand on ajoute une carte (capture "
           "cartes-et-calques-rando-hiver-modifie) : « Rando Hiver (modifié) · 6 cartes », puce en pointillé avec un "
           "point, « Ajoutée depuis le favori » sous la carte ajoutée (turquoise #14918C, l'accent du thème, comme "
           "dans l'application : StackRows.kt), « Mettre à jour » et « + Nouveau… » (puce et "
           "boutons : pièces de cette capture). « Mettre à jour » range la couche dans le favori de l'utilisateur. "
           "Un seul bandeau, celui de la couche de risque, la plus haute de la pile qui en a un ; la liste, plus "
           "longue d'une ligne que celle de la capture (56 dp), monte jusqu'à 213,7 dp et passe dessus : on n'en "
           "voit plus que le titre, les chiffres et la ligne du niveau. Le bord de la feuille coupe la quatrième "
           "ligne juste sous le haut de ses lettres, qui dépasse d'un fil : 1 dp environ dans l'image (accents et "
           "capitales), un peu moins dans l'application, où la feuille s'arrête à 213,3 dp ; le bandeau n'est pas "
           "recoupé à une ligne entière, comme aujourd'hui sous une feuille. "
           "<span class=w>Carte : celle de 15-calques-A, la couche de risque de 05-B au-dessus.</span>", g4)
    fiche15 = ('<div class="sheet">' + head("IGN Pentes (montagne)", "Rando Hiver · 1re carte sur 5", back=True)
               + '<div class="top1"><img src="img/vignette-ign-pentes-grande.png" alt=""><div><div class="tt">'
                 'Actif au zoom 14</div><div class="ts">Visible à partir du zoom 13</div></div>'
                 '<span class="sw" style="top:33px"></span></div>'
               + opacity_block(30, 0.30)
               + frow("warning", "Selon le bulletin", "Opacité 75 % ou 55 % sur les versants du bulletin, 30 % ailleurs",
                      end=None, new=True, extra='<span class="sw" style="top:50%;margin-top:-16px"></span>',
                      style="padding-right:84px", full=True)
               + frow("tune", "Conditions d" + Q + "affichage", "À partir du zoom 13 · toutes altitudes")
               + frow("palette", "Couleurs", "Normal · couleurs d" + Q + "origine")
               + order_row("1re", 5)
               + frow("more", "Plus", "Détails · mettre à jour · ne plus afficher") + '<div class="end"></div></div>')
    screen("15-fiche", "A · La fiche d'IGN Pentes", ["Proposé", "Q6-A", "Q8-A", "Approché : carte"],
           phone(ign_banner + fiche15, "rh-bulletin-cartes.jpg"),
           "La fiche réelle (01-actuel-fiche) et une ligne nouvelle, <b>Selon le bulletin</b> (marquée en vert), sous "
           "l'opacité qu'elle fait varier. Tout le reste est le texte d'aujourd'hui ; séparateurs comme dans la "
           "fiche réelle : d'un bord à l'autre sous la ligne du haut et sous l'Opacité, à 16 dp du bord ailleurs. "
           "La fiche monte jusqu'à 251 dp : elle passe sur le bas du bandeau d'IGN Pentes (128,4 à 257,4 dp), comme "
           "aujourd'hui toute feuille sur les bandeaux du haut de la carte ; il revient en entier quand elle se "
           "ferme. " + ign_pct + rando_bulletin, g4)

    # --- Q6: settings, catalogue, first activation --------------------------------------------------------------
    # The tabs scrolled to the end (capture reglages-onglets-fin) with « Avalanche » between Alertes and Stockage:
    # label widths and gaps measured on the captures (13.7 px, 33.6 dp between labels, 20.9 dp after the last one).
    tab_places = [("Position", -34.0), ("Enregistreur", 49.95), ("Alertes", 158.3), ("Avalanche", 235.9),
                  ("Stockage", 332.9)]
    tabs = ('<div class="tabs">' + "".join(
        f'<span class="{"on" if n == "Avalanche" else ""}" style="left:{x:.2f}px">{n}</span>' for n, x in tab_places)
        + '<i style="left:235.9px;width:63.4px"></i></div>')
    def settings_page(source, key=True, others="Suisse, Italie, Autriche… : dans une 2e étape", dim_others=True):
        key_rows = (
            f'<div class="srow" style="padding-bottom:4px"><span class="si">{icon("key")}</span><div><div class="st">'
            'Clé d' + Q + 'API Météo-France</div><div class="ss">Gratuite : un compte sur portail-api.meteofrance.fr, '
            'l' + Q + 'abonnement « Données Publiques BRA », puis la clé ici. Elle reste sur ce téléphone.</div></div>'
            '</div><div class="tf"><span class="fl">Clé</span>••••••••••••••••3f9a</div>'
            '<div style="margin:10px 16px 0 56px;display:flex;align-items:center;gap:12px">'
            f'<span class="btn tonal">Vérifier</span><span class="ss ok" style="font-size:14px">'
            f'{icon("check", 18, "#1B7F4B")}Valable · vérifiée le 8 déc. à 16:12</span></div>') if key else ""
        return (
            '<div class="page"><img class="a" src="img/reglages-haut.png" style="left:0;top:0;width:411px;height:88px" '
            f'alt="">{tabs}<div class="a" style="left:0;right:0;top:136px">'
            f'<div class="srow"><span class="si">{icon("warning")}</span><div style="padding-right:64px"><div class="st">'
            'Bulletins d' + Q + 'avalanche</div><div class="ss">Pour la couche « Risque d' + Q + 'avalanche » et '
            'les calques qui suivent le bulletin</div></div><span class="sw"></span></div>'
            f'<div class="srow" style="min-height:50px"><span class="si">{icon("globe")}</span><div><div class="st">Source'
            f'</div><div class="ss">{source}</div></div></div>'
            + key_rows
            + f'<div class="srow" style="margin-top:8px"><span class="si">{icon("download")}</span><div style="padding-right:'
            '64px"><div class="st">Télécharger chaque jour</div><div class="ss">Les bulletins des massifs de vos zones '
            'hors ligne, vers 16:30</div></div><span class="sw"></span></div>'
            f'<div class="srow"><span class="si">{icon("history")}</span><div><div class="st">Garder</div>'
            '<div class="ss">7 jours · un bulletin expiré n' + Q + 'est jamais affiché</div></div></div>'
            f'<div class="srow" style="{"opacity:.55" if dim_others else ""}"><span class="si">{icon("public")}</span>'
            f'<div><div class="st">Autres pays</div><div class="ss">{others}</div></div></div></div>'
            '<img class="a" src="img/barre-gestes.png" style="left:0;top:891.14px;width:411px;height:22.86px" alt="">'
            '</div>')

    settings = settings_page("Météo-France · massifs français")
    screen("07-cle", "Réglages ▸ Avalanche", ["Proposé", "Q9-A"],
           phone(settings),
           "Un onglet <b>Avalanche</b> de plus dans Réglages, entre Alertes et Stockage ; les onglets sont ceux de la "
           "capture reglages-onglets-fin, défilés jusqu'au bout, à leur taille et à leurs écarts. Barre d'état, "
           "barre du haut et barre de gestes : pièces des captures. La clé se règle comme celle d'une carte du "
           "catalogue qui en demande une (« Cette carte demande une clé gratuite, à créer sur … Elle reste sur ce "
           "téléphone. ») : chacun crée la sienne, elle reste sur le téléphone, et ToolMap n'en livre aucune pour "
           "les bulletins. On y arrive aussi par la première activation (16) et par le bandeau « clé absente ».", g5)
    screen("07-Q9B-camptocamp", "Q9 B · Par l'API de camptocamp", ["Proposé", "Q9-B"],
           phone(settings_page("camptocamp.org · bulletins de Météo-France au format européen", key=False,
                               others="Suisse, Italie, Autriche… : par la même source", dim_others=False)),
           "Rien à régler : pas de clé, la source donne aussi les bulletins des pays voisins. Mais ToolMap dépendrait "
           "d'un service tiers, gratuit et bénévole, dont les conditions d'usage restent à demander ; s'il change ou "
           "s'arrête, la couche s'éteint pour tous.", g5)
    screen("07-Q9C-relais", "Q9 C · Par un relais ToolMap", ["Proposé", "Q9-C"],
           phone(settings_page("Serveur ToolMap · relais des bulletins de Météo-France", key=False)),
           "Rien à régler non plus : le serveur de coordination (Firebase) garde une seule clé et relaie les "
           "bulletins. Une clé et un service à tenir pour tous les utilisateurs, et des conditions d'usage de "
           "Météo-France à vérifier pour une redistribution.", g5)

    def catalogue(extra=""):
        """The capture cartes-disponibles-calques with the group « Calculées par ToolMap » just before « Autres cartes »
        (real_maps.catalogue_base); its texts, thumbnails and switches at the places MapRow gives them (a row of three
        lines: 76 dp, text centred; both rows have three, as in the layers session's 98bb618). Nothing marks it in
        green: the tags and the caption say what is new, as on the previews of the layers session."""
        r1, r2 = CAT_ROW1, CAT_ROW2
        return (
            '<div class="page"><img class="full" src="img/catalogue-base.png" alt="">'
            f'<div class="cat gt" style="top:{CAT_HEAD + 3.1:.1f}px">Calculées par ToolMap</div>'
            f'<div class="cat gc" style="top:{CAT_HEAD + 20.8:.1f}px;line-height:16px">Bulletins : Météo-France<br>'
            'Relief : Mapzen, AWS Open Data Terrain Tiles</div>'
            f'<img class="a" src="img/vignette-risque-grande.png" style="left:28px;top:{r1 + 14.1:.1f}px;width:48px;'
            'height:48px;border-radius:8px" alt="">'
            f'<div class="cat mt" style="left:88.2px;top:{r1 + 11.9:.1f}px">Risque d' + Q + 'avalanche</div>'
            f'<div class="cat ms" style="left:88.2px;top:{r1 + 33.6:.1f}px">Zooms 0 à 20</div>'
            f'<div class="cat ms" style="left:88.2px;top:{r1 + 49.6:.1f}px">Calculée sur le téléphone</div>'
            f'<span class="sw off" style="left:278.9px;right:auto;top:{r1 + 22.1:.1f}px"></span>'
            f'<img class="a" src="img/vignette-ombre.png" style="left:28px;top:{r2 + 14.1:.1f}px;width:48px;'
            'height:48px;border-radius:8px" alt="">'
            f'<div class="cat mt" style="left:88.2px;top:{r2 + 11.9:.1f}px">Ombre du soleil</div>'
            f'<div class="cat ms" style="left:88.2px;top:{r2 + 33.6:.1f}px">Zooms 0 à 20</div>'
            f'<div class="cat ms" style="left:88.2px;top:{r2 + 49.6:.1f}px">Calculée sur le téléphone</div>'
            f'<span class="sw off" style="left:278.9px;right:auto;top:{r2 + 22.1:.1f}px"></span>'
            f'{extra}</div>')

    def catalogue_a(extra=""):
        """The page A of question 21 of the layers session, retained (« a, un seul groupe », 2026-12-12): one group,
        « Données ouvertes », after the IGN group, as the layers session draws it (its image
        02-cartes-disponibles-un-groupe: the list scrolled by a row, the floating button over it); its four rows at
        the places MapRow gives them: « Réseau mobile » (two lines, 68 dp), « Zones de quiétude de la faune » (the
        name on two lines, 24 dp apart: 84 dp), « Risque d'avalanche » and « Ombre du soleil » (three lines, 76 dp,
        as in 17). Thumbnails: the layers session's for the network and the quiet zones, those of this session
        (15, 06-fiche-risque, 17) for the risk and the shade."""
        rn, rz, rr, ro = CAT_A_ROWS
        rows = ""
        for r, thumb, top, title, lines in (
                (rn, "vignette-reseau.png", 9.9, "Réseau mobile", ["Zooms 0 à 19"]),
                (rz, "vignette-quietude.png", 17.9, "Zones de quiétude de<br>la faune", ["Zooms 0 à 19"]),
                (rr, "vignette-risque-grande.png", 14.1, "Risque d" + Q + "avalanche",
                 ["Zooms 0 à 20", "Calculée sur le téléphone"]),
                (ro, "vignette-ombre.png", 14.1, "Ombre du soleil", ["Zooms 0 à 20", "Calculée sur le téléphone"])):
            two = "<br>" in title
            # The text column centred on the row: a name of one line and its zooms 105 px, its 3 lines 147 px, a name
            # of two lines and its zooms 168 px; 10 dp above and under (MapRow).
            mt = {True: 9.9, False: 15.9 if len(lines) == 1 else 11.9}[two]
            ms = mt + (24 + 21.7 + 2.0 if two else 21.7)
            sw = {True: 26.1, False: 18.1 if len(lines) == 1 else 22.1}[two]
            rows += (f'<img class="a" src="img/{thumb}" style="left:28px;top:{r + top:.1f}px;width:48px;height:48px;'
                     f'border-radius:8px" alt="">'
                     f'<div class="cat mt" style="left:88.2px;top:{r + mt:.1f}px'
                     + (';line-height:24px' if two else '') + f'">{title}</div>'
                     + "".join(f'<div class="cat ms" style="left:88.2px;top:{r + ms + 16 * k:.1f}px">{t}</div>'
                               for k, t in enumerate(lines))
                     + f'<span class="sw off" style="left:278.9px;right:auto;top:{r + sw:.1f}px"></span>')
        return (
            '<div class="page"><img class="full" src="img/catalogue-base-A.png" alt="">'
            f'<div class="cat gt" style="top:{CAT_A_HEAD + 3.1:.1f}px">Données ouvertes</div>'
            f'<div class="cat gc" style="top:{CAT_A_HEAD + 20.8:.1f}px;line-height:16px">ANFR · ARCEP · '
            "Biodiv'Sports · Météo-France · relief Mapzen<br>dessinées par ToolMap</div>"
            f'{rows}{extra}</div>')

    screen("17-catalogue", "Cartes disponibles ▸ Calques", ["Proposé", "Q9-A", "Couches Q21-B"],
           phone(catalogue()),
           "Non retenu, gardé pour mémoire : la question 21 de la session des couches a reçu A (« a, un seul "
           "groupe », le 2026-12-12 ; la page de 16). Avec B, deux groupes, la couche serait dans un groupe nouveau, "
           "<b>Calculées par ToolMap</b>, juste avant « Autres cartes » (le groupe fourre-tout, toujours le dernier : "
           "GroupKind, MapCatalog.kt), avec le risque et, dessous, « Ombre du soleil », le calque de la session du "
           "relief. Chacun a trois lignes : son nom, ses zooms et « Calculée sur le téléphone », qui tient la place "
           "du poids sur l'appareil, qu'une couche calculée n'a pas (accord entre les sessions, question 21 des "
           "couches : dans ses deux variantes). C'est l'image B de leur question 21, à côté de leur "
           "02-cartes-disponibles-A (le groupe « Données ouvertes ») : même page, même barre, « Fond : "
           "OpenStreetMap · 4 calques » (les aperçus sont sur OpenStreetMap, réponse 1 a). La page est la capture "
           "cartes-disponibles-calques (« ✓ Calques », groupes ouverts, barre de gestes) ; le groupe nouveau prend "
           "l'en-tête et la carte du groupe IGN, textes, vignettes et interrupteurs réécrits à leurs places ; "
           "« Autres cartes » descend dessous, le bouton flottant reste au-dessus de la liste. Le crédit tient sur "
           "deux lignes (une par source) ; pas de taille à droite du titre : ces calques ne se téléchargent pas, et "
           "l'application ne montre la taille d'un groupe que si elle n'est pas nulle (GroupHeader). Vignettes "
           "telles que l'application les dessine : le calque seul, sur le carré qu'elle pose sous un calque "
           "transparent (comme sous Traces_ski_yeti_api) ; celle du risque est la même dans la liste du favori (15) "
           "et dans sa fiche (06-fiche-risque). Rien n'est marqué en vert : les étiquettes et cette légende disent "
           "ce qui est nouveau. Avec A, retenu, un seul groupe, « Données ouvertes », réunit les quatre calques, ces "
           "deux lignes telles quelles (16 ; leur image 02-cartes-disponibles-un-groupe).", g5)

    sentences = [
        "Cette couche colore les pentes de <b>30° et plus</b> selon le bulletin de Météo-France de leur massif et de "
        "leur altitude.",
        "Une pente sans couleur <b>n" + Q + "est pas sûre</b> : le bulletin ne voit ni les plaques locales ni la "
        "neige du jour, et le relief est calculé au pas de 30" + NB + "m.",
        'Lisez le <span class="lk">bulletin complet</span> avant de partir.']

    def warn(icons=None):
        """The three sentences of question 13, as they are (13 A), « bulletin complet » the link (18 A); [icons]: a
        choice of question 20, the icons that lead the eye to the link (the CSS .ir, .bx, .lk.wi says how)."""
        gap = '<div style="height:10px"></div>'
        if icons == "A":  # an icon before each sentence: the slope, the alert, the bulletin (the colour of the link)
            marks = [("landscape", ""), ("warning", ""), ("article", " lc")]
            return gap.join(f'<div class="ir"><span class="ic{c}">{icon(n, 20)}</span><div class="tx">{t}</div>'
                            "</div>" for (n, c), t in zip(marks, sentences))
        if icons == "B":  # the bulletin's sentence in a box, its icon before it and a chevron after it
            return (gap.join(f'<div class="tx">{t}</div>' for t in sentences[:2]) + '<div style="height:14px"></div>'
                    f'<div class="bx"><span class="ic">{icon("article", 20)}</span><div class="tx">{sentences[2]}'
                    f'</div><span class="ic">{icon("chevron", 20)}</span></div>')
        if icons == "C":  # one icon in the sentence, before the words of the link, part of it
            third = ('Lisez le <span class="lk wi">' + icon("article", 18) + '<span class="w">bulletin complet</span>'
                     "</span> avant de partir.")
            return gap.join(f'<div class="tx">{t}</div>' for t in sentences[:2] + [third])
        return (f'<div class="tx">{sentences[0]}</div>'
                + "".join(f'<div class="tx" style="margin-top:10px">{t}</div>' for t in sentences[1:]))

    def first_time(icons=None):
        return phone(catalogue_a(scrim_dialog("Risque d" + Q + "avalanche", warn(icons), ["Annuler", "Afficher"])
                                 + SYSTEM_BARS_UNDER_SCRIM))

    page_a = ("La page est celle de la réponse A de la session des couches à sa question 21, que vous avez retenue "
              "(« a, un seul groupe ») : un seul groupe, « Données ouvertes », pour ses deux calques et les deux "
              "couches calculées, la liste défilée d" + Q + "une ligne comme dans son image "
              "02-cartes-disponibles-un-groupe, refaite ici sur la capture cartes-disponibles-calques (même place "
              "pour chaque ligne) ; vignettes du réseau et des zones : les siennes, du risque et de l" + Q + "ombre : "
              "celles de 15 et de 17.")
    screen("16-premiere-fois", "Première activation", ["Proposé", "Q9-A", "Q13-A", "Q18-A", "Couches Q21-A"],
           first_time(),
           "Une seule fois, à la première activation (interrupteur de la ligne « Risque d" + Q + "avalanche »). Les "
           "phrases de la question 13, telles quelles, en degrés ; <b>bulletin complet</b>, souligné, est le lien du "
           "bulletin (question 18, « a, oui, les deux », le 2026-12-12) : il ouvre le bulletin complet du massif du "
           "centre (06-bulletin-complet) s" + Q + "il est sur le téléphone, sinon la page du bulletin chez "
           "Météo-France, dans le navigateur. Le dialogue tel que vous l" + Q + "avez validé à la question 18, sans "
           "icône ; la forme retenue est 16-icones-B, la phrase du bulletin dans un cadre (question 20, « b, la "
           "phrase dans un cadre », le 2026-12-12). "
           "Dialogue centré, boutons en bleu foncé ; le voile (noir à 60 %, comme celui de l" + Q + "application) "
           "couvre toute la page. " + page_a + " Barres du système comme sous les dialogues de l" + Q + "application "
           "(capture stockage-tout-effacer-confirmation) : l" + Q + "heure et les icônes de la barre d" + Q + "état "
           "gardent leur éclat, seul son fond s" + Q + "assombrit ; la poignée de la barre de gestes devient claire "
           "(#F4F4F4 sur #606262). Sans clé réglée, « Afficher » mène d" + Q + "abord à Réglages ▸ Avalanche (07).",
           g5)
    kept = ("Non retenu, gardé pour mémoire (question 20 : « b, la phrase dans un cadre », le 2026-12-12). ")
    same = (" Le texte et le lien restent tels quels (votre réponse à la question 18 : « le text doit rester defacto "
            "au bulletin ») ; même dialogue, même page que 16-premiere-fois.")
    screen("16-icones-A", "Q20 A · Une icône devant chaque phrase", ["Proposé", "Q20-A", "Couches Q21-A"],
           first_time("A"),
           kept + "Une icône devant chaque phrase, sur sa première ligne, de 20 dp, à 14 dp du texte : la pente (celle de "
           "« Pente minimale » dans la fiche de la couche, 06-fiche-risque), l" + Q + "alerte, puis le bulletin, "
           "l" + Q + "icône de la ligne « Bulletin complet » du bulletin du massif (06-bulletin), dans la couleur "
           "du lien (#163A4A). Le regard descend les trois icônes et s" + Q + "arrête sur la seule qui a la couleur "
           "du lien, à sa gauche ; l" + Q + "alerte souligne aussi « n" + Q + "est pas sûre »." + same
           + " Le texte est 34 dp plus étroit : chaque phrase prend une ligne de plus, la dernière finit par "
           "« partir. » seul sur sa seconde ligne ; le dialogue grandit de 63 dp.", g5)
    screen("16-icones-B", "Q20 B · La phrase du bulletin dans un cadre", ["Proposé", "Q20-B", "Couches Q21-A"],
           first_time("B"),
           "La phrase du bulletin dans un cadre, sur le gris des vignettes (#E2ECEF), coins de 12 dp : l" + Q +
           "icône du bulletin devant (celle de la ligne « Bulletin complet » de 06-bulletin), un chevron derrière, "
           "dans la couleur du lien ; tout le cadre ouvre le bulletin complet, comme le lien. Les deux autres "
           "phrases restent sans icône. Le cadre attire le plus l" + Q + "œil." + same + " Le dialogue grandit de 47 dp. "
           "Votre réponse à la question 20, le 2026-12-12 : « b, la phrase dans un cadre » ; c" + Q + "est la forme "
           "retenue du dialogue.", g5)
    screen("16-icones-C", "Q20 C · Une icône devant le lien", ["Proposé", "Q20-C", "Couches Q21-A"],
           first_time("C"),
           kept + "Une seule icône, dans la phrase, juste devant « bulletin complet » : celle du bulletin (la ligne "
           "« Bulletin complet » de 06-bulletin), de 18 dp, dans la couleur du lien et partie du lien (le "
           "soulignement reste sous les mots). Le plus discret : l" + Q + "icône prend 20 dp, et seule la dernière "
           "phrase passe sur deux lignes (« partir. » sur la seconde) ; le dialogue grandit de 21 dp." + same, g5)

    # --- Q9, Q10, Q11: zone and season ------------------------------------------------------------------------
    labels = json.load(open(os.path.join(IMG, "syn-labels.json")))
    chips = "".join(
        f'<span class="mlv" style="left:{x:.1f}px;top:{y:.1f}px;background:{SETS["B"][lv - 1]}">{lv}</span>'
        for x, y, _n, lv in labels["massifs"].values() if x is not None)
    n_fr = sum(1 for r in labels["massifs"] if r.startswith("FR"))
    n_ch = sum(1 for r in labels["massifs"] if r.startswith("CH"))
    n_it = sum(1 for r in labels["massifs"] if r.startswith("IT"))
    screen("10-massifs", "Sous le zoom 12 : chaque massif son bulletin", ["Proposé", "Exemple", "Approché : carte"],
           phone(chips + risk_banner("B"), "z11-massifs.jpg"),
           f"Au zoom 11 autour de Chamonix (1:673,139) : {n_fr} massifs "
           f"français, {n_ch} régions suisses et {n_it} régions de la Vallée d'Aoste. Sous le zoom 12, la couche ne "
           "colore plus les pentes une à une (le relief y est trop grossier) : chaque massif est teinté à 25 % de la "
           "couleur de son niveau le plus fort, son chiffre en son centre, là où ni le bandeau ni les boutons ne le "
           "cachent. Le bandeau reste : il dit le bulletin du massif du centre. Bulletins d'exemple. Les massifs "
           "français d'abord ; la Suisse et l'Italie viennent avec leurs bulletins, dans la 2e étape (P41.1.9). "
           "<span class=w>Carte calculée sur la capture au zoom 11 (rando-hiver-z11-chamonix, capture retirée le "
           "2026-12-09) : sa SnowBase Map "
           "gardée, blanc sous 1610 m, où elle montrait le SCAN 25 (la session n'a pas pu charger OpenStreetMap à "
           "sa place) ; teintes et contours des massifs (EAWS) posés dessus ; pastilles, anneau, + − ⇄ et barre : "
           "ceux de la capture.</span>", g3)

    towns = labels["towns"]
    tl = "".join(f'<span class="lbl" style="left:{x}px;top:{y}px">{esc(n)}</span>' for n, (x, y) in towns.items())
    # Above the zone sheet (12), only the names it does not cover.
    tl_top = "".join(f'<span class="lbl" style="left:{x}px;top:{y}px">{esc(n)}</span>'
                     for n, (x, y) in towns.items() if y < 370)
    example = ("<b>Exemple qui suppose deux cartes ajoutées par l'utilisateur</b> : une carte suisse (Swisstopo, du "
               "« Catalogue en ligne ») et une carte italienne importée (.aqx), au-dessus du fond du favori "
               "(OpenStreetMap dans les aperçus) ; « Cartes disponibles » n'en a aucune. ")
    drawn = ("<span class=w>Cartes de l'exemple dessinées d'après le relief, OpenStreetMap aux couleurs de son style "
             "standard ; pastilles, anneau, + − ⇄ et barre : ceux de la capture au zoom 10 "
             "(rando-hiver-z10-chamonix-zermatt, capture retirée le 2026-12-09 ; 1:1,345,154).</span>")
    screen("11-pays-actuel", "Chamonix – Zermatt aujourd'hui", ["Aujourd'hui", "Exemple", "Dessiné : cartes"],
           phone(tl, "syn-pays-actuel.jpg"),
           example + "Aujourd'hui la carte du dessus couvre aussi les pays voisins (ici en blanc hors de la Suisse). "
           + drawn, g6)
    screen("11-pays-propose", "Chaque carte s'arrête à sa frontière", ["Proposé", "Q11-A", "Exemple",
                                                                  "Dessiné : cartes"],
           phone(tl, "syn-pays-propose.jpg"),
           example + "Avec une zone « Suisse » sur la carte suisse et « Italie » sur l'italienne, chaque carte "
           "s'arrête à sa frontière et la carte du dessous apparaît ailleurs : une seule carte continue. Une tuile "
           "hors de sa zone n'est ni lue ni téléchargée. Frontières en pointillés violets : ajoutées pour l'aperçu. "
           + drawn, g6)

    def zone_sheet(layer, tab, content, tabs=("Pays", "Massif", "Croquis")):
        tabs_html = "".join(f'<span class="{"on" if t == tab else ""}">{t}</span>' for t in tabs)
        return (f'<div class="cp">{head("Zone du calque", layer, back=True)}<div class="body">'
                '<div style="display:flex;align-items:center;gap:12px;padding:14px 16px 0">'
                '<div class="seg" style="width:184px"><div class="on">Dedans</div><div>Dehors</div></div>'
                '<span class="note">appliqué tout de suite</span></div>'
                f'<div class="mtabs">{tabs_html}</div>{content}</div></div>')

    pays = ('<div class="crow" style="color:#506169;font-size:15px">' + icon("search", 20, "#506169")
            + 'Rechercher un pays</div>'
            '<div class="crow"><span class="cb"></span>France</div>'
            '<div class="crow"><span class="cb"></span>Italie</div>'
            '<div class="crow"><span class="cb on"></span>Suisse</div>'
            '<div class="crow"><span class="cb"></span>Liechtenstein</div>'
            '<div class="note" style="padding:6px 16px 6px">Contours des pays : © contributeurs OpenStreetMap (ODbL)'
            '</div>')
    screen("12-zone-pays", "Zone : un pays", ["Proposé", "Q10-A", "Q11-A", "Exemple",
                                              "Dessiné : cartes"],
           phone(tl_top + dock(zone_sheet("Carte suisse (exemple)", "Pays", pays)), "syn-pays-propose.jpg"),
           "Depuis la ligne Zone du panneau des conditions. La feuille prend la place du panneau et s'applique tout "
           "de suite, comme lui : pas d'Annuler / OK ; ← revient aux conditions. Mention « © contributeurs "
           "OpenStreetMap (ODbL) », la forme que l'application écrit déjà (strings.xml). Frontières en pointillés "
           "violets : ajoutées pour l'aperçu. " + drawn, g6)
    massif = ('<div class="crow" style="color:#506169;font-size:15px">' + icon("search", 20, "#506169")
              + 'Rechercher un massif</div>'
              '<div class="note" style="padding:2px 16px 0;font-weight:500;color:#163A4A">France · Météo-France</div>'
              '<div class="crow"><span class="cb"></span>Chablais</div>'
              '<div class="crow"><span class="cb on"></span>Mont-Blanc</div>'
              '<div class="crow"><span class="cb"></span>Beaufortain</div>'
              '<div class="note" style="padding:2px 16px 0;font-weight:500;color:#163A4A">Suisse · SLF '
              '(2e étape)</div><div class="crow dis"><span class="cb"></span>Bas-Valais, partie ouest</div>'
              '<div class="note" style="padding:6px 16px 6px">Contours des massifs : EAWS (CC0)</div>')
    screen("12-zone-massif", "Zone : un massif", ["Proposé", "Q10-A", "Approché : carte"],
           phone(dock(zone_sheet("IGN Pentes (montagne)", "Massif", massif)), "rh-massif.jpg"),
           "L'onglet Massif : les massifs des bulletins, groupés par service. Ici IGN Pentes seulement dans le "
           "massif du Mont-Blanc. Toute la vue est dans ce massif, sauf la Suisse, en haut à droite, au-delà du "
           "trait bleu foncé : le contour du massif (ajouté pour l'aperçu), qui suit ici la frontière. IGN Pentes, "
           "qui débordait en Suisse (01-actuel-carte, en haut à droite), s'arrête au trait. Les autres traits, bleus "
           "et violets, sont ceux des calques de « Rando Hiver » (traces de ski, pistes). <span class=w>Carte "
           "calculée sur des cartes libres comme 08 : IGN Pentes à 30 % dans le massif, retirée dehors ; contours "
           "des massifs : EAWS.</span>", g6)

    traced = labels["hand"]
    hand_pts = " ".join(f"{x:.1f},{y:.1f}" for x, y in traced["dp"])
    hand_line = (f'<svg class="a" style="left:0;top:0" width="411" height="914"><polygon points="{hand_pts}" '
                 'fill="none" stroke="#8E24AA" stroke-width="2.6"/></svg>')
    hand = ('<div class="crow"><span class="rb on"></span><span>Suisse, tracée à la main · zone 1<small>Contour violet '
            f'· {traced["points"]} points</small></span></div>'
            '<div class="crow"><span class="rb"></span><span>Croquis du 8 déc. · zone 1<small>Contour bleu · 6 points'
            '</small></span></div>'
            '<div class="note" style="padding:6px 16px 8px">Sans contours de pays, la frontière se trace à la main dans '
            'Traces ▸ Croquis, outil Forme ▸ Zone.</div>')
    screen("12-Q11D-sans-pays", "Q11 D · Pas de pays", ["Proposé", "Q11-D", "Exemple", "Dessiné : cartes"],
           phone(hand_line + tl_top + dock(zone_sheet("Carte suisse (exemple)", "Croquis", hand,
                                                      tabs=("Massif", "Croquis"))), "syn-pays-croquis.jpg"),
           "Sans pays, la feuille n'a que Massif et Croquis : pour arrêter la carte suisse à la frontière, il faut "
           f"tracer la frontière soi-même dans Croquis, point par point, au plus près ({traced['points']} points ici). "
           "Le tracé se voit comme le contour bleu de 13 : un trait violet plein, la couleur choisie dans Croquis, "
           "tant que la feuille est ouverte ; la carte suisse s'arrête au trait (la carte italienne à son propre "
           "tracé), et là où le tracé coupe court, ni la carte suisse ni celle du dessous. Rien à embarquer (2,0 Mo "
           "de moins), mais un long travail et une frontière approximative. " + drawn, g6)

    zone_pts = " ".join(f"{x / DP:.1f},{y / DP:.1f}" for x, y in ZONE_PX)
    shape = (f'<svg class="a" style="left:0;top:0" width="411" height="914"><polygon points="{zone_pts}" '
             'fill="none" stroke="#1E88E5" stroke-width="2.6"/></svg>')
    croquis = ('<div class="crow"><span class="rb on"></span><span>Croquis du 8 déc. · zone 1<small>Contour bleu · '
               '6 points</small></span></div>'
               '<div class="crow"><span class="rb"></span><span>Croquis du 2 déc. · zone 1<small>Hachures rouges : '
               'Interdit · 9 points</small></span></div>'
               '<div class="note" style="padding:6px 16px 8px">La zone garde une copie du contour : la supprimer de '
               'Croquis ne change pas le calque. Nouvelle zone : Traces ▸ Croquis, outil Forme ▸ Zone.</div>')
    screen("13-zone-forme", "Zone : une zone de Croquis", ["Proposé", "Q10-A", "Approché : carte"],
           phone(shape + dock(zone_sheet("IGN Pentes (montagne)", "Croquis", croquis)), "rh-zone-forme.jpg"),
           "L'onglet <b>Croquis</b> liste les zones tracées avec l'outil Forme ▸ Zone (Traces ▸ Croquis, capture "
           "croquis-forme-zone, capture retirée le 2026-12-09). IGN Pentes ne reste que dedans. Le contour s'affiche tant que la feuille est "
           "ouverte, avec le motif de la zone (ici « Contour », bleu). Sous-titres : le motif et la couleur comme "
           "Croquis les écrit (« Hachures rouges : Interdit »), et le nombre de points. <span class=w>Carte calculée "
           "sur des cartes libres comme 08 : IGN Pentes à 30 % dans la zone, retirée dehors.</span>", g6)

    season_rows = (zoom_row(13) + altitude_rows(None)
                   + '<div class="row new" style="height:62px"><div class="lb">Saison</div>' + pill("1 déc. au 30 avr.")
                   + f'<span class="rm">{icon("close")}</span></div>')
    sbg = dock(cond_panel("IGN Pentes (montagne)", season_rows,
                          "Visible à partir du zoom 13, du 1er décembre au 30 avril seulement."))
    def date_field(label, value):
        return (f'<div class="fld" style="flex:1"><span class="fl" style="color:#506169">{label}</span>{value}'
                f'<span class="a" style="right:10px;top:15px;color:#506169">{icon("event", 24)}</span></div>')

    season_body = ('<div style="display:flex;gap:16px">' + date_field("Du", "1 déc.") + date_field("Au", "30 avr.")
                   + '</div><div class="help">chaque année · vide = toute l' + Q + 'année</div>'
                   '<div class="chipr" style="padding:12px 0 0"><span class="chip on">Hiver</span><span class="chip">'
                   'Été</span><span class="chip">Saison des bulletins</span><span class="chip">Toute l' + Q
                   + 'année</span></div>')
    screen("14-saison", "A · Saison du jour au jour", ["Proposé", "Q12-A"],
           phone(sbg + scrim_dialog("Saison du calque", season_body, ["Annuler", "OK"]), "rh.jpg"),
           "Comme « Zoom du calque » : Du / Au, aide, Annuler / OK, et la ligne Saison nouvelle dans le panneau "
           "(marquée en vert). Sans clavier, le dialogue est centré sur l'écran comme ceux de l'application (centre "
           "à 457 dp), sous un voile noir à 60 %. Toucher « Du » ou « Au » ouvre le calendrier de Material (DatePicker) : on touche un jour, "
           "seuls le jour et le mois sont gardés (« 1 déc. »), l'année ne compte pas ; pas de clavier. Les puces "
           "remplissent les deux champs : Hiver (1er décembre au 30 avril), Été (1er juin au 30 septembre), Saison "
           "des bulletins (1er novembre au 31 mai), Toute l'année (vide les deux champs : la condition disparaît). "
           "Hors saison, le calque s'éteint comme hors de sa plage de zoom.", g6)
    months = "".join(f'<span class="chip{" on" if m in ("déc.", "janv.", "févr.", "mars", "avr.") else ""}">{m}</span>'
                     for m in ("janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.",
                               "nov.", "déc."))
    screen("14-B-mois", "B · Par mois entiers", ["Proposé", "Q12-B"],
           phone(sbg + scrim_dialog("Saison du calque", f'<div class="chipr" style="padding:0">{months}</div>'
                                    '<div class="help" style="margin-left:0">décembre à avril, chaque année</div>',
                                    ["Annuler", "OK"]), "rh.jpg"),
           "Douze puces, les mois cochés : simple, mais pas de saison du 15 décembre au 15 avril.", g6)
    presets = "".join(f'<div class="crow" style="padding:4px 0"><span class="rb{" on" if i == 0 else ""}"></span>'
                      f'<span>{a}<small>{b}</small></span></div>'
                      for i, (a, b) in enumerate([("Hiver", "1er décembre au 30 avril"),
                                                  ("Été", "1er juin au 30 septembre"),
                                                  ("Saison des bulletins", "1er novembre au 31 mai"),
                                                  ("Toute l" + Q + "année", "")]))
    screen("14-C-prereglages", "C · Préréglages seulement", ["Proposé", "Q12-C"],
           phone(sbg + scrim_dialog("Saison du calque", presets, ["Annuler", "OK"]), "rh.jpg"),
           "Quatre choix fixes : le plus simple, mais aucune autre période.", g6)

    # --- Q15, Q16 -----------------------------------------------------------------------------------------------
    roses = ('<div style="display:flex;gap:20px;justify-content:center;align-items:flex-start;padding:8px 0 4px">'
             f'<div style="text-align:center;width:190px">{rose(["NW", "N", "NE", "E"], 150, None)}'
             '<div class="note" style="margin-top:8px"><b style="color:#122027;font-weight:500">A · N, NE, E, SE, S, '
             'SW, W, NW</b><br>les lettres de l' + Q + 'application aujourd' + Q + f'hui («{NB}cap{NB}265°{NB}W{NB}»)'
             '</div></div>'
             f'<div style="text-align:center;width:190px">{rose(["NW", "N", "NE", "E"], 150, None, SECT_FR)}'
             '<div class="note" style="margin-top:8px"><b style="color:#122027;font-weight:500">B · N, NE, E, SE, S, '
             'SO, O, NO</b><br>en français, partout (le cap compris)</div></div></div>')
    screen("18-points-cardinaux", "Les lettres des versants", ["Proposé", "Q14-A", "Q14-B", "Dessiné : planche"],
           roses,
           "Les nouveaux écrans écrivent les versants comme l'application écrit le cap aujourd'hui (liste N, NE, E, "
           "SE, S, SW, W, NW de <code>core/…/geo/Navigation.kt</code>) ; B passerait toute l'application en "
           "français.", g7)

    menu = capture_img("menu-point-central")
    screen("19-menu-rapide-actuel", "Menu rapide du centre aujourd'hui", ["Aujourd'hui", "Q15-B", "Capture"],
           phone(menu),
           "Le menu qui s'ouvre en touchant l'anneau du centre (capture menu-point-central, ailleurs qu'à Le Tour) : "
           "coordonnées et leur format « DD ▾ », altitude du relief, trois commandes, trois icônes.", g7)
    screen("19-menu-rapide", "A · Pente et versant dans le menu rapide", ["Proposé", "Q15-A"],
           phone(menu + f'<div class="qline">1844{NB}m · <b>pente 5° S</b> · relief</div>'),
           "La capture, sa 2e ligne réécrite : la pente et le versant du centre, tirés du même relief que "
           "l'altitude (« relief » vaut pour les trois). Ce point : 1844 m, 5,4° face au sud, calculés sur le "
           "relief Terrarium, écrits « pente 5° S », en degrés toujours (question 2). « DD ▾ » et le reste ne "
           "changent pas. "
           "Marqué en vert pour l'aperçu seulement.", g7)

    # --- 66: hiding the risk banner (questions 35 and 36, 2026-12-15) ---------------------------------------------
    # « Permet de caché la légende risque avalanche, qui est persistent » (the user, 2026-12-15). The risk layer
    # alone on the map: the banner under the three pills, no « Légende » pill (spec § 5.12). Light: the map of
    # 05-B-couleurs; dark: the map of 20-sombre. Text 1.3 times larger: the banner only, the pills of the captures
    # stay at their normal size.
    def present_chips(dark):
        cells = "".join(f'<span class="on" style="background-color:{SETS["B"][lv - 1]};'
                        f'color:{digit_colour(SETS["B"][lv - 1])}">{lv}</span>' for lv in (2, 3))
        return f'<div class="lv">{cells}</div>'

    def risk66(dark=False, big=False, cut=False, ctl=None, title_b=False):
        cls = " ".join(c for c, on in (("dark", dark), ("big", big), ("cut", cut), ("tb", title_b)) if on)
        title = ("Risque d" + Q + "avalanche" if title_b else
                 "Risque d" + Q + "avalanche · " + '<span style="white-space:nowrap">Mont-Blanc</span>')
        first = (f"Mont-Blanc · 3 au-dessus de 2200{NB}m, 2 en dessous · surtout NW à E" if title_b else
                 f"3 au-dessus de 2200{NB}m, 2 en dessous · surtout NW à E")
        ctl_html = f'<span class="ctlb">{icon(ctl)}</span>' if ctl else ""
        return (f'<div class="ban {cls}"><span class="act">Bulletin</span>{ctl_html}<div class="b1">{title}</div>'
                f'{level_chips(SETS["B"], dark=dark)}<div class="b2">{first}</div>'
                f'<div class="b3">Météo-France, 8 déc. à 16:00 · {warn_line()}</div></div>')

    def fold66(dark=False, big=False):
        cls = " ".join(c for c, on in (("dark", dark), ("big", big)) if on)
        return (f'<div class="fold {cls}">{present_chips(dark)}<span class="ft">Avalanche · Mont-Blanc</span>'
                f'{icon("expand")}</div>')

    def pill66(kind, dark=False, big=False):
        cls = " ".join(c for c, on in (("dark", dark), ("big", big)) if on)
        if kind == "legend":
            return f'<div class="ipill {cls}">{icon("legend", 20)}Légende</div>'
        return f'<div class="ipill {cls}">{present_chips(dark)}Mont-Blanc{icon("expand", 20)}</div>'

    light, darkbg = "rh-risque-B.jpg", "rh-sombre.jpg"
    rules_a = ("Au prochain lancement, il reste replié (le choix est gardé). Au changement de massif et à "
               "l" + Q + "arrivée d" + Q + "un nouveau bulletin, il reste replié et dit le massif et les niveaux "
               "du moment. Quand le niveau monte (le plus haut niveau du massif du centre dépasse celui du moment où "
               "il a été replié), il se rouvre seul, une fois. Le bandeau d" + Q + "IGN Pentes selon le bulletin a "
               "le même chevron et les mêmes règles (réponse Pente 21 : « comme le risque »).")
    screen("66-actuel-clair", "Aujourd'hui : le bandeau reste", ["Aujourd'hui", "Approché : carte"],
           phone(risk66(), light),
           "La couche de risque seule calque de données à l" + Q + "écran : le bandeau reste sous les trois "
           "pastilles, sans pastille « Légende » (spécification, § 5.12), et rien ne le cache, sauf éteindre la "
           "couche. « Bulletin » ouvre le bulletin du massif.", g8)
    screen("66-actuel-sombre", "Aujourd'hui, en thème sombre", ["Aujourd'hui", "Approché : carte"],
           phone(risk66(dark=True), darkbg),
           "Le même bandeau en thème sombre (20-sombre).", g8)
    screen("66-actuel-sombre-13", "Aujourd'hui, en sombre et texte × 1,3 (0.4.1206)",
           ["Aujourd'hui", "Approché : carte"],
           phone(risk66(dark=True, big=True, cut=True), darkbg),
           "Comme sur le téléphone, version d" + Q + "essai 0.4.1206 : le titre sur une ligne, coupé "
           "(« Risque d" + Q + "avalanche · Mont-… »), et les chiffres des cases coupés en bas (les cases gardent "
           "19 dp de haut). Ces deux défauts sont corrigés dans la branche depuis le commit 3de1532 (0.4.442), "
           "après la 0.4.1206 : les cases grandissent avec le chiffre (A, B, C ci-dessous) ; le titre passe sur "
           "deux lignes, ce que la question 36 vous demande de confirmer. Les pastilles du haut sont celles de la "
           "capture, à la taille normale.", g8)

    screen("66-A-ouvert-clair", "A · Un chevron sur le bandeau", ["Proposé", "Q35-A", "Approché : carte"],
           phone(risk66(ctl="collapse"), light),
           "Un chevron ⌃ au bout de la ligne des niveaux, sous « Bulletin » : le geste « la bande et un chevron » que "
           "vous avez choisi pour les panneaux (réponses Soleil 15 et 16). Le toucher replie le bandeau.", g8)
    screen("66-A-replie-clair", "A · Le bandeau replié", ["Proposé", "Q35-A", "Approché : carte"],
           phone(fold66(), light),
           "Replié : une bande d" + Q + "une ligne, à la même place, avec les niveaux du bulletin (2 et 3 "
           "cerclés), le massif et un chevron ⌄ ; la toucher rouvre le bandeau. " + rules_a, g8)
    screen("66-A-replie-sombre", "A · Replié, en thème sombre", ["Proposé", "Q35-A", "Approché : carte"],
           phone(fold66(dark=True), darkbg),
           "La bande repliée aux couleurs du bandeau sombre.", g8)
    screen("66-A-ouvert-sombre-13", "A · Ouvert, en sombre et texte × 1,3", ["Proposé", "Q35-A", "Q36-A",
                                                                              "Approché : carte"],
           phone(risk66(dark=True, big=True, ctl="collapse"), darkbg),
           "Le chevron au bout de la ligne des niveaux ; le titre sur deux lignes (question 36, A) ; les cases grandissent "
           "avec le chiffre (corrigé depuis 3de1532).", g8)
    screen("66-A-replie-sombre-13", "A · Replié, en sombre et texte × 1,3", ["Proposé", "Q35-A",
                                                                             "Approché : carte"],
           phone(fold66(dark=True, big=True), darkbg),
           "La bande repliée garde une ligne au texte × 1,3.", g8)

    rules_b = ("Au prochain lancement, la pastille reste (le choix est gardé). Au changement de massif et à "
               "l" + Q + "arrivée d" + Q + "un nouveau bulletin, rien ne bouge à l" + Q + "écran : la section du "
               "risque de la légende suit. Quand le niveau monte, le bandeau ressort de la pastille, une fois. "
               "IGN Pentes selon le bulletin : même ✕, même pastille ; sa section de la légende existe déjà "
               "(version d" + Q + "essai, § 3.9).")
    screen("66-B-ouvert-clair", "B · Un ✕ sur le bandeau", ["Proposé", "Q35-B", "Approché : carte"],
           phone(risk66(ctl="close"), light),
           "Un ✕ au bout de la ligne des niveaux, sous « Bulletin » : le bandeau se range dans la pastille « Légende ».", g8)
    screen("66-B-range-clair", "B · Rangé dans la pastille « Légende »", ["Proposé", "Q35-B",
                                                                          "Approché : carte"],
           phone(pill66("legend"), light),
           "La pastille « Légende » des couches (aperçu 15-legende de la session des couches), sous les trois "
           "autres ; la toucher ouvre la légende, avec la section du risque. Les niveaux ne se voient plus sur la "
           "carte. " + rules_b, g8)
    screen("66-B-range-sombre", "B · Rangé, en thème sombre", ["Proposé", "Q35-B", "Approché : carte"],
           phone(pill66("legend", dark=True), darkbg),
           "La pastille aux couleurs des pastilles sombres.", g8)
    screen("66-B-ouvert-sombre-13", "B · Ouvert, en sombre et texte × 1,3", ["Proposé", "Q35-B", "Q36-A",
                                                                             "Approché : carte"],
           phone(risk66(dark=True, big=True, ctl="close"), darkbg),
           "Le ✕ au bout de la ligne des niveaux ; le titre sur deux lignes (question 36, A).", g8)
    screen("66-B-range-sombre-13", "B · Rangé, en sombre et texte × 1,3", ["Proposé", "Q35-B",
                                                                           "Approché : carte"],
           phone(pill66("legend", dark=True, big=True), darkbg),
           "La pastille « Légende » au texte × 1,3.", g8)

    screen("66-C-replie-clair", "C · Une pastille du risque", ["Proposé", "Q35-C", "Approché : carte"],
           phone(pill66("risk"), light),
           "Ouvert, le bandeau a le chevron ⌃ de A (66-A-ouvert-clair). Replié, il devient une pastille sous les "
           "trois autres, de leur forme : les niveaux du bulletin, le massif et un chevron ⌄ ; la toucher rouvre "
           "le bandeau. Elle cache moins de carte que la bande de A. Mêmes règles que A : " + rules_a[0].lower()
           + rules_a[1:], g8)
    screen("66-C-replie-sombre", "C · Replié, en thème sombre", ["Proposé", "Q35-C", "Approché : carte"],
           phone(pill66("risk", dark=True), darkbg),
           "La pastille du risque aux couleurs des pastilles sombres.", g8)
    screen("66-C-replie-sombre-13", "C · Replié, en sombre et texte × 1,3", ["Proposé", "Q35-C",
                                                                             "Approché : carte"],
           phone(pill66("risk", dark=True, big=True), darkbg),
           "La pastille du risque au texte × 1,3.", g8)

    screen("66-titre-B-sombre-13", "Titre, B · le massif sur la ligne des niveaux", ["Proposé", "Q36-B",
                                                                                     "Approché : carte"],
           phone(risk66(dark=True, big=True, ctl="collapse", title_b=True), darkbg),
           "Au texte × 1,3, le titre ne dit que « Risque d" + Q + "avalanche » et le massif ouvre la ligne des "
           "niveaux : « Mont-Blanc · 3 au-dessus de 2200 m… ». Avec A (66-A-ouvert-sombre-13), le titre passe sur "
           "deux lignes. À la taille normale, rien ne change dans les deux cas.", g8)

    # The index shows the groups in this order, each screen in the order written (10-massifs, written with the zone
    # screens, goes with the risk layer: round 5, defect 9).
    order = [g1, g2, g3, g4, g5, g6, g7, g8]
    SCREENS_LIST.sort(key=lambda s: order.index(s["group"]))


# Zone shape of the « Croquis » example, in px of the capture (real_maps.ZONE_PX).
ZONE_PX = [(560, 760), (905, 700), (1010, 1060), (900, 1500), (640, 1580), (470, 1250)]


# ---------------------------------------------------------------------------------------------------------------
# Pages
# ---------------------------------------------------------------------------------------------------------------

def page(body, title):
    return (f'<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>{esc(title)}</title>'
            f'<link rel="stylesheet" href="ecran.css"></head><body>{body}</body></html>')


def card(s):
    # The title is one block beside its number: the title is a flex row, so its text goes in one span, else each
    # word that does not wrap (.tie) would be a block of its own (round 12, 09-neige-propose in three columns).
    return (f'<div class="card"><div class="tags">{tagline(s["tags"])}</div><h1><span class="no">{s["num"]}'
            f'</span><span class="ti">{tie(esc(s["title"]))}</span></h1>{s["body"]}<p class="cap">{tie(s["cap"])}</p>'
            '</div>')


def write():
    os.makedirs(SCREENS, exist_ok=True)
    os.makedirs(IMG, exist_ok=True)
    build()
    with open(os.path.join(SCREENS, "ecran.css"), "w") as f:
        f.write(CSS)
    for old in os.listdir(SCREENS):
        if old.endswith(".html"):
            os.remove(os.path.join(SCREENS, old))
    for s in SCREENS_LIST:
        with open(os.path.join(SCREENS, s["name"] + ".html"), "w") as f:
            f.write(page(card(s), s["title"]))
    write_index()
    print(f"{len(SCREENS_LIST)} screens")


def write_index():
    groups = []
    for s in SCREENS_LIST:
        if not groups or groups[-1][0] != s["group"]:
            groups.append((s["group"], []))
        groups[-1][1].append(s)
    parts = ['<div class="idx"><h1 style="font-size:24px">P41.1 et P41.2 — pente, avalanche, zone, saison : '
             'aperçus</h1><p class="cap">Quinzième version, après vos réponses du 2026-12-12 : le curseur de la '
             'pente minimale (17), le lien du bulletin (18), l' + Q + 'action « Bulletin » (19), la phrase du bulletin '
             'dans un cadre (20 : 16-icones-B) et le bandeau d' + Q + 'IGN Pentes qui laisse, comme celui du risque, '
             'la place à la légende (21 : aucune image ne change) ; la couche dans le groupe « Données ouvertes » '
             '(votre réponse à la question 21 de la session des couches : les dialogues de 16 sur cette page). Toutes '
             'les questions ont leur réponse. Choix « Retenu » et « Non retenu » (réponses du 2026-12-09 et du '
             '2026-12-12), pentes en degrés ; sur les '
             'captures réelles de l' + Q + 'application (411 × 914 dp, 0.4.293) et sur des cartes libres seulement '
             '(SnowBase Map, IGN Pentes, OpenStreetMap). Une légende qui nomme une capture retirée le 2026-12-09 '
             '(elle montrait IGN SCAN 25 Touristique) le dit. Chaque image ouvre son écran HTML. Questions : '
             '<code>questions.md</code> ; rapport : <code>rapport.md</code> ; spécification : '
             '<code>docs/specs/slope-zone-maps.md</code>.</p>'
             '<p class="cap"><b>Cartes</b> (crédits de <code>builtin-sources.aqx</code>, tels que l' + Q + 'application '
             'les écrit) : SnowBase Map et Pistes Layer, « OpenStreetMap contributors (CC-BY-SA) » ; OpenStreetMap, '
             '« (c) OpenStreetMap contributors » ; IGN Pentes (montagne), « IGN » ; Traces_ski_yeti_api, « PETZL » ; '
             'relief (Terrarium), « Mapzen, AWS Open Data Terrain Tiles ». Massifs des bulletins : EAWS (CC0) ; '
             'frontières des pays : « © contributeurs OpenStreetMap (ODbL) ».</p>']
    parts = [tie(p) for p in parts]
    for title, items in groups:
        parts.append(f'<h2 style="font:500 19px Roboto;color:#163A4A;margin:28px 0 10px">{tie(esc(title))}</h2>'
                     '<div style="display:flex;flex-wrap:wrap;gap:16px;align-items:flex-start">')
        for s in items:
            parts.append(f'<a href="ecrans/{s["name"]}.html" style="text-decoration:none;width:230px">'
                         f'<img src="{s["name"]}.png" style="width:230px;display:block;border-radius:6px;'
                         f'box-shadow:0 0 0 1px #B7C6CC" alt=""><div class="cap" style="margin-top:6px"><b>'
                         f'{esc(s["name"])}</b> · {tie(esc(s["title"]))}</div></a>')
        parts.append("</div>")
    parts.append("</div>")
    with open(os.path.join(OUT, "index.html"), "w") as f:
        f.write('<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>P41 — aperçus</title>'
                f'<link rel="stylesheet" href="ecrans/ecran.css"></head><body style="background:#F4F7F8">'
                f'{"".join(parts)}</body></html>')


# ---------------------------------------------------------------------------------------------------------------
# Calibration: three real screens drawn with the same pieces, to lay over the captures (calibrate.js)
# ---------------------------------------------------------------------------------------------------------------

def calibrate():
    write()
    p = cond_panel("SnowBase Map", zoom_row(None) + altitude_rows(1550), None, add=False)
    sheets = {
        "conditions-snowbase": phone(dock(p), "rh.jpg"),
        "cartes-et-calques-rando-hiver": phone(layers_sheet("".join(layer_row(n, t) for n, t in LAYERS),
                                                            "Rando Hiver", 5, 5), "rh-cartes.jpg"),
        "fiche-ign-pentes": phone(
            '<div class="sheet">' + head("IGN Pentes (montagne)", "Rando Hiver · 1re carte sur 5", back=True)
            + '<div class="top1"><img src="img/vignette-ign-pentes-grande.png" alt=""><div><div class="tt">'
              'Actif au zoom 14</div><div class="ts">Visible à partir du zoom 13</div></div>'
              '<span class="sw" style="top:33px"></span></div>' + opacity_block(30, 0.30)
            + frow("tune", "Conditions d" + Q + "affichage", "À partir du zoom 13 · toutes altitudes")
            + frow("palette", "Couleurs", "Normal · couleurs d" + Q + "origine") + order_row("1re", 5)
            + frow("more", "Plus", "Détails · mettre à jour · ne plus afficher") + '<div class="end"></div></div>',
            "rh-cartes.jpg"),
    }
    for name, body in sheets.items():
        with open(os.path.join(SCREENS, f"_calib-{name}.html"), "w") as f:
            f.write(page(body, name).replace("<body>", '<body style="margin:0">'))
    print("calibration pages: ecrans/_calib-*.html")


def compare(shots):
    """Lays each calibration shot (node capture.js ecrans <shots> --phone 2.625) over its capture: <name>-diff.png
    shows the capture left, the replica right and their mean in the middle."""
    import real_maps  # numpy, SciPy: only for this command
    for name in os.listdir(shots):
        if not (name.startswith("_calib-") and name.endswith(".png")):
            continue
        real = name[len("_calib-"):-len(".png")]
        a = Image.open(real_maps.capture_path(real + ".jpg")).convert("RGB")  # from the history once removed
        b = Image.open(os.path.join(shots, name)).convert("RGB").resize(a.size, Image.LANCZOS)
        out = Image.new("RGB", (a.width * 3, a.height), "white")
        out.paste(a, (0, 0))
        out.paste(Image.blend(a, b, 0.5), (a.width, 0))
        out.paste(b, (a.width * 2, 0))
        out.resize((out.width // 3, out.height // 3), Image.LANCZOS).save(os.path.join(shots, real + "-diff.png"))
        print(real)


# ---------------------------------------------------------------------------------------------------------------
# PNG: 24-bit colour, every pixel as Chromium drew it
# ---------------------------------------------------------------------------------------------------------------

def pack(names=None):
    """The PNG of the folder (or only [names], just captured) recompressed in 24-bit colour: every pixel as Chromium
    drew it. A palette of 256 colours lost hues with dithering (spots: round 4, defect 11) and without it (the ring,
    the GPS icon, the blue pistes, the violet borders, the thumbnails: round 5, defect 1)."""
    total = 0
    for name in sorted(names or os.listdir(OUT)):
        if not name.endswith(".png"):
            continue
        path = os.path.join(OUT, name)
        Image.open(path).convert("RGB").save(path, optimize=True)
        total += os.path.getsize(path)
    print(f"packed, {total / 1e6:.1f} MB")


def parse_questions(text):
    """questions.md: for each question, its text up to its choices, its choices (text) and the first one (mine)."""
    qs, cur, opt = {}, None, None
    for line in text.splitlines():
        m = re.match(r"\*\*(\d+)\.", line)
        if m:
            cur = qs.setdefault(m.group(1), {"intro": line, "options": {}, "first": None})
            opt = None
            continue
        if cur is None or line.startswith("#"):
            cur = None if line.startswith("#") else cur
            continue
        m = re.match(r"- \*\*([A-Z])\.", line)
        if m:
            opt = m.group(1)
            cur["options"][opt] = line
            cur["first"] = cur["first"] or opt
        elif opt and line.startswith("  "):
            cur["options"][opt] += " " + line.strip()
        elif not cur["options"] and line.strip():
            cur["intro"] += " " + line.strip()
        else:
            opt = None
    return qs


def cited(text):
    return set(re.findall(r"`(\d\d-[A-Za-z0-9-]+)`", text))


# The slopes of the previews in percent (tan 5.4°, 25°, 30°, 35°, 40°, 60°; 100 % = 45° is checked apart, since an
# opacity can be 100 %): written on a screen, they mean a slope in percent.
SLOPE_PCT = {9, 47, 58, 70, 84, 173}

# The captures removed on 2026-12-09, which showed IGN SCAN 25 Touristique (docs/previews/p41-captures/README.md,
# « Retirées le 2026-12-09 »): a caption or questions.md that names one says so just after the name.
REMOVED_CAPTURES = (
    "cartes-et-calques-rando-hiver", "conditions-snowbase", "conditions-zoom-altitude-et-ou",
    "conditions-zoom-altitude-sombre", "croquis-forme-zone", "dialogue-zoom-du-calque", "fiche-ign-pentes",
    "rando-hiver-z10-chamonix-zermatt", "rando-hiver-z11-chamonix", "rando-hiver-z14-ign-pentes-100",
    "rando-hiver-z14-mode-nuit", "rando-hiver-z14-reference", "rando-hiver-z14-sans-ign-pentes",
    "rando-hiver-z14-sans-snowbase", "rando-hiver-z14")
REMOVED_NAME = re.compile(r"(?<![\w-])(" + "|".join(map(re.escape, REMOVED_CAPTURES)) + r")(?![\w-])")


def check():
    """Cross-references between the screens, questions.md, the spec and rapport.md: every image named exists, every
    image is shown by a question; the tags follow the one rule (the choices an image shows are those of the questions
    that name it, each with its letter: after « Retenu » the user's answer, after « Non retenu » the other choices of
    a question answered, after « Recommandé » or « Variante » those of a question not answered yet, as its first
    choice or not; a choice of the layers session after « Retenu » or « Non retenu » as the user answered it; every
    other tag is defined, in bold, by the rule of questions.md); every slope in degrees (question
    2, answer B): no screen but 02-A-pourcents (choice A, not retained) writes a slope in percent; every slope given
    in degrees and in percent agrees (100 tan); the example bulletin is the same everywhere."""
    pngs = sorted(f[:-4] for f in os.listdir(OUT) if f.endswith(".png"))
    texts = {name: open(path, encoding="utf-8").read() for name, path in (
        ("questions.md", os.path.join(OUT, "questions.md")), ("rapport.md", os.path.join(OUT, "rapport.md")),
        ("spec", os.path.join(ROOT, "docs", "specs", "slope-zone-maps.md")))}

    def plain(raw):
        raw = re.sub(r'<span class="tie">([^<]*)</span>', r"\1", raw)  # tie's spans hold a word, not a gap
        return html.unescape(re.sub(r"<[^>]+>", " ", raw))

    screens = {}
    for f in sorted(os.listdir(SCREENS)):
        if f.endswith(".html") and f[:2].isdigit():
            raw = open(os.path.join(SCREENS, f), encoding="utf-8").read()
            texts[f] = plain(raw)
            body, cap = raw.split("</h1>", 1)[1].split('<p class="cap">', 1)
            screens[f[:-5]] = (re.findall(r'<span class="tag[^"]*">([^<]+)</span>', raw), plain(body), plain(cap))
    problems = []
    theirs = couches_images()
    for name, text in texts.items():
        for tok in set(re.findall(r"`(\d\d(?:-[A-Za-z0-9-]+)?)`", text) + re.findall(r"\b(\d\d-[A-Za-z][\w-]*)", text)):
            if tok.isdigit() and name == "spec" and tok not in {p[:2] for p in pngs}:
                continue  # a number, not an image (e.g. `87`, the hexadecimal of the orientations)
            if tok in theirs and tok not in pngs and "session des couches" in text:
                continue  # an image of the layers session, in a text that says whose it is
            if not any(p == tok or p.startswith(tok + "-") for p in pngs):
                problems.append(f"{name}: no image {tok}")
    problems += [f"questions.md: image {p} shown by no question" for p in pngs if p not in texts["questions.md"]]

    qs = parse_questions(texts["questions.md"])
    answer, first = question_choices()
    n_tags = n_ext = 0
    for name, (tags, body, cap) in screens.items():
        today = tags[0] == "Aujourd'hui"
        if tags[0] not in ("Aujourd'hui", "Proposé"):
            problems.append(f"{name}: first tag « {tags[0]} »")
        have, label = {}, None
        for t in tags:
            if re.fullmatch(r"Q\d+", t):
                problems.append(f"{name}: tag {t} without its letter")
            if t in LABELS:
                label = t
            e = EXT_CHOICE.fullmatch(t)
            if e:
                n_ext += 1
                if f"**{t}**" not in texts["questions.md"]:
                    problems.append(f"{name}: tag « {t} » defined nowhere in questions.md")
                elif label != ext_label(*e.groups()):
                    problems.append(f"{name}: {t} after « {label} »")
                continue
            m = CHOICE.fullmatch(t)
            if not m:
                if f"**{t}**" not in texts["questions.md"]:  # each tag is defined by the rule of questions.md
                    problems.append(f"{name}: tag « {t} » defined nowhere in questions.md")
                continue
            n_tags += 1
            q, x = m.groups()
            have.setdefault(q, set()).add(x)
            if q not in qs or x not in qs[q]["options"]:
                problems.append(f"{name}: tag {t} is no option of questions.md")
            elif label != choice_label(q, x, answer, first):
                problems.append(f"{name}: {t} after « {label} »")
        need = {}
        for q, d in qs.items():
            for x, text in d["options"].items():
                if name in cited(text):
                    need.setdefault(q, set()).add(x)
            m = re.search(r"Images? (.*?(?:`|\)))\.(?:\s|$)", d["intro"])
            if m and not today and name in cited(m.group(1)):
                need.setdefault(q, set())
        if set(have) != set(need) or any(not xs <= have.get(q, set()) for q, xs in need.items()):
            problems.append(f"{name}: tags {sorted(have.items())}, named by {sorted(need.items())}")
        # Question 2, answer B: the slopes in degrees on every screen but the choice not retained.
        if name != "02-A-pourcents":
            for m in re.finditer(r"(?<![\d,])(\d+)(?:[ \u00a0\u202f]?[-–][ \u00a0\u202f]?\d+)?[ \u00a0\u202f]?%", body):
                v = int(m.group(1))
                if v in SLOPE_PCT or (v == 100 and "Opacité" not in body[max(0, m.start() - 12):m.start()]):
                    problems.append(f"{name}: a slope in percent, « {m.group(0)} »")
        elif not re.search(r"dès 70[ \u00a0\u202f]?%", body):
            problems.append(f"{name}: the choice in percent no longer shows « dès 70 % »")

    # Every capture removed on 2026-12-09 named in a caption or in questions.md: « retirée le 2026-12-09 » follows.
    n_removed = 0
    for name, text in texts.items():
        if name in ("rapport.md", "spec"):
            continue  # their histories name the removed captures as such
        for m in REMOVED_NAME.finditer(text):
            n_removed += 1
            after = re.sub(r"\s+", " ", text[m.end():m.end() + 48].replace("\u00a0", " ").replace("\u202f", " "))
            if "retirée le 2026-12-09" not in after:
                problems.append(f"{name}: the removed capture {m.group(1)} without « retirée le 2026-12-09 »")

    sp_ = r"[   ]?"
    pairs = 0
    for name, text in texts.items():
        found = [(a, b) for a, b in re.findall(r"(\d+(?:,\d)?)°" + sp_ + r"=" + sp_ + r"(\d+)" + sp_ + "%", text)]
        found += [(a, b) for b, a in re.findall(r"(\d+)" + sp_ + r"%" + sp_ + r"\((\d+(?:,\d)?)°\)", text)]
        found += re.findall(r"(\d+(?:,\d)?)°" + sp_ + r"\((\d+)" + sp_ + r"%\)", text)
        for a, b in found:
            pairs += 1
            if round(100 * math.tan(math.radians(float(a.replace(",", "."))))) != int(b):
                problems.append(f"{name}: {a}° is not {b} %")
        for m in re.finditer(r"(\d) au-dessus de 2200" + sp_ + r"m, (\d) en dessous", text):
            if m.groups() != ("3", "2"):
                problems.append(f"{name}: another example bulletin, {m.group(0)}")
    opts = sum(len(d["options"]) for d in qs.values())
    print(f"{len(pngs)} images, {opts} options, {n_tags} choice tags, {n_ext} of the layers session, {pairs} slopes "
          f"in ° and %, {n_removed} removed captures named")
    print("\n".join(problems) if problems else "no problem")


if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else "write"
    if cmd == "write":
        write()
    elif cmd == "pack":
        pack(sys.argv[2:])
    elif cmd == "check":
        check()
    elif cmd == "calibrate":
        calibrate()
    elif cmd == "compare":
        compare(sys.argv[2])
    else:
        raise SystemExit(__doc__)
