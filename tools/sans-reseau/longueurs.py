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
    """The text of « Ma position par SMS » (simple version), one per link choice of question 4."""
    pos = f"{lat}, {lon}"
    head = f"Ma position à {hhmm} : {pos} (alt. {alt} m, précision {acc} m)."
    return {
        "A page ToolMap": f"{head} {PAGE}p#{lat},{lon}",
        "A' page ToolMap + alt., préc., heure": f"{head} {PAGE}p#{lat},{lon},{alt},{acc},1765201920",
        "B lien geo:": f"{head} geo:{lat},{lon}",
        "C lien OpenStreetMap": f"{head} https://www.openstreetmap.org/?mlat={lat}&mlon={lon}#map=16/{lat}/{lon}",
        "D texte seul": f"{head} Envoyé avec ToolMap.",
        "E lien toolmap://": f"{head} toolmap://p?ll={lat},{lon}",
    }


def main():
    print("## SMS de la version simple (P41.9)\n")
    print("| Format | Cas | Caractères | Codage | Unités | SMS | Hors GSM-7 |")
    print("|---|---|---:|---|---:|---:|---|")
    cases = {
        "courant": ("45.09210", "6.07030", 1432, 8, "14h32"),
        "pire": ("-89.99999", "-179.99999", 4808, 999, "23h59"),
    }
    for case, values in cases.items():
        for name, text in simple_variants(*values).items():
            enc, units, msgs = sms_cost(text)
            bad = "".join(outside_gsm(text)) or "—"
            print(f"| {name} | {case} | {len(text)} | {enc} | {units} | {msgs} | {bad} |")
    sample = simple_variants(*cases["courant"])["A page ToolMap"]
    print(f"\nExemple (A, courant) : `{sample}`\n")
    for c in "°±·’çêâîôûœ":
        print(f"- « {c} » : {'GSM-7' if c in BASIC else ('extension' if c in EXTENSION else 'absent : tout le SMS passe en UCS-2, 70 caractères')}")

    print("\n## Trames scellées (Wire.kt) sur un SMS ou une radio LoRa (P41.9, P41.11)\n")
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

    print("\n## Coût d'une sortie (version automatique)\n")
    for minutes in (10, 15, 30, 60):
        per_hour = 60 / minutes
        print(f"- toutes les {minutes} min : {per_hour:g} SMS par heure et par destinataire, "
              f"{per_hour * 8:g} sur 8 h, {per_hour * 8 * 3:g} pour 3 destinataires")


if __name__ == "__main__":
    main()
