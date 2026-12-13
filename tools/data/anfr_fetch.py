#!/usr/bin/env python3
"""Downloads the ANFR observatory (data.anfr.fr, data set `observatoire_2g_3g_4g`) into the CSV that anfr_compact.py
reads (P41.12.2, ADR-172). The portal's search API gives at most 10 000 rows per query (start + rows <= 10 000) and
no export without a resource id: the rows are asked by département (facet `sta_nm_dpt`), then by operator when a
département has more (the approved projects are left out by anfr_compact.py). Usage: anfr_fetch.py <out.csv>."""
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


def facets(answer, name):
    """{value: count} of the facet [name] of a search answer."""
    for group in answer.get("facet_groups", []):
        if group.get("name") == name:
            return {f["name"]: f["count"] for f in group.get("facets", [])}
    return {}


def rows(answer):
    """The rows of a search answer, with the columns of the CSV (missing values empty)."""
    out = []
    for record in answer.get("records", []):
        fields = record.get("fields", {})
        out.append(["" if fields.get(c) is None else str(fields.get(c)) for c in COLUMNS])
    return out


def fetch(write, opener=None):
    total = ask([("rows", "1"), ("facet", "sta_nm_dpt")], opener)
    departements = facets(total, "sta_nm_dpt")
    expected = total.get("nhits", 0)
    print(f"{expected} rows, {len(departements)} départements")
    if not departements or expected == 0:
        raise SystemExit("no département in the answer: " + json.dumps(total)[:600])
    got = 0
    for dpt, count in sorted(departements.items()):
        parts = [[("refine.sta_nm_dpt", dpt)]]
        if count > LIMIT:
            by_op = facets(ask([("rows", "1"), ("refine.sta_nm_dpt", dpt), ("facet", "adm_lb_nom")], opener), "adm_lb_nom")
            if max(by_op.values(), default=0) > LIMIT:
                raise SystemExit(f"département {dpt}: more than {LIMIT} rows for one operator")
            parts = [[("refine.sta_nm_dpt", dpt), ("refine.adm_lb_nom", op)] for op in by_op]
        for part in parts:
            found = rows(ask(part + [("rows", str(LIMIT))], opener))
            for row in found:
                write(row)
            got += len(found)
    print(f"{got} rows written")
    if got < expected * 0.99 or got == 0:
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
