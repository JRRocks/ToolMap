#!/usr/bin/env python3
"""Measures for the design of P41.9 to P41.11 (docs/specs/sans-reseau.md): how long the SMS of each proposed format
are in the GSM 03.38 alphabet, and how big the sealed frames of the position sharing are on an SMS or a LoRa radio.

Run: python3 tools/sans-reseau/longueurs.py
Nothing here is application code: the formats are the ones the spec proposes, the frame sizes follow
core/src/main/kotlin/fr/toolmap/core/p2p/Wire.kt (header 2, nonce 12, tag 16).
"""

import base64
import math

# GSM 03.38 basic table (one septet each) and its extension table (escape + septet: two each).
BASIC = (
    "@£$¥èéùìòÇ\nØø\rÅåΔ_ΦΓΛΩΠΨΣΘΞ\x1bÆæßÉ !\"#¤%&'()*+,-./0123456789:;<=>?"
    "¡ABCDEFGHIJKLMNOPQRSTUVWXYZÄÖÑÜ§¿abcdefghijklmnopqrstuvwxyzäöñüà"
)
EXTENSION = "^{}\\[~]|€\x0c"


def sms_cost(text):
    """(encoding, units, messages): GSM-7 when every character is in the tables, else UCS-2."""
    if all(c in BASIC or c in EXTENSION for c in text):
        units = sum(2 if c in EXTENSION else 1 for c in text)
        return "GSM-7", units, 1 if units <= 160 else math.ceil(units / 153)
    units = len(text.encode("utf-16-be")) // 2
    return "UCS-2", units, 1 if units <= 70 else math.ceil(units / 67)


def outside_gsm(text):
    return sorted({c for c in text if c not in BASIC and c not in EXTENSION})


def b64url(n_bytes):
    return base64.urlsafe_b64encode(bytes(n_bytes)).decode().rstrip("=")


# Sealed frames of Wire.kt: type (1) + ttl (1) + nonce (12) + payload + tag (16).
FIX = 4 + 4 + 2 + 2 + 2 + 2 + 4 + 1  # PeerFix.BYTES
FRAMES = {
    "POS (position)": 8 + 4 + FIX,
    "SOS avec position, sans texte": 8 + 4 + 1 + FIX + 2,
    "SOS avec position et 40 octets de texte": 8 + 4 + 1 + FIX + 2 + 40,
    "SOS_END (alerte levée)": 8 + 4,
    "MSG de 40 octets": 8 + 4 + 2 + 40,
    "STATE": 8 + 4 + 1,
}
OVERHEAD = 2 + 12 + 16

PAGE = "https://jrrocks.github.io/ToolMap/"


def simple_variants(lat, lon, alt, acc, hhmm):
    """The text of « Ma position par SMS » (simple version), one per link choice of question 4 (letters of
    docs/previews/p41-sans-reseau/questions.md and of the preview n12-3); `toolmap://` is measured but not proposed."""
    pos = f"{lat}, {lon}"
    head = f"Ma position à {hhmm} : {pos} (alt. {alt} m, précision {acc} m)."
    return {
        "A page ToolMap + alt., préc., heure": f"{head} {PAGE}p#{lat},{lon},{alt},{acc},{STAMP}",
        "B page ToolMap, coordonnées seules": f"{head} {PAGE}p#{lat},{lon}",
        "C lien geo:": f"{head} geo:{lat},{lon}",
        "D lien OpenStreetMap": f"{head} https://www.openstreetmap.org/?mlat={lat}&mlon={lon}#map=15/{lat}/{lon}",
        "E texte seul": head,
        "(écarté) lien toolmap://": f"{head} toolmap://p?ll={lat},{lon}",
    }


# 2026-12-08 14:32 in Paris, the time of the fix in the previews (« 14h32 » in the SMS, « 14:32 » in the app).
STAMP = 1796736720


def ddm(value, positive, negative):
    """Degrees and decimal minutes as CoordinateFormat.degreesDecimalMinutes writes them: `45° 05.526' N`."""
    total = round(abs(value) * 60 * 1000)
    degrees, rest = divmod(total, 60 * 1000)
    return f"{degrees}° {rest / 1000:06.3f}' {positive if value >= 0 else negative}"


def utm(lat, lon):
    """UTM as CoordinateFormat.utm writes it (`32T 269785 E 4996658 N`), WGS 84, series of Snyder (USGS 1395)."""
    a, f, k0 = 6378137.0, 1 / 298.257223563, 0.9996
    e2 = f * (2 - f)
    ep2 = e2 / (1 - e2)
    zone = int((lon + 180) // 6) + 1
    phi, lam = math.radians(lat), math.radians(lon - ((zone - 1) * 6 - 180 + 3))
    n = a / math.sqrt(1 - e2 * math.sin(phi) ** 2)
    t, c, aa = math.tan(phi) ** 2, ep2 * math.cos(phi) ** 2, lam * math.cos(phi)
    m = a * (
        (1 - e2 / 4 - 3 * e2**2 / 64 - 5 * e2**3 / 256) * phi
        - (3 * e2 / 8 + 3 * e2**2 / 32 + 45 * e2**3 / 1024) * math.sin(2 * phi)
        + (15 * e2**2 / 256 + 45 * e2**3 / 1024) * math.sin(4 * phi)
        - (35 * e2**3 / 3072) * math.sin(6 * phi)
    )
    x = k0 * n * (aa + (1 - t + c) * aa**3 / 6 + (5 - 18 * t + t**2 + 72 * c - 58 * ep2) * aa**5 / 120) + 500000
    y = k0 * (m + n * math.tan(phi) * (aa**2 / 2 + (5 - t + 9 * c + 4 * c**2) * aa**4 / 24
                                       + (61 - 58 * t + t**2 + 600 * c - 330 * ep2) * aa**6 / 720))
    band = "CDEFGHJKLMNPQRSTUVWX"[int((lat + 80) // 8)]
    return f"{zone}{band} {round(x)} E {round(y)} N"


def unit_variants(lat, lon, alt, acc, hhmm):
    """Question 17: the text in decimal degrees and meters whatever the settings (A), or in the sender's « Format de
    position » and « Unité de distance » (B, link unchanged), or decimal degrees plus the chosen format (C)."""
    link = f"{PAGE}p#{lat},{lon},{alt},{acc},{STAMP}"
    dd = f"{lat}, {lon}"
    dm = f"{ddm(float(lat), 'N', 'S')}, {ddm(float(lon), 'E', 'W')}"
    grid = utm(float(lat), float(lon))
    feet, acc_ft = round(alt / 0.3048), round(acc / 0.3048)
    return {
        "A degrés décimaux, mètres": f"Ma position à {hhmm} : {dd} (alt. {alt} m, précision {acc} m). {link}",
        "B degrés-minutes, mètres": f"Ma position à {hhmm} : {dm} (alt. {alt} m, précision {acc} m). {link}",
        "B UTM, mètres": f"Ma position à {hhmm} : {grid} (alt. {alt} m, précision {acc} m). {link}",
        "B degrés décimaux, pieds": f"Ma position à {hhmm} : {dd} (alt. {feet} ft, précision {acc_ft} ft). {link}",
        "C degrés décimaux + UTM": f"Ma position à {hhmm} : {dd} (UTM {grid}) (alt. {alt} m, précision {acc} m). {link}",
    }


def shortest_variants(lat, lon, alt, acc, hhmm):
    """Question 17, note of the user (2026-12-09): « Le format le plus court en caractères pour la légèreté de transfer,
    l'application réadapte ensuit au format utilisateur ». The link of question 4 A carries the position, the altitude,
    the accuracy and the time of the fix: alone, it is the shortest message that keeps all of them."""
    link = f"{PAGE}p#{lat},{lon},{alt},{acc},{STAMP}"
    return {
        "avant : texte + lien (proposé le 2026-12-08)": f"Ma position à {hhmm} : {lat}, {lon} (alt. {alt} m, précision {acc} m). {link}",
        "« Ma position : » + lien": f"Ma position : {link}",
        "lien seul (proposé)": link,
        "lien seul sans « https:// » (cliquable ? à vérifier)": link.removeprefix("https://"),
    }


# The alert to the group, also by SMS to the contacts chosen in the phone (question 10, answer of 2026-12-09: « a, aux
# contacts choisis »). The text keeps to the GSM alphabet, so that a message of up to 72 characters stays in one SMS:
# the letters outside it are written without their accent, as the note of question 17 asks for the shortest form.
GSM_PLAIN = {
    "â": "a", "ê": "e", "î": "i", "ô": "o", "û": "u", "ë": "e", "ï": "i", "ÿ": "y", "ç": "c", "œ": "oe",
    "À": "A", "Â": "A", "È": "E", "Ê": "E", "Ë": "E", "Î": "I", "Ï": "I", "Ô": "O", "Û": "U", "Ù": "U", "Ÿ": "Y",
    "Œ": "OE", "’": "'", "‘": "'", "«": '"', "»": '"', "“": '"', "”": '"', "\u00a0": " ", "\u202f": " ", "…": "...",
    "–": "-", "—": "-",
}


def gsm_plain(text):
    """[text] in the GSM alphabet: each letter of GSM_PLAIN replaced, anything else outside the alphabet as « ? »."""
    out = "".join(GSM_PLAIN.get(c, c) for c in text)
    return "".join(c if c in BASIC or c in EXTENSION else "?" for c in out)


def alert_variants(lat, lon, alt, acc, stamp):
    link = f"{PAGE}p#{lat},{lon},{alt},{acc},{stamp}"
    return {
        "alerte sans message": f"ALERTE ToolMap : {link}",
        "alerte et message": f"ALERTE ToolMap : Cheville tordue, on redescend doucement. {link}",
        "alerte, message avec « ê » tel quel": f"ALERTE ToolMap : Genou bloqué, on attend sous la tête du télésiège. {link}",
        "alerte, le même message sans l'accent": f"ALERTE ToolMap : {gsm_plain('Genou bloqué, on attend sous la tête du télésiège.')} {link}",
        "nouvelle position (question 22, A)": f"ALERTE ToolMap, nouvelle position : {link}",
        "fin de l'alerte": "Alerte ToolMap levée.",
    }


def main():
    print("## SMS de la version simple (P41.9)\n")
    print("| Format | Cas | Caractères | Codage | Unités | SMS | Hors GSM-7 |")
    print("|---|---|---:|---|---:|---:|---|")
    cases = {
        "courant": ("45.09210", "6.07030", 1824, 5, "14h32"),
        "pire": ("-89.99999", "-179.99999", 4808, 999, "23h59"),
    }
    for case, values in cases.items():
        for name, text in simple_variants(*values).items():
            enc, units, msgs = sms_cost(text)
            bad = "".join(outside_gsm(text)) or "—"
            print(f"| {name} | {case} | {len(text)} | {enc} | {units} | {msgs} | {bad} |")
    sample = simple_variants(*cases["courant"])["A page ToolMap + alt., préc., heure"]
    print(f"\nExemple (A, courant) : `{sample}`\n")
    for c in "°±·’çêâîôûœ":
        print(f"- « {c} » : {'GSM-7' if c in BASIC else ('extension' if c in EXTENSION else 'absent : tout le SMS passe en UCS-2, 70 caractères')}")

    print("\n## Unités du SMS (question 17, proposées le 2026-12-08, remplacées par la note du 2026-12-09), cas courant\n")
    print("| Variante | Caractères | Codage | Unités | SMS | Hors GSM-7 |")
    print("|---|---:|---|---:|---:|---|")
    for name, text in unit_variants(*cases["courant"]).items():
        enc, units, msgs = sms_cost(text)
        bad = "".join(outside_gsm(text)) or "—"
        print(f"| {name} | {len(text)} | {enc} | {units} | {msgs} | {bad} |")
        print(f"|   `{text}` | | | | | |")

    print("\n## Message le plus court (question 17, note du 2026-12-09)\n")
    print("| Message | Cas | Caractères | Codage | Unités | SMS |")
    print("|---|---|---:|---|---:|---:|")
    for case, values in cases.items():
        for name, text in shortest_variants(*values).items():
            enc, units, msgs = sms_cost(text)
            print(f"| {name} | {case} | {len(text)} | {enc} | {units} | {msgs} |")
    print(f"\nLien seul (courant) : `{shortest_variants(*cases['courant'])['lien seul (proposé)']}`")

    print("\n## Alerte au groupe aussi par SMS, aux contacts choisis (question 10, réponse du 2026-12-09)\n")
    print("| SMS | Cas | Caractères | Codage | Unités | SMS | Hors GSM-7 |")
    print("|---|---|---:|---|---:|---:|---|")
    alert_cases = {"courant": cases["courant"][:4] + (STAMP,), "pire": cases["pire"][:4] + (4102444799,)}
    for case, values in alert_cases.items():
        for name, text in alert_variants(*values).items():
            enc, units, msgs = sms_cost(text)
            bad = "".join(outside_gsm(text)) or "—"
            print(f"| {name} | {case} | {len(text)} | {enc} | {units} | {msgs} | {bad} |")
    for case, values in alert_cases.items():
        room = 160 - len(alert_variants(*values)["alerte sans message"]) - 1
        print(f"\nPlace pour le message dans 1 SMS ({case}) : {room} caractères GSM-7")
    print(f"\nExemple (courant) : `{alert_variants(*alert_cases['courant'])['alerte et message']}`")

    print("\n## Trames scellées (Wire.kt) sur un SMS (secours automatique, non retenu le 2026-12-09, question 7 C)\n")
    print("| Trame | Octets | Base64url (car.) | phrase longue + page /g# | « ToolMap : » + page /g# | « ToolMap : » + toolmap://g?d= |")
    print("|---|---:|---:|---:|---:|---:|")
    for name, payload in FRAMES.items():
        n = OVERHEAD + payload
        code = b64url(n)
        variants = (
            f"ToolMap : position chiffrée pour le groupe. {PAGE}g#{code}",
            f"ToolMap : {PAGE}g#{code}",
            f"ToolMap : toolmap://g?d={code}",
        )
        cells = " | ".join(f"{u} ({m} SMS)" for _, u, m in map(sms_cost, variants))
        print(f"| {name} | {n} | {len(code)} | {cells} |")
    sos = b64url(OVERHEAD + FRAMES["SOS avec position, sans texte"])
    for alert in (
        f"ALERTE ToolMap de Paul : touchez le lien pour voir sa position. {PAGE}g#{sos}",
        f"ALERTE ToolMap : {PAGE}g#{sos}",
    ):
        enc, units, msgs = sms_cost(alert)
        print(f"\nAlerte du groupe par SMS : {units} unités {enc}, {msgs} SMS : `{alert}`")

    print("\n## Coût d'une sortie (version automatique, non retenue le 2026-12-09)\n")
    for minutes in (10, 15, 30, 60):
        per_hour = 60 / minutes
        print(f"- toutes les {minutes} min : {per_hour:g} SMS par heure et par destinataire, "
              f"{per_hour * 8:g} sur 8 h, {per_hour * 8 * 3:g} pour 3 destinataires")


if __name__ == "__main__":
    main()
