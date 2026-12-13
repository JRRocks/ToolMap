#!/usr/bin/env python3
"""The France file of the mobile antennas of ToolMap (P41.12.2, spec `docs/specs/calques-donnees.md` § 2.1).

Reads the CSV of the ANFR observatory (data.anfr.fr, data set `observatoire_2g_3g_4g`, one line per transmitter,
`;`-separated) and writes `antennes-france.tsv.gz`: one line per support, the four operators only, without the
« Projet approuvé » transmitters. Format 1, read by `fr.toolmap.core.network.AntennaFile`:

    toolmap-anfr <TAB> 1 <TAB> <date of the data, YYYY-MM-DD>
    <sup_id> <TAB> <lat> <TAB> <lon> <TAB> <height m, or empty> <TAB> <place> <TAB> <operators>

<operators> is `;`-separated, one per operator: `<operator>|<first date in service, YYYY-MM-DD or empty>|<systems>`,
<systems> `,`-separated, each `<system>/<azimuths>` with the azimuths `.`-separated (empty when the ANFR gives none),
e.g. `free|2024-05-31|LTE 700/200.240.340,NR 3500/200.240.340`. Usage: anfr_compact.py <csv> <out.tsv.gz> <date>.
A missing column stops the script (the ANFR changed its format): nothing is published.
"""
import csv
import gzip
import io
import re
import sys

OPERATORS = {"ORANGE": "orange", "SFR": "sfr", "BOUYGUES TELECOM": "bouygues", "FREE MOBILE": "free"}
KEPT = {"en service", "techniquement opérationnel", "techniquement operationnel"}
REQUIRED = ["adm_lb_nom", "sup_id", "emr_lb_systeme", "statut", "emr_dt", "sup_nm_haut", "list_azimut", "adr_lb_lieu"]
SEPARATORS = re.compile(r"[\t\r\n;|,/]+")
DATE_FR = re.compile(r"^(\d{2})/(\d{2})/(\d{4})")
DATE_ISO = re.compile(r"^(\d{4})-(\d{2})-(\d{2})")
PLACE_MAX = 60


class FormatError(Exception):
    pass


def clean(text):
    return SEPARATORS.sub(" ", text or "").strip()


def iso_date(text):
    text = (text or "").strip()
    m = DATE_ISO.match(text)
    if m:
        return "-".join(m.groups())
    m = DATE_FR.match(text)
    if m:
        return f"{m.group(3)}-{m.group(2)}-{m.group(1)}"
    return ""


def position(row):
    """(lat, lon) from `coordonnees` (« 45.92 , 6.86 ») or from `latitude` and `longitude`; None when unreadable."""
    try:
        if row.get("coordonnees"):
            lat, lon = row["coordonnees"].split(",")
            lat, lon = float(lat), float(lon)
        else:
            lat, lon = float(row["latitude"]), float(row["longitude"])
    except (ValueError, KeyError, TypeError):
        return None
    if not (-90 <= lat <= 90 and -180 <= lon <= 180):
        return None
    return lat, lon


def azimuths(text):
    found = []
    for part in re.split(r"[|;,\s]+", text or ""):
        try:
            found.append(round(float(part)) % 360)
        except ValueError:
            pass
    return sorted(set(found))


def open_text(path):
    raw = open(path, "rb").read()
    if raw[:2] == b"\x1f\x8b":
        raw = gzip.decompress(raw)
    try:
        return io.StringIO(raw.decode("utf-8-sig"))
    except UnicodeDecodeError:
        return io.StringIO(raw.decode("cp1252"))


def convert(source, date):
    """The lines of the file (header first) and counters, from the text stream of the CSV."""
    reader = csv.DictReader(source, delimiter=";")
    columns = [c.strip().lower() for c in (reader.fieldnames or [])]
    reader.fieldnames = columns
    missing = [c for c in REQUIRED if c not in columns]
    if "coordonnees" not in columns and not {"latitude", "longitude"} <= set(columns):
        missing.append("coordonnees")
    if missing:
        raise FormatError("missing columns: " + ", ".join(missing))
    sites = {}
    rows = kept = 0
    for row in reader:
        rows += 1
        if (row["statut"] or "").strip().lower() not in KEPT:
            continue
        operator = OPERATORS.get((row["adm_lb_nom"] or "").strip().upper())
        place = position(row)
        support = (row["sup_id"] or "").strip()
        system = clean(row["emr_lb_systeme"])
        if operator is None or place is None or not support.isdigit() or not system:
            continue
        kept += 1
        site = sites.setdefault(support, {"pos": place, "height": None, "place": "", "ops": {}})
        try:
            height = float((row["sup_nm_haut"] or "").replace(",", "."))
            if 0 < height < 1000:
                site["height"] = max(site["height"] or 0.0, height)
        except ValueError:
            pass
        if not site["place"]:
            site["place"] = clean(row["adr_lb_lieu"])[:PLACE_MAX]
        op = site["ops"].setdefault(operator, {"date": "", "systems": {}})
        day = iso_date(row["emr_dt"])
        if day and (not op["date"] or day < op["date"]):
            op["date"] = day
        op["systems"].setdefault(system, set()).update(azimuths(row["list_azimut"]))
    lines = [f"toolmap-anfr\t1\t{date}"]
    for support in sorted(sites, key=int):
        site = sites[support]
        lat, lon = site["pos"]
        height = "" if site["height"] is None else f"{site['height']:g}"
        ops = []
        for name in sorted(site["ops"]):
            op = site["ops"][name]
            systems = ",".join(
                f"{s}/{'.'.join(str(a) for a in sorted(az))}" for s, az in sorted(op["systems"].items())
            )
            ops.append(f"{name}|{op['date']}|{systems}")
        lines.append(f"{support}\t{lat:.5f}\t{lon:.5f}\t{height}\t{site['place']}\t{';'.join(ops)}")
    return lines, {"rows": rows, "kept": kept, "supports": len(sites)}


def main(argv):
    if len(argv) != 4 or not DATE_ISO.match(argv[3]):
        print(__doc__, file=sys.stderr)
        return 2
    try:
        lines, counts = convert(open_text(argv[1]), argv[3])
    except FormatError as e:
        print(f"ANFR format changed: {e}", file=sys.stderr)
        return 1
    with gzip.open(argv[2], "wt", encoding="utf-8", compresslevel=9) as out:
        out.write("\n".join(lines) + "\n")
    print(f"{counts['rows']} lines read, {counts['kept']} kept, {counts['supports']} supports")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
