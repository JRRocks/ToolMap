#!/usr/bin/env python3
"""Measures for the design of P41.11 (docs/specs/sans-reseau.md, section 4.4): how long a ToolMap frame stays on the air
with a Meshtastic radio, and how often a group of radios may send a position without filling the channel.

Run: python3 tools/sans-reseau/temps-antenne.py
Time on air: Semtech LoRa formula (explicit header, CRC on, coding rate 4/5, preamble of 16 symbols as Meshtastic
uses, low data rate optimisation when a symbol lasts 16 ms or more). Payload sizes: a sealed POS frame of ToolMap is
63 bytes (Wire.kt), about 91 bytes on the air with the Meshtastic header and Data wrapping, about 157 bytes once
firmware 2.8 signs a broadcast (+66 bytes). Limits: EU 868 band, 10 % duty cycle per radio and per rolling hour;
Meshtastic holds polite traffic back above 25 % channel use.
"""

import math

PRESETS = {  # name: (spreading factor, bandwidth in kHz, coding rate denominator)
    "LongFast": (11, 250, 5),
    "MediumFast": (9, 250, 5),
    "ShortFast": (7, 250, 5),
}
PAYLOADS = {60: "60 octets", 91: "91 octets (position ToolMap)", 157: "157 octets (la même, signée en 2.8)"}
RADIOS = 5  # radios of the group
REPEATS = (2, 5)  # times a frame is sent on the air: once by its author, then by relays
CHANNEL_LIMIT = 25.0  # % of channel use above which Meshtastic holds polite traffic back
INTERVALS = (15, 30, 60, 120, 180, 300, 600)  # seconds between two positions of one radio


def time_on_air(payload, sf, bw_khz, cr=5, preamble=16):
    """Seconds on the air for one LoRa frame."""
    symbol = (2 ** sf) / (bw_khz * 1000.0)
    ldro = 1 if symbol >= 0.016 else 0
    blocks = math.ceil((8 * payload - 4 * sf + 28 + 16) / (4 * (sf - 2 * ldro)))
    symbols = 8 + max(blocks * cr, 0)
    return (preamble + 4.25) * symbol + symbols * symbol


def channel_use(payload, sf, bw_khz, interval, repeats):
    """Percent of the channel used when every radio sends one frame per interval, each frame sent `repeats` times."""
    return RADIOS * repeats * time_on_air(payload, sf, bw_khz) / interval * 100


def main():
    print("## Temps d'antenne d'une trame\n")
    print("| Charge LoRa | " + " | ".join(PRESETS) + " |")
    print("|---|" + "---:|" * len(PRESETS))
    for payload, label in PAYLOADS.items():
        cells = [f"{time_on_air(payload, sf, bw) * 1000:,.0f} ms".replace(",", " ") for sf, bw, _ in PRESETS.values()]
        print(f"| {label} | " + " | ".join(cells) + " |")

    print(f"\n## Rythme le plus rapide sous {CHANNEL_LIMIT:.0f} % d'occupation ({RADIOS} radios, chaque trame "
          f"émise {REPEATS[-1]} fois au pire)\n")
    for name, (sf, bw, _) in PRESETS.items():
        for payload in (91, 157):
            ok = [t for t in INTERVALS if channel_use(payload, sf, bw, t, REPEATS[-1]) <= CHANNEL_LIMIT]
            best = f"une position toutes les {ok[0]} s" if ok else "aucun rythme de la liste"
            print(f"- {name}, {payload} octets : {best} "
                  f"({channel_use(payload, sf, bw, ok[0], REPEATS[-1]):.1f} % du canal)" if ok else f"- {name} : {best}")

    sf, bw, _ = PRESETS["LongFast"]
    own = 3600 / 120 * time_on_air(91, sf, bw)
    print(f"\nLongFast, une position toutes les 2 min : {own:.1f} s d'émission par heure pour ses propres positions, "
          f"{own / 3600 * 100:.2f} % de l'heure (limite : 10 %).")


if __name__ == "__main__":
    main()
