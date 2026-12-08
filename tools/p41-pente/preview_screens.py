#!/usr/bin/env python3
"""Screens of the P41.1 / P41.2 previews (docs/previews/p41-pente-zone/).

Writes one HTML file per screen in ecrans/ (a 400 px card: tags, title, the 360 x 760 phone, a caption), copies the
map images drawn by preview_images.py as JPEG next to them, and the overview page index.html. capture.js then turns
each card into a PNG at device scale 2.

    python3 preview_screens.py write <dir of preview_images.py output> <dir of the Robolectric renders>
    node capture.js ../../docs/previews/p41-pente-zone/ecrans ../../docs/previews/p41-pente-zone
    python3 preview_screens.py pack     # PNG in 256 colours (median cut, dithered): a third of the weight
"""
import html
import math
import os
import sys

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.abspath(os.path.join(HERE, "..", ".."))
OUT = os.path.join(ROOT, "docs", "previews", "p41-pente-zone")
SCREENS = os.path.join(OUT, "ecrans")
IMG = os.path.join(SCREENS, "img")

NB = " "  # non-breaking space

# Material icons (24 x 24), the ones the app uses.
ICONS = {
    "close": "M19 6.41L17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z",
    "back": "M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z",
    "edit": "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39"
            "-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z",
    "reset": "M12 5V2L8 6l4 4V7c3.31 0 6 2.69 6 6 0 2.97-2.17 5.43-5 5.91v2.02c3.95-.49 7-3.85 7-7.93 0-4.42-3.58-8-8"
             "-8zm-6 8c0-1.65.67-3.15 1.76-4.24L6.34 7.34C4.9 8.79 4 10.79 4 13c0 4.08 3.05 7.44 7 7.93v-2.02c-2.83"
             "-.48-5-2.94-5-5.91z",
    "add": "M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z",
    "chevron": "M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z",
    "expand": "M16.59 8.59L12 13.17 7.41 8.59 6 10l6 6 6-6z",
    "map": "M20.5 3l-.16.03L15 5.1 9 3 3.36 4.9c-.21.07-.36.25-.36.48V20.5c0 .28.22.5.5.5l.16-.03L9 18.9l6 2.1 5.64"
           "-1.9c.21-.07.36-.25.36-.48V3.5c0-.28-.22-.5-.5-.5zM15 19l-6-2.11V5l6 2.11V19z",
    "terrain": "M14 6l-3.75 5 2.85 3.8-1.6 1.2C9.81 13.75 7 10 7 10l-6 8h22L14 6z",
    "flag": "M14.4 6L14 4H5v17h2v-7h5.6l.4 2h7V6z",
    "gps": "M12 8c-2.21 0-4 1.79-4 4s1.79 4 4 4 4-1.79 4-4-1.79-4-4-4zm8.94 3c-.46-4.17-3.77-7.48-7.94-7.94V1h-2v2.06C6.83"
           " 3.52 3.52 6.83 3.06 11H1v2h2.06c.46 4.17 3.77 7.48 7.94 7.94V23h2v-2.06c4.17-.46 7.48-3.77 7.94-7.94H23v-2"
           "h-2.06zM12 19c-3.87 0-7-3.13-7-7s3.13-7 7-7 7 3.13 7 7-3.13 7-7 7z",
    "eye": "M12 4.5C7 4.5 2.73 7.61 1 12c1.73 4.39 6 7.5 11 7.5s9.27-3.11 11-7.5c-1.73-4.39-6-7.5-11-7.5zM12 17c-2.76 0"
           "-5-2.24-5-5s2.24-5 5-5 5 2.24 5 5-2.24 5-5 5zm0-8c-1.66 0-3 1.34-3 3s1.34 3 3 3 3-1.34 3-3-1.34-3-3-3z",
    "drag": "M11 18c0 1.1-.9 2-2 2s-2-.9-2-2 .9-2 2-2 2 .9 2 2zm-2-8c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0-6c-1.1"
            " 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm6 4c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9"
            " 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
    "tune": "M3 17v2h6v-2H3zM3 5v2h10V5H3zm10 16v-2h8v-2h-8v-2h-2v6h2zM7 9v2H3v2h4v2h2V9H7zm14 4v-2H11v2h10zm-6-4h2V7h4V5"
            "h-4V3h-2v6z",
    "palette": "M12 3c-4.97 0-9 4.03-9 9s4.03 9 9 9c.83 0 1.5-.67 1.5-1.5 0-.39-.15-.74-.39-1.01-.23-.26-.38-.61-.38"
               "-.99 0-.83.67-1.5 1.5-1.5H16c2.76 0 5-2.24 5-5 0-4.42-4.03-8-9-8zm-5.5 9c-.83 0-1.5-.67-1.5-1.5S5.67 9"
               " 6.5 9 8 9.67 8 10.5 7.33 12 6.5 12zm3-4C8.67 8 8 7.33 8 6.5S8.67 5 9.5 5s1.5.67 1.5 1.5S10.33 8 9.5 8z"
               "m5 0c-.83 0-1.5-.67-1.5-1.5S13.67 5 14.5 5s1.5.67 1.5 1.5S15.33 8 14.5 8zm3 4c-.83 0-1.5-.67-1.5-1.5S16.67"
               " 9 17.5 9s1.5.67 1.5 1.5-.67 1.5-1.5 1.5z",
    "up": "M4 12l1.41 1.41L11 7.83V20h2V7.83l5.58 5.59L20 12l-8-8-8 8z",
    "down": "M20 12l-1.41-1.41L13 16.17V4h-2v12.17l-5.58-5.59L4 12l8 8 8-8z",
    "more": "M12 8c1.1 0 2-.9 2-2s-.9-2-2-2-2 .9-2 2 .9 2 2 2zm0 2c-1.1 0-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2zm0 6c-1.1 0"
            "-2 .9-2 2s.9 2 2 2 2-.9 2-2-.9-2-2-2z",
    "info": "M11 7h2v2h-2zm0 4h2v6h-2zm1-9C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8"
            "-3.59-8-8s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8z",
    "warning": "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z",
    "key": "M12.65 10C11.83 7.67 9.61 6 7 6c-3.31 0-6 2.69-6 6s2.69 6 6 6c2.61 0 4.83-1.67 5.65-4H17v4h4v-4h2v-4H12.65z"
           "M7 14c-1.1 0-2-.9-2-2s.9-2 2-2 2 .9 2 2-.9 2-2 2z",
    "event": "M17 12h-5v5h5v-5zM16 1v2H8V1H6v2H5c-1.11 0-1.99.9-1.99 2L3 19c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9"
             "-2-2-2h-1V1h-2zm3 18H5V8h14v11z",
    "explore": "M12 10.9c-.61 0-1.1.49-1.1 1.1s.49 1.1 1.1 1.1c.61 0 1.1-.49 1.1-1.1s-.49-1.1-1.1-1.1zM12 2C6.48 2 2"
               " 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm2.19 12.19L6 18l3.81-8.19L18 6l-3.81 8.19z",
    "snow": "M22 11h-4.17l3.24-3.24-1.41-1.42L15 11h-2V9l4.66-4.66-1.42-1.41L13 6.17V2h-2v4.17L7.76 2.93 6.34 4.34 11 9v2"
            "H9L4.34 6.34 2.93 7.76 6.17 11H2v2h4.17l-3.24 3.24 1.41 1.42L9 13h2v2l-4.66 4.66 1.42 1.41L11 17.83V22h2v"
            "-4.17l3.24 3.24 1.42-1.41L13 15v-2h2l4.66 4.66 1.41-1.42L17.83 13H22z",
    "open": "M19 19H5V5h7V3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2v-7h-2v7zM14 3v2h3.59l-9.83 9.83 1.41"
            " 1.41L19 6.41V10h2V3h-7z",
    "check": "M9 16.17L4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z",
    "search": "M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61"
              " 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01"
              " 14 9.5 11.99 14 9.5 14z",
    "share": "M18 16.08c-.76 0-1.44.3-1.96.77L8.91 12.7c.05-.23.09-.46.09-.7s-.04-.47-.09-.7l7.05-4.11c.54.5 1.25.81"
             " 2.04.81 1.66 0 3-1.34 3-3s-1.34-3-3-3-3 1.34-3 3c0 .24.04.47.09.7L8.04 9.81C7.5 9.31 6.79 9 6 9c-1.66 0-3"
             " 1.34-3 3s1.34 3 3 3c.79 0 1.5-.31 2.04-.81l7.12 4.16c-.05.21-.08.43-.08.65 0 1.61 1.31 2.92 2.92 2.92"
             " 1.61 0 2.92-1.31 2.92-2.92s-1.31-2.92-2.92-2.92z",
    "bookmark": "M21 7h-2v2h-2V7h-2V5h2V3h2v2h2v2zm-2 14l-7-3-7 3V5c0-1.1.9-2 2-2h7c-.63.84-1 1.87-1 3 0 2.76 2.24 5 5"
                " 5 .34 0 .68-.03 1-.1V21z",
    "help": "M11 18h2v-2h-2v2zm1-16C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 18c-4.41 0-8-3.59-8-8"
            "s3.59-8 8-8 8 3.59 8 8-3.59 8-8 8zm0-14c-2.21 0-4 1.79-4 4h2c0-1.1.9-2 2-2s2 .9 2 2c0 2-3 1.75-3 5h2c0-2.25"
            " 3-2.5 3-5 0-2.21-1.79-4-4-4z",
    "cloud_off": "M19.35 10.04C18.67 6.59 15.64 4 12 4c-1.48 0-2.85.43-4.01 1.17l1.46 1.46C10.21 6.23 11.08 6 12 6c3.04"
                 " 0 5.5 2.46 5.5 5.5v.5H19c1.66 0 3 1.34 3 3 0 1.13-.64 2.11-1.56 2.62l1.45 1.45C23.16 18.16 24 16.68"
                 " 24 15c0-2.64-2.05-4.78-4.65-4.96zM3 5.27l2.75 2.74C2.56 8.15 0 10.77 0 14c0 3.31 2.69 6 6 6h11.73l2"
                 " 2L21 20.73 4.27 4 3 5.27zM7.73 10l8 8H6c-2.21 0-4-1.79-4-4s1.79-4 4-4h1.73z",
    "globe": "M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-1 17.93c-3.95-.49-7-3.85-7-7.93 0-.62"
             ".08-1.21.21-1.79L9 15v1c0 1.1.9 2 2 2v1.93zm6.9-2.54c-.26-.81-1-1.39-1.9-1.39h-1v-3c0-.55-.45-1-1-1H8v-2"
             "h2c.55 0 1-.45 1-1V7h2c1.1 0 2-.9 2-2v-.41c2.93 1.19 5 4.06 5 7.41 0 2.08-.8 3.97-2.1 5.39z",
    "schedule": "M11.99 2C6.47 2 2 6.48 2 12s4.47 10 9.99 10C17.52 22 22 17.52 22 12S17.52 2 11.99 2zM12 20c-4.42 0-8"
                "-3.58-8-8s3.58-8 8-8 8 3.58 8 8-3.58 8-8 8zm.5-13H11v6l5.25 3.15.75-1.23-4.5-2.67z",
    "history": "M13 3c-4.97 0-9 4.03-9 9H1l3.89 3.89.07.14L9 12H6c0-3.87 3.13-7 7-7s7 3.13 7 7-3.13 7-7 7c-1.93 0-3.68"
               "-.79-4.94-2.06l-1.42 1.42C8.27 19.99 10.51 21 13 21c4.97 0 9-4.03 9-9s-4.03-9-9-9zm-1 5v5l4.28 2.54.72"
               "-1.21-3.5-2.08V8H12z",
    "shape": "M12 2.5l9 6.55-3.44 10.45H6.44L3 9.05z",
    "draw": "M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25z",
}


def icon(name, size=24, color="currentColor", cls=""):
    c = f' class="{cls}"' if cls else ""
    return (f'<svg{c} width="{size}" height="{size}" viewBox="0 0 24 24" fill="{color}" aria-hidden="true">'
            f'<path d="{ICONS[name]}"/></svg>')


def esc(text):
    return html.escape(text, quote=False)


# ---------------------------------------------------------------------------------------------------------------
# Building blocks of a screen
# ---------------------------------------------------------------------------------------------------------------

def nav(selected="Cartes"):
    items = [("terrain", "Menu"), ("map", "Cartes"), ("flag", "Traces"), ("gps", "Position")]
    cells = "".join(
        f'<div class="nv{" on" if label == selected else ""}"><span class="pl">{icon(i)}</span>'
        f'<span class="lb">{label}</span></div>' for i, label in items)
    return f'<div class="nav">{cells}</div>'


def stack(*parts):
    """Things anchored at the bottom of the screen, top to bottom (the bar above the panel, as in the app)."""
    return f'<div class="stack">{"".join(parts)}</div>'


def band(title, subtitle=None, end="close", start=None):
    sub = f'<div class="s">{subtitle}</div>' if subtitle else ""
    lead = f'<span class="ib">{icon(start)}</span>' if start else ""
    tail = f'<span class="ib">{icon(end)}</span>' if end else ""
    pad = " lead" if start else ""
    return f'<div class="band{pad}">{lead}<div class="bt"><div class="t">{title}</div>{sub}</div>{tail}</div>'


def panel(title, subtitle, body, cls="", style=""):
    return (f'<div class="panel {cls}" style="{style}">{band(title, subtitle)}'
            f'<div class="pb">{body}</div></div>')


def pill(text, pencil=True, grey=False):
    pen = icon("edit", 14) if pencil else ""
    g = " grey" if grey else ""
    return f'<span class="pill{g}">{text}{pen}</span>'


def bar(lo, hi, marker=None, active=True):
    """A RangeBar: fractions 0..1 of its two handles, the tertiary cursor."""
    state = "act" if active else "ina"
    s = (f'<div class="rb {state}"><div class="tr"></div>'
         f'<div class="seg" style="left:{lo * 100:.1f}%;width:{(hi - lo) * 100:.1f}%"></div>'
         f'<div class="th" style="left:{lo * 100:.1f}%"></div><div class="th" style="left:{hi * 100:.1f}%"></div>')
    if marker is not None:
        s += f'<div class="mk" style="left:{marker * 100:.1f}%"></div>'
    return s + "</div>"


def end_icon(kind):
    if kind == "reset":
        return f'<span class="ib">{icon("reset", 24, "#163A4A")}</span>'
    if kind == "remove":
        return f'<span class="ib">{icon("close", 20, "#506169")}</span>'
    if kind == "chevron":
        return f'<span class="ib">{icon("chevron", 24, "#506169")}</span>'
    return '<span class="ib"></span>'


def row(label, value, right, end="reset", tall=False, note=None):
    t = " tall" if tall else ""
    n = f'<div class="nt">{note}</div>' if note else ""
    return (f'<div class="row{t}"><div class="lab"><div class="n">{label}</div>{value}{n}</div>'
            f'<div class="rt">{right}</div>{end_icon(end)}</div>')


def bar_labels(a, b, c):
    mid = f'<span class="cur">{b}</span>' if b else "<span></span>"
    return f'<div class="bl"><span>{a}</span>{mid}<span>{c}</span></div>'


SECTORS = ["N", "NE", "E", "SE", "S", "SO", "O", "NO"]


def rose(size, lit, on="#163A4A", off="#E2ECEF", labels=True, font=None):
    c = size / 2.0
    big = size / 2.0 - 1
    small = size * 0.18
    parts = []
    for i, name in enumerate(SECTORS):
        a0 = math.radians(i * 45 - 22.5 - 90)
        a1 = math.radians(i * 45 + 22.5 - 90)
        p = [(c + big * math.cos(a0), c + big * math.sin(a0)), (c + big * math.cos(a1), c + big * math.sin(a1)),
             (c + small * math.cos(a1), c + small * math.sin(a1)), (c + small * math.cos(a0), c + small * math.sin(a0))]
        fill = on if name in lit else off
        parts.append(
            f'<path d="M{p[0][0]:.2f},{p[0][1]:.2f} A{big:.2f},{big:.2f} 0 0 1 {p[1][0]:.2f},{p[1][1]:.2f} '
            f'L{p[2][0]:.2f},{p[2][1]:.2f} A{small:.2f},{small:.2f} 0 0 0 {p[3][0]:.2f},{p[3][1]:.2f} Z" '
            f'fill="{fill}" stroke="#fff" stroke-width="1.5"/>')
        if labels:
            am = math.radians(i * 45 - 90)
            rm = (big + small) / 2.0 + 1
            tx, ty = c + rm * math.cos(am), c + rm * math.sin(am)
            fs = font or size * 0.11
            colour = "#fff" if name in lit else "#33454D"
            parts.append(f'<text x="{tx:.1f}" y="{ty + fs * 0.36:.1f}" font-size="{fs:.1f}" text-anchor="middle" '
                         f'font-weight="500" fill="{colour}">{name}</text>')
    return (f'<svg class="rose" width="{size}" height="{size}" viewBox="0 0 {size} {size}">'
            f'{"".join(parts)}</svg>')


def chips(names, selected=(), cls="chips"):
    out = []
    for n in names:
        on = n in selected
        tick = icon("check", 16) if on else ""
        out.append(f'<span class="chip{" on" if on else ""}">{tick}{n}</span>')
    return f'<div class="{cls}">{"".join(out)}</div>'


def segmented(names, selected, width=None):
    w = f' style="width:{width}px"' if width else ""
    cells = "".join(f'<span class="sg{" on" if n == selected else ""}">'
                    f'{icon("check", 16) if n == selected else ""}{n}</span>' for n in names)
    return f'<div class="seg3"{w}>{cells}</div>'


def scale(label, px, bottom):
    return (f'<div class="scale" style="bottom:{bottom}px"><div class="sl" style="width:{px:.0f}px"></div>'
            f'<span>{label}</span></div>')


PALETTES = {
    "A": ["#CCFF66", "#FFFF00", "#FF9900", "#FF0000", "checker"],
    "B": ["#FFECA0", "#FFCE40", "#FF8800", "#D62418", "#601050"],
    "C": ["rgba(214,36,24,.18)", "rgba(214,36,24,.32)", "rgba(214,36,24,.50)", "rgba(214,36,24,.68)",
          "rgba(214,36,24,.86)"],
}
LEVEL_NAMES = ["faible", "limité", "marqué", "fort", "très fort"]
IGN_CLASSES = [("30 à 35°", "rgb(250,230,40)"), ("35 à 40°", "rgb(245,150,20)"), ("40 à 45°", "rgb(225,30,30)"),
               ("45° et +", "rgb(150,60,150)")]


def swatch_style(colour):
    if colour == "checker":
        return "background:repeating-conic-gradient(#FF0000 0 25%,#000 0 50%) 0 0/8px 8px"
    return f"background:{colour}"


def level_legend(palette):
    cells = []
    for i, (colour, name) in enumerate(zip(PALETTES[palette], LEVEL_NAMES)):
        dark = palette == "B" and i >= 3 or palette == "A" and i >= 3 or palette == "C" and i >= 3
        cells.append(f'<div class="lv"><span class="sw{" dk" if dark else ""}" style="{swatch_style(colour)}">'
                     f'{i + 1}</span><span class="ln">{name}</span></div>')
    return f'<div class="levels">{"".join(cells)}</div>'


def strength_line(strong="#FF8800", pale="rgba(255,136,0,.32)"):
    return (f'<div class="str"><span class="sq" style="background:{strong}"></span>forte : versants NO à E du '
            f'bulletin<span class="sq" style="background:{pale}"></span>pâle : les autres</div>')


def banner(top_line, second_line, cls="", lead="schedule"):
    return (f'<div class="banner {cls}"><span class="bi">{icon(lead, 22)}</span><div><div class="b1">{top_line}</div>'
            f'<div class="b2">{second_line}</div></div><span class="ex">exemple</span></div>')


def bulletin_banner():
    return banner(f"Météo-France · 7 déc. 16{NB}h · Mont-Blanc",
                  f"valable le 8 déc. · 3 au-dessus de 2200{NB}m, 2 en dessous")


def legend_card(title, body, bottom=76, info=True):
    i = f'<span class="li">{icon("info", 20, "#506169")}</span>' if info else ""
    return (f'<div class="legend" style="bottom:{bottom + 8}px"><div class="lt"><span>{title}</span>{i}</div>'
            f'{body}</div>')


WARNING_30 = f'<div class="w30">Pentes de 30° et plus. Une pente sans couleur n\'est pas sûre.</div>'


# ---------------------------------------------------------------------------------------------------------------
# Page
# ---------------------------------------------------------------------------------------------------------------

TAG_LABELS = {"cur": "Actuel", "new": "Proposé", "reco": "Recommandé", "alt": "Variante", "warn": "Déconseillé",
              "src": None}


def card(num, title, tags, phone_html, caption):
    tag_html = "".join(f'<span class="tag {kind}">{text}</span>' for kind, text in tags)
    return f"""<!doctype html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=400">
<title>P41 · {esc(num)} · {esc(title)}</title>
<link rel="stylesheet" href="ecran.css">
</head>
<body>
<div class="card">
<div class="tags">{tag_html}</div>
<h1><span class="no">{num}</span>{title}</h1>
{phone_html}
<p class="cap">{caption}</p>
</div>
</body>
</html>
"""


def phone(inner, bg=None, pos="0 0", dim=False):
    style = f' style="background-image:url(img/{bg});background-position:{pos}"' if bg else ""
    scrim = '<div class="scrim"></div>' if dim else ""
    return f'<div class="phone"><div class="map"{style}></div>{scrim}{inner}</div>'


# ---------------------------------------------------------------------------------------------------------------
# The screens
# ---------------------------------------------------------------------------------------------------------------

S1_500M = 500 / (156543.03392804097 * math.cos(math.radians(45.985)) / 2 ** 14)
S2_2KM = 2000 / (156543.03392804097 * math.cos(math.radians(46.03)) / 2 ** 12)
S3_20KM = 20000 / (156543.03392804097 * math.cos(math.radians(46.0)) / 2 ** 10 * 1.5 * 2)


def zoom_row(low, marker=14, reset=True, active=True):
    if low is None:
        return row("Zoom", pill("tous"), bar(0, 1, marker / 20, active), end=None)
    return row("Zoom", pill(f"dès {low}"), bar(low / 20, 1, marker / 20, active), end="reset" if reset else None)


def altitude_rows(low, centre, end="reset", note=None, active=True, value=None):
    if low is None:
        r = row("Altitude", pill(value or "toutes"), bar(0, 1, centre / 4800, active), end=None, note=note)
    else:
        r = row("Altitude", pill(value or f"dès {low}"), bar(low / 4800, 1, centre / 4800, active), end=end,
                note=note)
    return r + bar_labels("0 m", f"centre {centre} m", "4800 m et +")


def slope_rows(low, centre, end="remove", active=True):
    if low is None:
        r = row("Pente", pill("toutes"), bar(0, 1, centre / 60, active), end=None)
    else:
        r = row("Pente", pill(f"{low}° et +"), bar(low / 60, 1, centre / 60, active), end=end)
    return r + bar_labels("0°", f"centre {centre}°", "60° et +")


def aspect_row(lit, summary, end="remove"):
    right = (f'<div class="asp">{rose(84, lit, font=10)}<div class="aspc">'
             f'{chips(["Nord", "Sud", "Toutes"], cls="chips col")}</div></div>')
    return row("Orientation", pill(summary, pencil=False), right, end=end, tall=True)


def add_button(label="Ajouter une condition"):
    return f'<div class="addb">{icon("add", 20)}<span>{label}</span></div>'


def logic(selected="ET"):
    return f'<div class="logic">{segmented(["ET", "OU"], selected, 168)}</div>'


def explain(text):
    return f'<div class="expl">{text}</div>'


def screens():
    out = []

    # 01 — today
    out.append(("01-actuel-conditions", card(
        "01", "Conditions d'affichage, aujourd'hui", [("cur", "Actuel"), ("src", "Test de rendu")],
        '<div class="phone"><img class="full" src="img/rendu-conditions.png" alt=""></div>',
        "Rendu Robolectric de <code>MapsPanelRenderTest.conditionsDay</code> (P20) : deux conditions, Zoom et "
        "Altitude, rien sur la pente, l'orientation, la zone ou la saison.")))

    out.append(("01-actuel-carte", card(
        "01", "« Rando Hiver », aujourd'hui", [("cur", "Actuel"), ("src", "Reconstitution")],
        phone(scale("500 m", S1_500M, 92) + stack(nav()), "carte-actuel.jpg"),
        "IGN Pentes à 30 % sur la carte d'hiver : mêmes couleurs sur tous les versants et à toutes les altitudes, "
        "quel que soit le bulletin. <b>Reconstitution</b> : classes de pente de l'IGN recalculées sur le modèle "
        "d'altitude (serveur de l'IGN fermé à la session), fond simplifié (relief ombré, courbes). Vallée de "
        "Chamonix, Le Tour et Aiguilles Rouges, zoom 14.")))

    # 02 — panel, variant A (recommended)
    body = (zoom_row(12) + altitude_rows(2200, 2350) + slope_rows(35, 38)
            + aspect_row(["NO", "N", "NE", "E"], "NO à E") + add_button() + logic()
            + explain(f"Dès le zoom 12 : au-dessus de 2200{NB}m, pentes de 35° et plus, versants NO à E, "
                      "seulement."))
    out.append(("02-A-panneau", card(
        "02-A", "Conditions : une ligne par condition ajoutée", [("new", "Proposé"), ("reco", "Recommandé")],
        phone(stack(nav(), panel("Conditions d'affichage", "IGN Pentes montagne", body)), "carte-conditions.jpg",
              "0 -24px"),
        "Le panneau garde Zoom et Altitude ; <b>Pente</b> et <b>Orientation</b> ont été ajoutées (✕ pour les "
        "retirer). La pente se règle comme l'altitude (barre de 0 à 60°, pastille pour saisir) ; l'orientation se "
        "touche sur la rose. Au-dessus : IGN Pentes seulement sur les pentes de 35° et plus, versants NO à E, "
        "au-dessus de 2200 m.")))

    menu = (
        '<div class="menu">'
        f'<div class="mi">{icon("terrain", 22, "#163A4A")}<div><div class="m1">Pente</div>'
        '<div class="m2">entre deux pentes, de 0 à 60°</div></div></div>'
        f'<div class="mi">{icon("explore", 22, "#163A4A")}<div><div class="m1">Orientation</div>'
        '<div class="m2">les versants choisis : nord, sud…</div></div></div>'
        f'<div class="mi">{icon("globe", 22, "#163A4A")}<div><div class="m1">Zone</div>'
        '<div class="m2">un pays, un massif ou une forme</div></div></div>'
        f'<div class="mi">{icon("event", 22, "#163A4A")}<div><div class="m1">Saison</div>'
        '<div class="m2">des dates, chaque année</div></div></div>'
        f'<div class="mi off">{icon("warning", 22, "#9AA8AE")}<div><div class="m1">Suivre le bulletin d\'avalanche'
        f'</div><div class="m2 key">{icon("key", 14)}Clé Météo-France nécessaire ›</div></div></div>'
        '</div>')
    body = zoom_row(12) + altitude_rows(None, 2350) + add_button() + menu
    out.append(("02-A-ajout", card(
        "02-A", "« Ajouter une condition »", [("new", "Proposé"), ("reco", "Recommandé")],
        phone(stack(nav(), panel("Conditions d'affichage", "IGN Pentes montagne", body, cls="menu-host")),
              "carte-actuel.jpg"),
        "La liste des conditions qu'on peut ajouter. Sans clé Météo-France réglée, « Suivre le bulletin "
        "d'avalanche » est grisée et mène à la page des réglages (aperçu 07).")))

    # 03 — variant B: every row, always
    body = (zoom_row(12) + altitude_rows(2200, 2350) + slope_rows(None, 38, active=True)
            + row("Orientation", pill("toutes", pencil=False),
                  f'<div class="asp">{rose(84, SECTORS, font=10)}<div class="aspc">'
                  f'{chips(["Nord", "Sud", "Toutes"], ["Toutes"], cls="chips col")}</div></div>', end=None, tall=True)
            + row("Zone", pill("partout", pencil=False), "", end="chevron")
            + row("Saison", pill("toute l'année", pencil=False), "", end="chevron")
            + row("Bulletin", pill("non", pencil=False), '<span class="keyhint">Clé Météo-France nécessaire</span>',
                  end="chevron"))
    out.append(("03-B-panneau", card(
        "03-B", "Conditions : toutes les lignes, toujours", [("alt", "Variante B")],
        phone(stack(nav(), panel("Conditions d'affichage", "IGN Pentes montagne", body, cls="tallp")),
              "carte-conditions.jpg", "0 -24px"),
        "Les sept conditions toujours affichées, réglées ou non (« toutes », « partout »…). Rien à chercher, mais "
        "le panneau couvre presque toute la carte et défile : on ne voit plus l'effet de ce qu'on règle.")))

    # 04 — variant C: chips and one editor
    editor = (f'<div class="cedit"><div class="ced-h">Orientation<span class="ced-v">NO à E</span>'
              f'{end_icon("remove")}</div><div class="ced-b">{rose(148, ["NO", "N", "NE", "E"], font=14)}'
              f'<div class="ced-r">{chips(["Nord", "Sud", "Toutes"], cls="chips col")}'
              '<div class="ced-t">Toucher un secteur pour l\'allumer ou l\'éteindre.</div></div></div></div>')
    top = ('<div class="cchips">'
           '<span class="cc">Zoom · dès 12</span><span class="cc">Altitude · dès 2200 m</span>'
           '<span class="cc">Pente · 35° et +</span><span class="cc on">Orientation · NO à E</span>'
           f'<span class="cc add">{icon("add", 18)}Ajouter</span></div>')
    body = top + editor + explain(f"Dès le zoom 12 : au-dessus de 2200{NB}m, pentes de 35° et plus, versants NO à "
                                  "E, seulement.")
    out.append(("04-C-panneau", card(
        "04-C", "Conditions : une puce par condition", [("alt", "Variante C")],
        phone(stack(nav(), panel("Conditions d'affichage", "IGN Pentes montagne", body)), "carte-conditions.jpg",
              "0 -24px"),
        "Une puce par condition, résumée ; on en règle une à la fois, en dessous. Panneau court et de hauteur fixe, "
        "mais deux gestes pour changer une valeur, et les barres de Zoom et d'Altitude d'aujourd'hui changent de "
        "place.")))

    # 05 — colour sets of the « Risque d'avalanche » layer
    sets = [
        ("A", "Échelle européenne (EAWS)", [("alt", "Variante A")],
         level_legend("A") + strength_line("#FF9900", "rgba(255,153,0,.32)") + WARNING_30,
         "Les couleurs du bulletin et des pictogrammes de Météo-France. Le 1 est vert : il se lit « sans danger » ; "
         "le jaune pur se voit mal sur la neige. Le 5 est un damier rouge et noir."),
        ("B", "Échelle chaude, sans vert", [("new", "Proposé"), ("reco", "Recommandé")],
         level_legend("B") + strength_line() + WARNING_30,
         "Crème, jaune, orange, rouge, violet sombre : aucun vert, la couleur fonce du 1 au 5 (lisible par les "
         "daltoniens et en gris). Les 2, 3 et 4 restent proches de l'échelle européenne."),
        ("C", "Une seule couleur", [("alt", "Variante C")],
         level_legend("C") + strength_line("rgba(214,36,24,.50)", "rgba(214,36,24,.19)") + WARNING_30,
         "Rouge de plus en plus opaque du 1 au 5. Rien à apprendre, jamais de vert, mais deux niveaux voisins se "
         "distinguent mal, surtout au soleil."),
        ("D", "IGN Pentes selon le bulletin", [("alt", "Variante D")],
         '<div class="levels ign">' + "".join(
             f'<div class="lv"><span class="sw" style="background:{c}"></span><span class="ln">{n}</span></div>'
             for n, c in IGN_CLASSES) + '</div>'
         + f'<div class="str">Opacité : forte sur NO à E au-dessus de 2200{NB}m (risque 3) · moyenne sur NO à E '
           'en dessous (2) · pâle ailleurs</div>' + WARNING_30,
         "Pas de nouvelle couche : IGN Pentes garde ses couleurs de pente, le bulletin règle son opacité (aperçu 08). "
         "Le niveau n'est pas sur la carte, seulement dans la légende."),
        ("E", "Méthode de réduction", [("alt", "Variante E"), ("warn", "Déconseillé")],
         '<div class="levels red1"><div class="lv"><span class="sw" style="background:#D62418"></span>'
         f'<span class="ln">pente au-delà de la limite du niveau : 35° sur NO à E au-dessus de 2200{NB}m, 40° '
         'ailleurs ; 40° et 45° en dessous</span></div></div>' + WARNING_30,
         "Rouge seulement là où la pente dépasse la limite du niveau (méthode de réduction : 2 → 40°, 3 → 35°, "
         "4 → 30°, 5° de plus hors des versants signalés). <b>Déconseillé</b> : tout ce qui n'est pas rouge paraît "
         "permis, et ToolMap ferait la méthode à la place de l'utilisateur."),
    ]
    for letter, title, tags, legend_body, caption in sets:
        inner = (f'<div class="top">{bulletin_banner()}</div>'
                 + legend_card("Risque d'avalanche" if letter != "D" else "IGN Pentes · selon le bulletin",
                               legend_body)
                 + stack(nav()))
        out.append((f"05-{letter}-couleurs", card(
            f"05-{letter}", f"Couleurs : {title.lower() if letter not in 'AD' else title}", tags,
            phone(inner, f"carte-risque-{letter}.jpg"),
            caption + " Bulletin <b>d'exemple</b> : 3 au-dessus de 2200 m, 2 en dessous, versants NO à E.")))

    # 06 — the bulletin sheet, then an expired bulletin
    sheet = (
        f'<div class="bl-when">{icon("schedule", 18, "#506169")}<span>Émis le 7 déc. à 16{NB}h · valable le 8 déc.'
        '</span></div>'
        '<div class="bl-main"><div class="bl-levels">'
        f'<div class="bl-lv"><span class="lvbig" style="background:#FF8800">3</span><div><div class="l1">Marqué</div>'
        f'<div class="l2">au-dessus de 2200{NB}m</div></div></div>'
        f'<div class="bl-lv"><span class="lvbig" style="background:#FFCE40">2</span><div><div class="l1">Limité</div>'
        f'<div class="l2">en dessous de 2200{NB}m</div></div></div>'
        '<div class="bl-day">Dans la journée : sans changement<br>Demain : 3, stable</div></div>'
        f'<div class="bl-rose">{rose(104, ["NO", "N", "NE", "E"], on="#601050", font=12)}'
        '<div class="l2">Versants les plus exposés</div></div></div>'
        f'<div class="bl-line">{icon("snow", 18, "#506169")}<span>Neige continue dès 1400{NB}m au nord, '
        f'1800{NB}m au sud</span></div>'
        f'<div class="bl-line">{icon("warning", 18, "#506169")}<span>Situations typiques : neige soufflée, '
        'neige mouillée</span></div>'
        '<div class="bl-txt">Texte d\'exemple : plaques à vent récentes sur les versants nord au-dessus de '
        f'2200{NB}m ; coulées de neige humide l\'après-midi sur les versants sud.</div>'
        f'<div class="bl-btns"><span class="obtn">{icon("open", 18)}Bulletin complet</span>'
        f'<span class="tbtn">{icon("history", 18)}Hier</span></div>'
        '<div class="bl-src">Bulletin : Météo-France. ToolMap le place seulement sur les pentes.</div>')
    out.append(("06-bulletin", card(
        "06", "La fiche du bulletin", [("new", "Proposé")],
        phone(stack(nav(), f'<div class="panel">{band("Mont-Blanc", "Bulletin Météo-France · exemple")}'
                           f'<div class="pb blt">{sheet}</div></div>'), "carte-risque-B.jpg", "0 -40px"),
        "Toucher un massif, couche affichée : niveaux par altitude, versants les plus exposés, évolution, neige, "
        "situations typiques, résumé, lien vers le bulletin complet. Gardé 7 jours (« Hier »). Textes et chiffres "
        "<b>d'exemple</b>.")))

    expired = (f'<div class="top">' + banner("Bulletin du 8 déc. expiré",
                                              "Connectez-vous pour le mettre à jour.", cls="warn", lead="warning")
               + '</div>'
               + legend_card("Risque d'avalanche",
                             '<div class="levels red1"><div class="lv"><span class="sw hatch"></span><span class="ln">'
                             'Hachures : pas de bulletin valable ici (expiré, absent, hors saison)</span></div></div>'
                             '<div class="w30">Jamais de pente sans couleur faute de bulletin : les hachures le '
                             'disent.</div>')
               + stack(nav()))
    out.append(("06-expire", card(
        "06", "Bulletin expiré", [("new", "Proposé")],
        phone(expired, "carte-expire.jpg"),
        "Passée la fin de validité, la couche ne colore plus rien : hachures grises et bandeau. Même chose sans "
        "bulletin (« Pas de bulletin »), hors saison (« Pas de bulletin (hors saison) ») ou pour un massif sans "
        "bulletin.")))

    # 07 — settings: the user's own Météo-France key
    page = (
        f'<div class="appbar">{icon("back")}<span>Bulletins d\'avalanche</span></div><div class="page">'
        '<div class="sec">France · Météo-France</div>'
        f'<div class="field"><span class="fl">Clé de l\'API Météo-France</span><span class="fv">'
        f'•••••••••••••••••••••••</span>{icon("eye", 22, "#506169")}</div>'
        '<div class="help">Gardée sur ce téléphone et dans vos sauvegardes. Jamais dans un favori partagé, un '
        'journal ou un rapport d\'erreur.</div>'
        f'<div class="krow"><span class="fbtn">Vérifier</span><span class="ok">{icon("check", 18)}Clé valide'
        '</span></div>'
        '<div class="steps"><div class="st-h">Obtenir une clé (gratuite)</div>'
        '<div class="st"><span class="sn">1</span>Créer un compte sur le portail des API de Météo-France.</div>'
        '<div class="st"><span class="sn">2</span>S\'abonner à l\'API « Données Publiques BRA ».</div>'
        '<div class="st"><span class="sn">3</span>Copier la clé d\'API et la coller ici.</div>'
        f'<div class="st-l">{icon("open", 18)}Ouvrir le portail de Météo-France</div></div>'
        '<div class="sec">Mise à jour</div>'
        '<div class="help">Les bulletins des massifs affichés se mettent à jour à l\'ouverture de la carte et au '
        'retour dans l\'application (vers 16 h, nouveau bulletin pour le lendemain).</div>'
        '<div class="sw-row"><div><div class="s1">Avec les zones hors ligne</div><div class="s2">bulletins des '
        'massifs de chaque zone enregistrée</div></div><span class="switch on"><span></span></span></div>'
        '<div class="sec">Autres pays</div>'
        '<div class="sw-row off"><div><div class="s1">Suisse, Italie, Autriche…</div><div class="s2">bulletins '
        'européens, sans clé : plus tard</div></div></div>'
        '</div>')
    out.append(("07-cle", card(
        "07", "Réglages : la clé Météo-France", [("new", "Proposé")],
        phone(page),
        "Chacun saisit <b>sa</b> clé : aucune clé dans ToolMap, aucun serveur entre le téléphone et Météo-France. "
        "« Vérifier » répond « Clé valide », « Clé refusée » ou « Abonnement manquant ».")))

    # 08 — IGN Pentes « selon le bulletin »
    follow = (
        '<div class="frow"><div class="fr-h"><span class="n">Bulletin d\'avalanche</span>'
        f'{end_icon("remove")}</div>{segmented(["Non", "Danger", "Neige"], "Danger")}'
        '<div class="fr-t">L\'opacité suit le bulletin : forte sur les versants signalés (NO à E) dans la bande du '
        f'risque le plus fort (3, au-dessus de 2200{NB}m), moyenne sur ces versants plus bas, pâle ailleurs. '
        'Les couleurs de l\'IGN ne changent pas.</div></div>')
    body = zoom_row(12) + follow + add_button()
    out.append(("08-ign-bulletin", card(
        "08", "IGN Pentes selon le bulletin", [("new", "Proposé"), ("reco", "Recommandé")],
        phone(stack(nav(), panel("Conditions d'affichage", "IGN Pentes montagne", body)), "carte-risque-D.jpg",
              "0 -20px"),
        "« Adapter IGN pente » au bulletin : la couche garde ses jaunes, oranges et rouges (la pente), le bulletin "
        "dit où les montrer fort. À comparer à l'actuel (01) : mêmes couleurs partout. Recolorer IGN Pentes aux "
        "couleurs du niveau donnerait deux sens aux mêmes couleurs.")))

    # 09 — SnowBase Map above the snow line
    body = zoom_row(None) + altitude_rows(1550, 1610)
    out.append(("09-neige-actuel", card(
        "09", "SnowBase Map dans « Rando Hiver », aujourd'hui", [("cur", "Actuel"), ("src", "Reconstitution")],
        phone(stack(nav(), panel("Conditions d'affichage", "SnowBase Map", body)), "carte-neige-actuel.jpg"),
        "Carte d'hiver au-dessus de 1550 m, la même sur tous les versants, quelle que soit la neige. Reconstitution "
        "(fond d'été et fond d'hiver simplifiés).")))
    follow = (
        '<div class="frow"><div class="fr-h"><span class="n">Bulletin d\'avalanche</span>'
        f'{end_icon("remove")}</div>{segmented(["Non", "Danger", "Neige"], "Neige")}'
        f'<div class="fr-t">Au-dessus de la limite de la neige du bulletin : 1400{NB}m au nord, 1800{NB}m au sud, '
        f'1600{NB}m à l\'est et à l\'ouest. Sans bulletin valable : l\'altitude ci-dessus.</div></div>')
    body = zoom_row(None) + altitude_rows(1550, 1610, note="sans bulletin") + follow
    out.append(("09-neige-propose", card(
        "09", "SnowBase Map au-dessus de la neige", [("new", "Proposé"), ("reco", "Recommandé")],
        phone(stack(nav(), panel("Conditions d'affichage", "SnowBase Map", body)), "carte-neige.jpg"),
        "Le « 1550 m » fixe devient la limite d'enneigement du jour, plus basse au nord qu'au sud. « Adapter "
        "OpenSnowMap » au bulletin, sans recolorer les pistes (sécurisées : les colorer ferait croire le "
        "contraire).")))

    # 10 — neighbouring massifs, the border, a massif without bulletin
    labels = [("Chablais", "2", 49, 315), ("Mont-Blanc", "3 / 2", 128, 462), ("Emosson", "3 / 2", 236, 262),
              ("Génépi", "3 / 2", 300, 410), ("Monthey", "pas de bulletin", 165, 92)]
    tags_html = "".join(f'<div class="mlab" style="left:{x}px;top:{y}px"><b>{n}</b><span>{lv}</span></div>'
                        for n, lv, x, y in labels)
    legend = (level_legend("B")
              + '<div class="str"><span class="sq hatch"></span>pas de bulletin<span class="ln-m"></span>massif'
                '<span class="ln-b"></span>frontière</div>')
    inner = (tags_html + '<div class="top">'
             + banner(f"Météo-France 7 déc. 16{NB}h · SLF 7 déc. 17{NB}h", "3 massifs, 2 pays : un bulletin chacun")
             + '</div>' + scale("2 km", S2_2KM, 250) + legend_card("Risque d'avalanche", legend) + stack(nav()))
    out.append(("10-massifs", card(
        "10", "Massifs voisins, frontière", [("new", "Proposé")],
        phone(inner, "carte-massifs.jpg"),
        "Chaque massif prend son bulletin (contours EAWS) ; la Suisse après la France (P41.1.9, bulletins du SLF). "
        "Un massif sans bulletin est haché, jamais laissé sans couleur. Zoom 12 ; plus loin, chaque massif est "
        "teinté de son niveau maximal avec son chiffre. Bulletins <b>d'exemple</b>.")))

    # 11 — Chamonix to Zermatt: one national map per country
    towns = ('<div class="town" style="left:95px;top:407px"><i></i>Chamonix</div>'
             '<div class="town r" style="left:308px;top:373px"><i></i>Zermatt</div>')
    stack_card = (f'<div class="top"><div class="note-card">{icon("map", 20, "#163A4A")}<div><b>3 calques</b> : '
                  'Carte suisse, IGN, Carte italienne<br>La carte du dessus couvre les autres partout où elle a des '
                  'tuiles.</div></div></div>')
    out.append(("11-pays-actuel", card(
        "11", "Chamonix – Zermatt, aujourd'hui", [("cur", "Actuel"), ("src", "Reconstitution")],
        phone(towns + stack_card + scale("20 km", S3_20KM, 92) + stack(nav()), "carte-pays-actuel.jpg"),
        "La carte suisse, au-dessus, recouvre la France et l'Italie : l'IGN dessous ne se voit plus. Cartes "
        "nationales <b>figurées</b> par trois styles (pas les vraies cartes) ; frontières d'OpenStreetMap à 100 m.")))
    legend = ('<div class="zl"><span class="zsw" style="background:#FAFAF7;border-color:#6B7380"></span>'
              '<b>Carte suisse</b> · seulement en Suisse</div>'
              '<div class="zl"><span class="zsw" style="background:#E0EBA8;border-color:#9E6638"></span>'
              '<b>IGN</b> · seulement en France</div>'
              '<div class="zl"><span class="zsw" style="background:#F7E0CC;border-color:#E66B33"></span>'
              '<b>Carte italienne</b> · seulement en Italie</div>'
              '<div class="str"><span class="ln-b"></span>frontière (OpenStreetMap, ≈ 100 m)</div>')
    out.append(("11-pays-propose", card(
        "11", "Chamonix – Zermatt, chaque carte dans son pays", [("new", "Proposé")],
        phone(towns + scale("20 km", S3_20KM, 262) + legend_card("Zones des calques", legend, info=False)
              + stack(nav()), "carte-pays-propose.jpg"),
        "Chaque calque a sa zone (« Seulement en Suisse »…) : chaque carte s'arrête à sa frontière, et rien n'est "
        "téléchargé hors de son pays.")))

    # 12, 13 — the Zone sheet
    def zone_sheet(subtitle, tab, content):
        body = (f'<div class="zs">{segmented(["Pays", "Massif", "Forme"], tab)}'
                '<div class="radio on"><i></i>Seulement dans la zone</div>'
                '<div class="radio"><i></i>Partout sauf dans la zone</div>'
                f'{content}<div class="dlg-btns"><span>Annuler</span><span>OK</span></div></div>')
        return f'<div class="panel">{band("Zone du calque", subtitle)}<div class="pb">{body}</div></div>'

    countries = (f'<div class="search">{icon("search", 20, "#506169")}<span>Rechercher un pays</span></div>'
                 + "".join(f'<div class="check{" on" if on else ""}"><i>{icon("check", 16, "#fff") if on else ""}'
                           f'</i>{n}</div>' for n, on in (("Suisse", True), ("France", False), ("Italie", False),
                                                          ("Autriche", False)))
                 + '<div class="src">Contours : © les contributeurs d\'OpenStreetMap</div>')
    out.append(("12-zone-pays", card(
        "12", "Zone : un pays", [("new", "Proposé")],
        phone(stack(nav(), zone_sheet("Carte suisse", "Pays", countries)), "carte-pays-propose.jpg", "0 -150px"),
        "Pays (plusieurs possibles), massif (ceux des bulletins) ou forme dessinée ; dedans ou dehors (« Partout "
        "sauf en Suisse »). Les contours des pays sont dans l'application : rien à télécharger.")))

    shapes = (f'<div class="radio2 on"><i></i><div><div class="s1">Secteur Argentière</div>'
              f'<div class="s2">forme « Zone » du dessin · 19 km²</div></div></div>'
              f'<div class="radio2"><i></i><div><div class="s1">Combe nord</div>'
              f'<div class="s2">forme « Zone » du dessin · 2 km²</div></div></div>'
              f'<div class="addb small">{icon("draw", 20)}<span>Dessiner une zone</span></div>')
    out.append(("13-zone-forme", card(
        "13", "Zone : une forme dessinée", [("new", "Proposé"), ("reco", "Recommandé")],
        phone(stack(nav(), zone_sheet("IGN Pentes montagne", "Forme", shapes)), "carte-zone-forme.jpg", "0 -60px"),
        "Une forme « Zone » du mode Dessin (P28) limite le calque ; « Dessiner une zone » ouvre le mode Dessin et "
        "revient. La condition garde une copie du contour : la forme supprimée ou le favori partagé gardent leur "
        "effet. Formes <b>d'exemple</b>.")))

    # 14 — Season dialog
    dlg = (
        '<div class="dialog"><div class="d-t">Saison du calque</div><div class="d-s">SnowBase Map</div>'
        + chips(["Hiver", "Été", "Saison des bulletins", "Toute l'année"], ["Hiver"], cls="chips wrap")
        + '<div class="dates"><div class="dl">Du</div><span class="dd">1</span>'
          f'<span class="dm">décembre{icon("expand", 20, "#506169")}</span></div>'
          '<div class="dates"><div class="dl">Au</div><span class="dd">30</span>'
          f'<span class="dm">avril{icon("expand", 20, "#506169")}</span></div>'
          '<div class="d-x">Chaque année. Hors de ces dates, le calque est éteint, comme hors de sa plage de zoom '
          '(« inactif en cette saison »).</div>'
          '<div class="dlg-btns"><span>Annuler</span><span>OK</span></div></div>')
    out.append(("14-saison", card(
        "14", "Saison du calque", [("new", "Proposé")],
        phone(dlg + stack(nav()), "fond-hiver.jpg", dim=True),
        "Du jour au jour, chaque année, même à cheval sur le 1er janvier ; préréglages Hiver (1er déc. – 30 avr.), "
        "Été (1er juin – 30 sept.), Saison des bulletins (1er nov. – 31 mai). Aucun calcul par pixel.")))

    # 15 — layer list and layer sheet
    def layer(name, sub=None, thumb="map", on=True, grey=False, sel=False):
        s = f'<div class="ly-s">{sub}</div>' if sub else ""
        g = " grey" if grey else ""
        th = " sel" if sel else ""
        return (f'<div class="ly{g}">{icon("drag", 22, "#506169")}<span class="ly-th{th}">{icon(thumb, 20)}</span>'
                f'<div class="ly-n"><div class="ly-t">{name}</div>{s}</div>'
                f'{icon("eye", 24, "#14918C")}{icon("chevron", 24, "#506169")}</div>')

    sheet = (
        f'<div class="mp">{band("Cartes et calques", "5 cartes<br>4 dessinées au zoom 14", end=None)}'
        f'<div class="mp-icons">{icon("share")}{icon("bookmark")}{icon("help")}</div>'
        '<div class="mp-b"><div class="favs"><span class="fav">' + icon("map", 16) + 'Rando été</span>'
        '<span class="fav on">' + icon("map", 16) + 'Rando Hiver</span></div>'
        '<div class="mp-h">Du dessus vers le dessous</div>'
        + layer("Risque d'avalanche", f"Météo-France · 7 déc. 16{NB}h", "warning", sel=True)
        + layer("IGN Pentes montagne", "selon le bulletin", sel=True)
        + layer("SnowBase Map", "au-dessus de la neige", sel=True)
        + layer("Carte été", "inactif en cette saison", grey=True)
        + layer("IGN Cartes", None, sel=True)
        + f'<div class="mp-a">{icon("bookmark", 22, "#163A4A")}Enregistrer comme favori…</div>'
        + '</div></div>')
    out.append(("15-calques", card(
        "15", "Cartes et calques", [("new", "Proposé")],
        phone(sheet + stack(nav()), "carte-risque-B.jpg"),
        "Reconstitution de la liste d'aujourd'hui (<code>MapsPanelRenderTest</code>, « panel ») avec les nouveaux "
        "sous-titres : la couche « Risque d'avalanche » et son bulletin, « selon le bulletin », « au-dessus de la "
        "neige », « inactif en cette saison ».")))

    sheet = (
        f'<div class="mp ls">{band("IGN Pentes montagne", "2e carte sur 5", start="back")}<div class="mp-b">'
        f'<div class="ls-top"><span class="ls-th">{icon("map", 26, "#163A4A")}</span><div class="ls-n">'
        '<div class="ly-t">Actif au zoom 14</div><div class="ly-s">Dès le zoom 12</div></div>'
        '<span class="switch on big"><span></span></span></div>'
        '<div class="ls-op"><span>Opacité</span>' + pill("100 %") + '</div>'
        '<div class="ls-bar"><div></div></div>'
        f'<div class="mr">{icon("tune", 24, "#163A4A")}<div class="mr-n"><div class="ly-t">Conditions d\'affichage'
        '</div><div class="ly-s one">Dès le zoom 12 · dès 2200 m · pente ≥ 35° · NO à E · selon le bulletin…</div>'
        f'</div>{icon("chevron", 24, "#506169")}</div>'
        f'<div class="mr">{icon("palette", 24, "#163A4A")}<div class="mr-n"><div class="ly-t">Couleurs</div>'
        f'<div class="ly-s">Normal · couleurs d\'origine</div></div>{icon("chevron", 24, "#506169")}</div>'
        f'<div class="mr">{icon("up", 24, "#163A4A")}<div class="mr-n"><div class="ly-t">Ordre</div>'
        f'<div class="ly-s">2e sur 5</div></div>{icon("up", 24, "#506169")}{icon("down", 24, "#506169")}</div>'
        '</div></div>')
    out.append(("15-fiche", card(
        "15", "Fiche du calque", [("new", "Proposé")],
        phone(sheet + stack(nav()), "carte-conditions.jpg"),
        "Reconstitution de la fiche d'aujourd'hui (<code>MapsPanelRenderTest</code>, « unfolded ») : la ligne "
        "« Conditions d'affichage » résume toutes les conditions, dans l'ordre du panneau, coupée par « … ».")))

    # 16 — first use of the layer
    dlg = (
        f'<div class="dialog"><div class="d-i">{icon("warning", 28, "#9A5B1E")}</div>'
        '<div class="d-t c">Ce que montre cette couche</div>'
        '<div class="d-x lg">Le niveau du bulletin, posé sur les pentes de 30° et plus de chaque massif.</div>'
        '<div class="d-x lg">Elle ne voit pas les avalanches qui partent plus haut, ni les pentes courtes '
        '(altitudes à 30 m près).</div>'
        '<div class="d-x lg">Elle ne remplace ni le bulletin complet, ni l\'observation du terrain.</div>'
        '<div class="dlg-btns"><span>Bulletin complet</span><span>Compris</span></div></div>')
    out.append(("16-premiere-fois", card(
        "16", "Première activation", [("new", "Proposé")],
        phone(dlg + stack(nav()), "carte-risque-B.jpg", dim=True),
        "Une fois, en ajoutant la couche. Jamais de vert, jamais les mots « sûr », « autorisé » ou « OK ».")))
    return out


CSS = """@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');
:root{--petrol:#163A4A;--teal:#14918C;--tile:#E2ECEF;--outline:#B7C6CC;--muted:#506169;--on:#122027;
--tert:#9A5B1E;--pill:#7FD6D1}
*{box-sizing:border-box}
body{margin:0;background:#DDE5E8;font-family:Roboto,system-ui,sans-serif;color:var(--on);
-webkit-font-smoothing:antialiased}
code{font-size:12.5px}
.card{width:400px;background:#fff;padding:14px 20px 16px}
.tags{display:flex;gap:6px;margin-bottom:6px}
.tag{display:inline-flex;align-items:center;height:24px;padding:0 11px;border-radius:12px;font-size:13px;
font-weight:500;white-space:nowrap}
.tag.cur{background:#E2ECEF;color:#163A4A}.tag.new{background:#14918C;color:#fff}
.tag.reco{background:#163A4A;color:#fff}.tag.alt{background:#D3EEEC;color:#0B5B57}
.tag.warn{background:#FBDCC2;color:#3A1E05}.tag.src{background:#F2F5F6;color:#506169;font-weight:400}
h1{font-size:18px;line-height:24px;font-weight:500;color:var(--petrol);margin:0 0 10px;display:flex;gap:8px;
align-items:baseline}
h1 .no{flex:none;font-size:13px;font-weight:700;color:#fff;background:var(--petrol);border-radius:10px;
padding:1px 8px;line-height:20px}
.cap{font-size:13.5px;line-height:19px;color:var(--muted);margin:10px 0 0}
.cap b{color:var(--on);font-weight:500}
.phone{width:360px;height:760px;position:relative;overflow:hidden;border-radius:18px;
box-shadow:0 0 0 1px #9FB1B8;background:#E4EBCF}
.phone img.full{width:360px;height:760px;display:block}
.map{position:absolute;inset:0;background-size:360px 760px;background-repeat:no-repeat}
.scrim{position:absolute;inset:0;background:rgba(0,0,0,.36)}
.stack{position:absolute;left:0;right:0;bottom:0;display:flex;flex-direction:column}
/* bottom bar */
.nav{height:76px;background:var(--petrol);display:flex;flex:none}
.nv{flex:1;display:flex;flex-direction:column;align-items:center;padding-top:12px;color:#fff}
.nv .pl{width:56px;height:32px;border-radius:16px;display:flex;align-items:center;justify-content:center}
.nv.on .pl{background:var(--pill);color:var(--petrol)}
.nv .lb{font-size:13.5px;line-height:18px;margin-top:4px;letter-spacing:.1px}
.nv.on .lb{font-weight:700}
/* panel */
.panel{background:#fff;border-radius:18px 18px 0 0;box-shadow:0 -2px 10px rgba(0,0,0,.18);overflow:hidden;
display:flex;flex-direction:column}
.band{background:var(--petrol);color:#fff;min-height:56px;display:flex;align-items:center;padding:4px 4px 4px 16px}
.band.lead{padding-left:4px}
.band .bt{flex:1;min-width:0;padding-right:8px}
.band.lead .bt{padding-left:8px}
.band .t{font-size:18px;line-height:24px;font-weight:500}
.band .s{font-size:12px;line-height:16px;color:#C9D6DC}
.ib{width:48px;height:48px;flex:none;display:flex;align-items:center;justify-content:center}
.pb{padding:4px 0 8px}
.row{display:flex;align-items:center;min-height:56px;padding:0 4px 0 16px}
.row.tall{min-height:92px}
.lab{width:116px;flex:none}
.lab .n{font-size:12px;line-height:16px;font-weight:500;color:var(--muted);letter-spacing:.3px}
.lab .nt{font-size:11px;line-height:14px;color:var(--tert);margin-top:2px}
.rt{flex:1;min-width:0;padding-left:4px}
.pill{display:inline-flex;align-items:center;gap:5px;border:1px solid var(--teal);border-radius:999px;
padding:2px 10px;color:var(--teal);font-size:14px;line-height:20px;margin-top:3px;white-space:nowrap}
.pill.grey{border-color:var(--outline);color:var(--muted)}
.rb{position:relative;height:48px;margin:0 11px}
.rb .tr{position:absolute;left:-11px;right:-11px;top:21px;height:6px;border-radius:3px;background:var(--tile)}
.rb .seg{position:absolute;top:20px;height:8px;border-radius:4px}
.rb .th{position:absolute;top:13px;width:22px;height:22px;margin-left:-11px;border-radius:50%}
.rb.act .seg,.rb.act .th{background:var(--petrol)}
.rb.ina .seg,.rb.ina .th{background:var(--outline)}
.rb .mk{position:absolute;top:0;width:2px;height:48px;margin-left:-1px;background:var(--tert)}
.bl{display:flex;justify-content:space-between;padding:0 59px 2px 143px;font-size:11px;line-height:16px;
font-weight:500;color:var(--muted);white-space:nowrap}
.bl .cur{color:var(--tert)}
.asp{display:flex;align-items:center;gap:10px;padding:4px 0}
.rose text{font-family:Roboto,system-ui,sans-serif}
.chips{display:flex;gap:6px}
.chips.col{flex-direction:column;gap:4px}
.chips.wrap{flex-wrap:wrap;margin:12px 0 4px}
.chip{display:inline-flex;align-items:center;gap:4px;height:28px;padding:0 10px;border-radius:8px;
border:1px solid var(--outline);font-size:13px;color:var(--on);white-space:nowrap}
.chip.on{background:#D3EEEC;border-color:#D3EEEC;color:#0B5B57;font-weight:500}
.addb{display:flex;align-items:center;gap:8px;color:var(--teal);font-size:14px;font-weight:500;
padding:10px 16px 6px}
.addb.small{padding:8px 0 2px}
.logic{display:flex;justify-content:center;padding:8px 0 4px}
.seg3{display:flex;border:1px solid #6F8088;border-radius:20px;overflow:hidden;height:36px;margin:0 auto}
.seg3 .sg{flex:1;display:flex;align-items:center;justify-content:center;gap:4px;font-size:14px;
font-weight:500;color:var(--on);border-left:1px solid #6F8088}
.seg3 .sg:first-child{border-left:none}
.seg3 .sg.on{background:#D3EEEC;color:#0B5B57}
.expl{font-size:12px;line-height:16px;color:var(--muted);text-align:center;padding:4px 16px 2px}
.keyhint{font-size:12px;color:var(--tert)}
.tallp .pb{max-height:574px;overflow:hidden;position:relative}
.tallp .pb:after{content:"";position:absolute;right:3px;top:8px;width:4px;height:120px;border-radius:2px;
background:#9FB1B8}
/* add menu */
.menu-host{overflow:visible}
.menu{position:absolute;left:16px;bottom:44px;width:290px;background:#fff;border-radius:12px;
box-shadow:0 6px 24px rgba(0,0,0,.28);padding:6px 0}
.mi{display:flex;gap:14px;align-items:center;padding:9px 16px}
.mi .m1{font-size:15px;line-height:20px;color:var(--on)}
.mi .m2{font-size:12.5px;line-height:17px;color:var(--muted)}
.mi.off .m1{color:#9AA8AE}
.mi .key{display:flex;align-items:center;gap:4px;color:var(--tert)}
.panel.menu-host{position:relative}
/* chips variant */
.cchips{display:flex;flex-wrap:wrap;gap:6px;padding:10px 14px 4px}
.cc{display:inline-flex;align-items:center;gap:4px;height:30px;padding:0 11px;border-radius:15px;
border:1px solid var(--outline);font-size:13px;color:var(--on)}
.cc.on{background:var(--petrol);border-color:var(--petrol);color:#fff;font-weight:500}
.cc.add{color:var(--teal);border-color:var(--teal);font-weight:500}
.cedit{margin:8px 14px 4px;border-radius:14px;background:#F2F5F6;padding:4px 0 10px}
.ced-h{display:flex;align-items:center;padding-left:14px;font-size:14px;font-weight:500;color:var(--petrol)}
.ced-h .ced-v{flex:1;margin-left:8px;color:var(--teal)}
.ced-b{display:flex;align-items:center;gap:16px;padding:0 14px}
.ced-r{display:flex;flex-direction:column;gap:10px}
.ced-t{font-size:12px;line-height:16px;color:var(--muted)}
/* map overlays */
.top{position:absolute;left:10px;right:10px;top:10px}
.banner{display:flex;align-items:center;gap:10px;background:#fff;border-radius:14px;padding:8px 10px;
box-shadow:0 2px 8px rgba(0,0,0,.22);position:relative}
.banner .bi{color:var(--petrol);display:flex}
.banner .b1{font-size:13.5px;line-height:18px;font-weight:500;color:var(--on)}
.banner .b2{font-size:12px;line-height:16px;color:var(--muted)}
.banner .ex{position:absolute;right:8px;top:-8px;font-size:10.5px;line-height:15px;padding:0 6px;
border-radius:8px;background:#FBDCC2;color:#3A1E05;font-weight:500}
.banner.warn{background:#FFF4E5}
.banner.warn .bi{color:var(--tert)}
.banner.warn .ex{display:none}
.legend{position:absolute;left:10px;right:10px;background:#fff;border-radius:14px;padding:8px 12px 10px;
box-shadow:0 2px 10px rgba(0,0,0,.25)}
.legend .lt{display:flex;justify-content:space-between;align-items:center;font-size:13.5px;font-weight:500;
color:var(--petrol);margin-bottom:6px}
.levels{display:flex;gap:4px}
.lv{flex:1;display:flex;flex-direction:column;align-items:center;gap:2px}
.sw{width:100%;height:24px;border-radius:6px;display:flex;align-items:center;justify-content:center;
font-size:13px;font-weight:700;color:#2A1A00;box-shadow:inset 0 0 0 1px rgba(0,0,0,.12)}
.sw.dk{color:#fff}
.ln{font-size:11px;line-height:14px;color:var(--muted);text-align:center}
.levels.red1 .lv{flex-direction:row;gap:8px}
.levels.red1 .sw{width:38px;flex:none}
.levels.red1 .ln{text-align:left;font-size:12px;line-height:16px}
.sw.hatch{background:repeating-linear-gradient(135deg,#8A8F94 0 3px,#E6E8EA 3px 8px)}
.str{display:flex;align-items:center;flex-wrap:wrap;gap:4px 6px;font-size:11.5px;line-height:15px;
color:var(--muted);margin-top:7px}
.sq{width:14px;height:10px;border-radius:2px;display:inline-block;margin-left:4px}
.sq:first-child{margin-left:0}
.sq.strong{background:#FF8800}.sq.pale{background:rgba(255,136,0,.32)}
.sq.hatch{background:repeating-linear-gradient(135deg,#8A8F94 0 2px,#E6E8EA 2px 5px)}
.ln-m{width:18px;height:0;border-top:2px solid #28282F;margin-left:8px}
.ln-b{width:18px;height:0;border-top:2px dashed #78288C;margin-left:8px}
.w30{font-size:12px;line-height:16px;color:var(--on);font-weight:500;margin-top:6px}
.scale{position:absolute;left:12px;display:flex;align-items:flex-end;gap:6px;font-size:11.5px;font-weight:500;
color:#122027;text-shadow:0 0 3px #fff,0 0 3px #fff}
.scale .sl{height:6px;border:2px solid #122027;border-top:none;background:rgba(255,255,255,.6)}
.mlab{position:absolute;transform:translate(-50%,-50%);background:rgba(255,255,255,.92);border-radius:10px;
padding:2px 8px;font-size:11.5px;line-height:15px;text-align:center;box-shadow:0 1px 4px rgba(0,0,0,.25);
white-space:nowrap}
.mlab b{display:block;font-weight:500;color:var(--on)}
.mlab span{color:var(--muted)}
.town{position:absolute;display:flex;align-items:center;gap:5px;font-size:13px;font-weight:700;color:#122027;
text-shadow:0 0 3px #fff,0 0 3px #fff,0 0 3px #fff;transform:translate(-5px,-50%)}
.town.r{flex-direction:row-reverse;transform:translate(calc(-100% + 5px),-50%)}
.town i{width:9px;height:9px;border-radius:50%;background:#122027;box-shadow:0 0 0 2px #fff}
.note-card{display:flex;gap:10px;background:#fff;border-radius:14px;padding:8px 12px;font-size:12.5px;
line-height:17px;color:var(--muted);box-shadow:0 2px 8px rgba(0,0,0,.22)}
.note-card b{color:var(--on);font-weight:500}
.zl{display:flex;align-items:center;gap:8px;font-size:12.5px;line-height:20px;color:var(--muted)}
.zl b{color:var(--on);font-weight:500}
.zsw{width:26px;height:14px;border-radius:3px;border:2px solid}
/* bulletin sheet */
.pb.blt{padding:8px 16px 10px}
.bl-when{display:flex;align-items:center;gap:6px;font-size:13px;color:var(--muted)}
.bl-main{display:flex;gap:10px;margin-top:8px}
.bl-levels{flex:1}
.bl-lv{display:flex;align-items:center;gap:10px;margin-bottom:8px}
.lvbig{width:44px;height:44px;border-radius:10px;display:flex;align-items:center;justify-content:center;
font-size:24px;font-weight:700;color:#2A1A00;flex:none}
.l1{font-size:16px;line-height:20px;font-weight:500;color:var(--on)}
.l2{font-size:12.5px;line-height:16px;color:var(--muted)}
.bl-day{font-size:12.5px;line-height:17px;color:var(--muted)}
.bl-rose{display:flex;flex-direction:column;align-items:center;gap:2px;width:118px}
.bl-rose .l2{text-align:center}
.bl-line{display:flex;align-items:center;gap:8px;font-size:13px;line-height:18px;color:var(--on);margin-top:7px}
.bl-txt{margin-top:9px;background:#F2F5F6;border-radius:12px;padding:8px 10px;font-size:12.5px;line-height:17px;
color:var(--muted);font-style:italic}
.bl-btns{display:flex;gap:10px;margin-top:10px;align-items:center}
.obtn{display:inline-flex;align-items:center;gap:6px;height:36px;padding:0 14px;border-radius:18px;
border:1px solid #6F8088;color:var(--petrol);font-size:14px;font-weight:500}
.tbtn{display:inline-flex;align-items:center;gap:6px;height:36px;padding:0 8px;color:var(--teal);font-size:14px;
font-weight:500}
.bl-src{font-size:11.5px;line-height:15px;color:var(--muted);margin-top:8px}
/* settings */
.appbar{height:64px;background:var(--petrol);color:#fff;display:flex;align-items:center;gap:20px;
padding:0 16px;font-size:20px;font-weight:500;position:relative;z-index:1}
.page{position:absolute;top:64px;left:0;right:0;bottom:0;background:#fff;padding:4px 16px}
.sec{font-size:14px;font-weight:500;color:var(--teal);margin:16px 0 8px}
.field{position:relative;border:1px solid #6F8088;border-radius:6px;height:56px;display:flex;align-items:center;
padding:0 12px 0 16px;justify-content:space-between}
.field .fl{position:absolute;top:-9px;left:12px;background:#fff;padding:0 4px;font-size:12px;color:var(--muted)}
.field .fv{font-size:16px;letter-spacing:1px;color:var(--on)}
.help{font-size:12.5px;line-height:17px;color:var(--muted);margin:6px 0 0}
.krow{display:flex;align-items:center;gap:12px;margin-top:12px}
.fbtn{height:40px;padding:0 20px;border-radius:20px;background:var(--teal);color:#fff;font-size:14px;
font-weight:500;display:flex;align-items:center}
.ok{display:inline-flex;align-items:center;gap:4px;height:32px;padding:0 12px;border-radius:8px;
background:#D3EEEC;color:#0B5B57;font-size:13.5px;font-weight:500}
.steps{margin-top:14px;background:#F2F5F6;border-radius:14px;padding:10px 12px}
.st-h{font-size:14px;font-weight:500;color:var(--petrol);margin-bottom:6px}
.st{display:flex;gap:10px;font-size:13px;line-height:18px;color:var(--on);margin:6px 0}
.sn{flex:none;width:20px;height:20px;border-radius:50%;background:var(--teal);color:#fff;font-size:12px;
font-weight:700;display:flex;align-items:center;justify-content:center}
.st-l{display:flex;align-items:center;gap:6px;color:var(--teal);font-size:14px;font-weight:500;margin-top:8px}
.sw-row{display:flex;align-items:center;justify-content:space-between;gap:12px;padding:8px 0}
.sw-row .s1{font-size:15px;line-height:20px;color:var(--on)}
.sw-row .s2{font-size:12.5px;line-height:17px;color:var(--muted)}
.sw-row.off .s1,.sw-row.off .s2{color:#9AA8AE}
.switch{flex:none;width:52px;height:32px;border-radius:16px;background:var(--teal);position:relative}
.switch span{position:absolute;right:4px;top:4px;width:24px;height:24px;border-radius:50%;background:#fff}
.switch.big{width:76px;height:46px;border-radius:23px}
.switch.big span{width:34px;height:34px;top:6px;right:6px}
/* bulletin row */
.frow{padding:6px 16px 4px}
.fr-h{display:flex;align-items:center;justify-content:space-between;margin-right:-12px}
.fr-h .n{font-size:12px;font-weight:500;color:var(--muted);letter-spacing:.3px}
.fr-t{font-size:12px;line-height:16px;color:var(--muted);margin-top:7px}
/* zone sheet */
.zs{padding:8px 16px 4px}
.radio,.radio2{display:flex;align-items:center;gap:12px;font-size:14.5px;line-height:20px;color:var(--on);
margin:10px 0 0}
.radio i,.radio2 i{flex:none;width:20px;height:20px;border-radius:50%;border:2px solid #6F8088;position:relative}
.radio.on i,.radio2.on i{border-color:var(--teal)}
.radio.on i:after,.radio2.on i:after{content:"";position:absolute;inset:3px;border-radius:50%;background:var(--teal)}
.radio2 .s1{font-size:15px;line-height:20px}.radio2 .s2{font-size:12.5px;line-height:16px;color:var(--muted)}
.search{display:flex;align-items:center;gap:8px;height:40px;border-radius:20px;background:#F2F5F6;padding:0 12px;
font-size:14px;color:var(--muted);margin:12px 0 4px}
.check{display:flex;align-items:center;gap:12px;font-size:14.5px;color:var(--on);padding:7px 0}
.check i{width:20px;height:20px;border-radius:3px;border:2px solid #6F8088;display:flex;align-items:center;
justify-content:center}
.check.on i{background:var(--teal);border-color:var(--teal)}
.src{font-size:11.5px;color:var(--muted);margin-top:4px}
.dlg-btns{display:flex;justify-content:flex-end;gap:24px;padding:12px 4px 4px;font-size:14px;font-weight:500;
color:var(--teal)}
/* dialog */
.dialog{position:absolute;left:24px;right:24px;top:150px;background:#fff;border-radius:24px;padding:22px 22px 14px;
box-shadow:0 8px 30px rgba(0,0,0,.35)}
.d-i{display:flex;justify-content:center;margin-bottom:8px}
.d-t{font-size:22px;line-height:28px;color:var(--on)}
.d-t.c{text-align:center;margin-bottom:6px}
.d-s{font-size:13px;color:var(--muted)}
.dates{display:flex;align-items:center;gap:10px;margin-top:10px}
.dl{width:28px;font-size:14px;color:var(--muted)}
.dd{width:56px;height:44px;border:1px solid #6F8088;border-radius:6px;display:flex;align-items:center;
justify-content:center;font-size:16px}
.dm{flex:1;height:44px;border:1px solid #6F8088;border-radius:6px;display:flex;align-items:center;
justify-content:space-between;padding:0 8px 0 12px;font-size:16px}
.d-x{font-size:13px;line-height:18px;color:var(--muted);margin-top:12px}
.d-x.lg{font-size:14.5px;line-height:21px;color:#33454D;margin-top:8px}
/* maps panel and layer sheet */
.mp{position:absolute;left:10px;right:10px;bottom:86px;background:#fff;border-radius:18px;overflow:hidden;
box-shadow:0 2px 12px rgba(0,0,0,.28)}
.mp .band .s{line-height:17px}
.mp-icons{position:absolute;right:4px;top:12px;display:flex;gap:18px;color:#fff;padding-right:12px}
.mp-b{padding:6px 0 8px}
.favs{display:flex;gap:8px;padding:8px 12px}
.fav{display:inline-flex;align-items:center;gap:6px;height:34px;padding:0 14px 0 8px;border-radius:17px;
border:1px solid var(--outline);font-size:14.5px;font-weight:500;color:var(--on)}
.fav.on{border:2px solid var(--teal);background:#EAF6F5}
.mp-h{font-size:12.5px;font-weight:500;color:var(--muted);padding:6px 16px 2px;letter-spacing:.2px}
.ly{display:flex;align-items:center;gap:8px;padding:6px 10px 6px 8px}
.ly-th{flex:none;width:36px;height:36px;border-radius:8px;background:#F2F5F6;display:flex;align-items:center;
justify-content:center;color:#9AA8AE}
.ly-th.sel{background:#E2ECEF;border:2px solid var(--teal);color:var(--petrol)}
.ly-n{flex:1;min-width:0}
.ly-t{font-size:15px;line-height:20px;color:var(--on)}
.ly-s{font-size:12.5px;line-height:16px;color:var(--muted)}
.ly-s.one{white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
.ly.grey .ly-t{color:#6F8088}
.ly.grey svg:last-of-type{opacity:1}
.mp-a{display:flex;align-items:center;gap:10px;padding:10px 16px 2px;font-size:14.5px;font-weight:500;
color:var(--petrol)}
.mp.ls{bottom:86px}
.ls-top{display:flex;align-items:center;gap:12px;padding:10px 16px 14px;border-bottom:1px solid #D5DEE2}
.ls-th{width:54px;height:54px;border-radius:10px;background:#E2ECEF;display:flex;align-items:center;
justify-content:center}
.ls-n{flex:1}
.ls-op{display:flex;justify-content:space-between;align-items:center;padding:12px 16px 4px;font-size:14px;
color:var(--on)}
.ls-bar{padding:10px 16px 14px;border-bottom:1px solid #D5DEE2}
.ls-bar div{height:14px;border-radius:7px;background:var(--petrol)}
.mr{display:flex;align-items:center;gap:16px;padding:10px 16px;border-bottom:1px solid #D5DEE2}
.mr:last-child{border-bottom:none}
.mr-n{flex:1;min-width:0}
"""


GROUPS = [
    ("Aujourd'hui", None,
     "Ce que l'application fait aujourd'hui : deux conditions d'affichage (zoom, altitude) et, dans « Rando Hiver », "
     "IGN Pentes partout pareil, quel que soit le bulletin.",
     ["01-actuel-conditions", "01-actuel-carte"]),
    ("Le panneau « Conditions d'affichage »", "Q1",
     "Pente, orientation, zone, saison et bulletin s'ajoutent aux conditions de chaque calque. Trois façons de les "
     "ranger ; recommandée : A, une ligne par condition ajoutée.",
     ["02-A-panneau", "02-A-ajout", "03-B-panneau", "04-C-panneau"]),
    ("Les couleurs de la couche « Risque d'avalanche »", "Q2",
     "Même lieu, même bulletin d'exemple (3 au-dessus de 2200 m, 2 en dessous, versants NO à E). Couleur forte sur "
     "les versants du bulletin, pâle sur les autres, rien sous 30°. Recommandé : B, échelle chaude sans vert.",
     ["05-A-couleurs", "05-B-couleurs", "05-C-couleurs", "05-D-couleurs", "05-E-couleurs"]),
    ("Le bulletin : fiche, expiration, clé, premier usage", "Q6, Q7",
     "Toucher un massif ouvre sa fiche ; un bulletin expiré ou absent se voit (hachures) ; chacun règle sa propre "
     "clé Météo-France.",
     ["06-bulletin", "06-expire", "07-cle", "16-premiere-fois"]),
    ("IGN Pentes et SnowBase Map selon le bulletin", "Q3, Q4, Q8",
     "« Adapter IGN pente et OpenSnowMap » au bulletin : IGN Pentes garde ses couleurs, le bulletin règle son "
     "opacité ; SnowBase Map s'arrête à la limite de la neige du jour.",
     ["08-ign-bulletin", "09-neige-actuel", "09-neige-propose"]),
    ("Massifs et pays", "Q10",
     "Un bulletin par massif, hachures sans bulletin ; chaque carte nationale dans son pays (Chamonix – Zermatt).",
     ["10-massifs", "11-pays-actuel", "11-pays-propose"]),
    ("Zone et saison", "Q9, Q11",
     "La zone d'un calque : un pays, un massif ou une forme dessinée, dedans ou dehors ; sa saison : des dates, "
     "chaque année.",
     ["12-zone-pays", "13-zone-forme", "14-saison"]),
    ("Liste des calques et fiche du calque", None,
     "Les nouveaux sous-titres dans la liste et le résumé des conditions dans la fiche.",
     ["15-calques", "15-fiche"]),
]


def index_page(names):
    known = set(names)
    sections = []
    for title, questions, text, files in GROUPS:
        q = f' <span class="q">{questions}</span>' if questions else ""
        imgs = "".join(f'<a href="{f}.png"><img src="{f}.png" alt="{f}" loading="lazy"></a>' for f in files
                       if f in known)
        links = " · ".join(f'<a href="ecrans/{f}.html">{f}</a>' for f in files if f in known)
        sections.append(f'<section><h2>{title}{q}</h2><p>{text}</p><div class="grid">{imgs}</div>'
                        f'<p class="links">HTML : {links}</p></section>')
    return INDEX.replace("{sections}", "\n".join(sections))


INDEX = """<!doctype html>
<html lang="fr">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>P41.1 et P41.2 — Pente, avalanche, zone et saison : aperçus</title>
<style>
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');
*{box-sizing:border-box}
body{font-family:Roboto,system-ui,sans-serif;margin:0;background:#DDE5E8;color:#122027}
main{max-width:700px;margin:0 auto}
.intro,section{background:#fff;padding:18px 16px 16px;margin:0 0 14px}
h1{font-size:22px;line-height:28px;font-weight:500;margin:0 0 8px;color:#163A4A}
h2{font-size:19px;line-height:25px;font-weight:500;margin:0 0 6px;color:#163A4A}
h2 .q{font-size:13px;font-weight:500;background:#163A4A;color:#fff;border-radius:10px;padding:1px 8px;
vertical-align:3px;margin-left:6px}
p,li{font-size:14.5px;line-height:21px;color:#506169;margin:6px 0}
b{color:#122027;font-weight:500}
.grid{display:grid;grid-template-columns:1fr 1fr;gap:12px;margin-top:10px}
.grid img{width:100%;display:block;border:1px solid #D5DEE2;border-radius:6px}
.links{font-size:12.5px;line-height:18px}
a{color:#0B5B57}
</style>
</head>
<body>
<main>
<div class="intro">
<h1>P41.1 et P41.2 — Pente, avalanche, zone et saison : aperçus</h1>
<p>Conception seulement, aucun code de l'application. Chaque image est un écran de téléphone (360 × 760 dp) avec
son étiquette : <b>Actuel</b> (ce que fait l'application aujourd'hui), <b>Proposé</b>, <b>Variante</b> quand un
choix se pose, <b>Recommandé</b> pour mon choix.</p>
<ul>
<li>L'état actuel vient du test de rendu <b>MapsPanelRenderTest</b> (Robolectric) ou d'une <b>reconstitution</b>
fidèle du code Compose ; chaque image dit laquelle.</li>
<li>Les cartes sont calculées sur le vrai relief (Mapzen Terrain Tiles, ≈ 30 m), mais le fond et IGN Pentes sont
<b>reconstitués</b> : les serveurs de l'IGN étaient fermés à la session.</li>
<li>Les bulletins sont <b>des exemples</b>, pas de vrais bulletins.</li>
</ul>
<p>Questions : <a href="questions.md">questions.md</a> · rapport : <a href="rapport.md">rapport.md</a> ·
spécification : <a href="../../specs/slope-zone-maps.md">docs/specs/slope-zone-maps.md</a></p>
</div>
{sections}
</main>
</body>
</html>
"""


def write_images(src_img, src_renders):
    os.makedirs(IMG, exist_ok=True)
    for name in sorted(os.listdir(src_img)):
        if not name.endswith(".png"):
            continue
        im = Image.open(os.path.join(src_img, name)).convert("RGB")
        im.save(os.path.join(IMG, name[:-4] + ".jpg"), quality=88, optimize=True, progressive=True)
    render = Image.open(os.path.join(src_renders, "conditions-day.png")).convert("RGB")
    render.resize((720, 1520), Image.LANCZOS).save(os.path.join(IMG, "rendu-conditions.png"), optimize=True)


def pack():
    for name in sorted(os.listdir(OUT)):
        if name.endswith(".png"):
            path = os.path.join(OUT, name)
            im = Image.open(path)
            if im.mode == "P":
                continue
            before = os.path.getsize(path)
            im.convert("RGB").quantize(colors=256, method=Image.Quantize.MEDIANCUT,
                                       dither=Image.Dither.FLOYDSTEINBERG).save(path, optimize=True)
            print(f"{name}: {before // 1024} -> {os.path.getsize(path) // 1024} KiB")


def main():
    if len(sys.argv) == 2 and sys.argv[1] == "pack":
        pack()
        return
    if len(sys.argv) != 4 or sys.argv[1] != "write":
        sys.exit(__doc__)
    write_images(sys.argv[2], sys.argv[3])
    with open(os.path.join(SCREENS, "ecran.css"), "w", encoding="utf-8") as f:
        f.write(CSS)
    names = []
    for name, page in screens():
        with open(os.path.join(SCREENS, name + ".html"), "w", encoding="utf-8") as f:
            f.write(page)
        names.append(name)
    with open(os.path.join(OUT, "index.html"), "w", encoding="utf-8") as f:
        f.write(index_page(names))
    print("\n".join(names))


if __name__ == "__main__":
    main()
