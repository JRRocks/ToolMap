#!/usr/bin/env python3
"""Downloads the ANFR observatory (data.anfr.fr, data set `observatoire_2g_3g_4g`) into the CSV that anfr_compact.py
reads (P41.12.2, ADR-172). The portal's search API gives at most 10 000 rows per query (start + rows <= 10 000) and
no export without a resource id, nor facets: the rows are asked by département, split by operator, generation then
system when one has more (the approved projects are left out by anfr_compact.py). Usage: anfr_fetch.py <out.csv>."""
import csv
import json
import sys
import time
import urllib.parse
import urllib.request

API = "https://data.anfr.fr/d4c/api/records/1.0/search/"
DATASET = "observatoire_2g_3g_4g"
COLUMNS = ["adm_lb_nom", "sup_id", "emr_lb_systeme", "generation", "statut", "emr_dt", "sup_nm_haut",
           "coordonnees", "list_azimut", "adr_lb_lieu", "sta_nm_dpt"]
LIMIT = 10_000
AGENT = "ToolMap/0.1 (+https://github.com/JRRocks/ToolMap)"


def ask(params, opener=None):
    query = [("dataset", DATASET)] + list(params)
    url = API + "?" + urllib.parse.urlencode(query)
    request = urllib.request.Request(url, headers={"User-Agent": AGENT})
    for attempt in range(4):
        try:
            with (opener or urllib.request.urlopen)(request, timeout=300) as answer:
                return json.load(answer)
        except OSError as e:
            if attempt == 3:
                raise
            print(f"  retry after {e}", file=sys.stderr)
            time.sleep(10 * (attempt + 1))


def rows(answer):
    """The rows of a search answer, with the columns of the CSV (missing values empty)."""
    out = []
    for record in answer.get("records", []):
        fields = record.get("fields", {})
        out.append(["" if fields.get(c) is None else str(fields.get(c)) for c in COLUMNS])
    return out


# The départements as the ANFR writes them (« 015 »), Corse in both usual spellings, then the overseas ones; the total
# is checked against the whole dataset, so a missing code stops the run.
DEPARTEMENTS = [f"{n:03d}" for n in range(1, 96) if n != 20] + ["02A", "02B", "2A", "2B"] + [
    str(n) for n in range(971, 979)] + ["986", "987", "988"]
# Fields to split a query on when it has more rows than one page: their usual values, with those seen on that page.
SPLITS = [
    ("adm_lb_nom", ["ORANGE", "SFR", "BOUYGUES TELECOM", "FREE MOBILE"]),
    ("generation", ["2G", "3G", "4G", "5G"]),
    ("emr_lb_systeme", []),
]


def count(params, opener=None):
    # rows=0 answers nhits 0 on this portal: one row is asked.
    return ask([("rows", "1")] + params, opener).get("nhits", 0)


def collect(params, write, opener=None, depth=0):
    """The rows of one query, split on SPLITS while it has more than LIMIT; returns how many were written."""
    answer = ask(params + [("rows", str(LIMIT))], opener)
    found = rows(answer)
    hits = answer.get("nhits", len(found))
    if hits <= LIMIT:
        for row in found:
            write(row)
        return len(found)
    if depth == len(SPLITS):
        raise SystemExit(f"{hits} rows in {params}, more than {LIMIT} and nothing left to split on")
    field, usual = SPLITS[depth]
    seen = {str(r.get("fields", {}).get(field, "")) for r in answer.get("records", [])}
    values = sorted((seen | set(usual)) - {""})
    parts = [params + [(f"refine.{field}", v)] for v in values]
    return sum(collect(part, write, opener, depth + 1) for part in parts if count(part, opener))


def fetch(write, opener=None):
    """Every row, by département (split when needed); stops when less than 99 % of the dataset came."""
    expected = count([], opener)
    got = 0
    for dpt in DEPARTEMENTS:
        part = [("refine.sta_nm_dpt", dpt)]
        if count(part, opener):
            got += collect(part, write, opener)
    print(f"{got} rows of {expected}")
    if expected == 0 or got < expected * 0.99:
        raise SystemExit(f"only {got} rows of {expected}")
    return got


def main(argv):
    if len(argv) != 2:
        print(__doc__, file=sys.stderr)
        return 2
    with open(argv[1], "w", encoding="utf-8", newline="") as f:
        out = csv.writer(f, delimiter=";")
        out.writerow(COLUMNS)
        fetch(out.writerow)
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
