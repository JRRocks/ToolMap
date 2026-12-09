#!/usr/bin/env python3
"""Measures for the design of P41.11 (docs/specs/sans-reseau.md, section 4): how long a ToolMap frame stays on the air
with a LoRa radio, and how often a group of radios may send a position without filling the channel.

Run: python3 tools/sans-reseau/temps-antenne.py
Time on air: Semtech LoRa formula (explicit header, CRC on, low data rate optimisation when a symbol lasts 16 ms or
more). A sealed POS frame of ToolMap is 63 bytes (Wire.kt, tools/sans-reseau/longueurs.py).

MeshCore (chosen on 2026-12-09, question 11 C; firmware 1.19.0, read in its sources): preset EU/UK (Narrow),
869.618 MHz, 62.5 kHz, SF8, coding rate 4/5 by default (4/8 in the settings of the French and Swiss communities),
preamble of 32 symbols for SF 8 or less since 1.16.0. A frame of ToolMap goes in a GRP_DATA packet of the group's
channel (BaseChatMesh::sendGroupData, Mesh::createGroupDatagram): 2 bytes of header and path length, 4 of transport
codes when the flood is scoped, 1 per relay (path hashes of 1 byte), channel hash (1) and MAC (2), then data type (2),
length (1) and the frame, ciphered by blocks of 16. A relay waits at random up to 5 x 0.5 x the time on air before
sending the frame again (getRetransmitDelay, tx_delay_factor 0.5). Limits: EU 869.40-869.65 MHz, 10 % duty cycle
(decision 2006/771/EC as amended by 2019/1345), which the French and Swiss communities set on their relays
(« set dutycycle 10 »; the firmware's default is 50 %).

Meshtastic (proposed on 2026-12-08, not kept): LongFast and the other presets at 250 kHz, preamble of 16 symbols, a
position about 91 bytes on the air, 157 once firmware 2.8 signs a broadcast (+66 bytes); Meshtastic holds polite traffic
back above 25 % channel use.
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
    meshcore()
    print("\n# Meshtastic (proposé le 2026-12-08, non retenu le 2026-12-09)\n")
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


MESHCORE_PRESETS = {  # name: (spreading factor, bandwidth in kHz, coding rate denominator)
    "CR 4/5 (défaut du micrologiciel)": (8, 62.5, 5),
    "CR 4/8 (réglage des communautés française et suisse)": (8, 62.5, 8),
}
MESHCORE_PREAMBLE = 32
FRAMES = {  # sealed frames of ToolMap, bytes (longueurs.py)
    "POS (position)": 63,
    "SOS (alerte, sans texte)": 66,
    "SOS + 40 octets de texte": 106,
    "SOS_END (fin d'alerte)": 42,
    "MSG de 40 octets": 84,
}
MAX_DATA = 165  # MAX_GROUP_DATA_LENGTH
EVERY = 120  # seconds between two positions of one radio (question 13: 2 min)
DUTY = 0.10  # EU 869.40-869.65 MHz


def grp_data_packet(data, hops=0, scoped=False):
    """Bytes on the air for a MeshCore GRP_DATA packet carrying `data` bytes."""
    return 2 + (4 if scoped else 0) + hops + 3 + math.ceil((3 + data) / 16) * 16


def mc_air(packet, cr):
    sf, bw, _ = MESHCORE_PRESETS[next(iter(MESHCORE_PRESETS))]
    return time_on_air(packet, sf, bw, cr, MESHCORE_PREAMBLE)


def meshcore():
    print("# MeshCore (choisi le 2026-12-09)\n")
    print("Réglage EU/UK (Narrow) : 869,618 MHz, 62,5 kHz, SF8, préambule de 32 symboles.\n")
    print("## Taille à l'antenne et temps d'antenne d'une trame de ToolMap\n")
    print("| Trame de ToolMap | Octets scellés | À l'antenne, sans relais | Par les relais, avec portée (« scope »), 1er relais | CR 4/5 | CR 4/8 |")
    print("|---|---:|---:|---:|---:|---:|")
    rows = list(FRAMES.items()) + [("le plus grand possible (165 octets)", MAX_DATA)]
    for name, data in rows:
        direct, relayed = grp_data_packet(data), grp_data_packet(data, hops=1, scoped=True)
        print(f"| {name} | {data} | {direct} | {relayed} | {mc_air(direct, 5) * 1000:.0f} ms | {mc_air(direct, 8) * 1000:.0f} ms |")
    pos = grp_data_packet(FRAMES["POS (position)"])
    per_hour = 3600 / EVERY
    print(f"\n## Une position toutes les {EVERY // 60} min ({per_hour:.0f} par heure)\n")
    for label, (_, _, cr) in MESHCORE_PRESETS.items():
        own = per_hour * mc_air(pos, cr)
        print(f"- {label} : votre radio émet {own:.1f} s par heure, {own / 36:.2f} % de l'heure (limite : {DUTY * 100:.0f} %, soit {DUTY * 3600:.0f} s).")
    print(f"\n## Un groupe de {RADIOS} radios, une position toutes les {EVERY // 60} min chacune\n")
    print("| Envoi (question 21) | Émissions par position, au pire | Occupation du canal près du groupe, CR 4/5 | CR 4/8 |")
    print("|---|---:|---:|---:|")
    for label, emissions in (("A · sans relais (« zéro saut »)", 1), (f"C · relais hors réseau : chaque radio du groupe répète une fois", RADIOS)):
        cells = [f"{RADIOS * per_hour * emissions * mc_air(pos, cr) / 36:.1f} %" for _, (_, _, cr) in MESHCORE_PRESETS.items()]
        print(f"| {label} | {emissions} | " + " | ".join(cells) + " |")
    print(f"\n**B · par les relais** : chaque relais qui entend le groupe répète chaque position une fois (trame de {pos + 1} octets, un octet de chemin en plus) ; "
          "le « flood » va ensuite de relais en relais, sans limite donnée par l'expéditeur (64 sauts au plus), sauf portée (« scope ») :\n")
    for label, (_, _, cr) in MESHCORE_PRESETS.items():
        relay = RADIOS * per_hour * mc_air(pos + 1, cr)
        print(f"- {label} : {relay:.0f} s d'émission par heure pour **chaque** relais, soit {relay / (DUTY * 3600) * 100:.0f} % des "
              f"{DUTY * 3600:.0f} s qu'un relais réglé à 10 % peut émettre ({relay / 36:.1f} % de son heure).")
    print("\n## Délai par relais\n")
    for label, (_, _, cr) in MESHCORE_PRESETS.items():
        t = mc_air(pos + 1, cr)
        print(f"- {label} : temps d'antenne {t:.2f} s, plus une attente au hasard de 0 à {2.5 * t:.1f} s : au plus {3.5 * t:.1f} s par relais.")


if __name__ == "__main__":
    main()
