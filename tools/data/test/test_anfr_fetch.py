import io
import json
import os
import sys
import unittest
import urllib.parse

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
import anfr_fetch  # noqa: E402
import anfr_compact  # noqa: E402


def record(i, dpt, op):
    return {"fields": {"adm_lb_nom": op, "sup_id": 1000 + i, "emr_lb_systeme": "LTE 800", "generation": "4G",
                       "statut": "En service", "emr_dt": "2020-01-02", "sup_nm_haut": "30",
                       "coordonnees": "45.0 , 6.0", "list_azimut": "0|120", "adr_lb_lieu": "Lieu", "sta_nm_dpt": dpt}}


class FakeOpener:
    """The search API with a page of 2 rows: one Free row in 074, two Orange and one SFR row in 075."""

    DATA = [("FREE MOBILE", "074"), ("ORANGE", "075"), ("ORANGE", "075"), ("SFR", "075")]

    def __init__(self, extra=0):
        self.asked = []
        self.extra = extra

    def __call__(self, request, timeout):
        q = dict(urllib.parse.parse_qsl(urllib.parse.urlparse(request.full_url).query))
        self.asked.append(q)
        op, dpt = q.get("refine.adm_lb_nom"), q.get("refine.sta_nm_dpt")
        hits = [(o, d) for o, d in self.DATA if op in (None, o) and dpt in (None, d)]
        total = len(hits) + (self.extra if dpt is None else 0)
        body = {"nhits": total}
        if q["rows"] != "0":
            body["records"] = [record(i, d, o) for i, (o, d) in enumerate(hits[: int(q["rows"])])]
        return io.BytesIO(json.dumps(body).encode())


class AnfrFetchTest(unittest.TestCase):
    def setUp(self):
        self.limit = anfr_fetch.LIMIT
        anfr_fetch.LIMIT = 2

    def tearDown(self):
        anfr_fetch.LIMIT = self.limit

    def test_by_departement_split_by_operator(self):
        opener = FakeOpener()
        out = []
        self.assertEqual(4, anfr_fetch.fetch(out.append, opener))
        self.assertEqual(["FREE MOBILE", "1000", "LTE 800"], out[0][:3])
        asked = [(q.get("refine.sta_nm_dpt"), q.get("refine.adm_lb_nom")) for q in opener.asked if q["rows"] != "0"]
        self.assertEqual([("074", None), ("075", None), ("075", "ORANGE"), ("075", "SFR")], asked)

    def test_rows_missing_stop(self):
        with self.assertRaises(SystemExit):
            anfr_fetch.fetch(lambda row: None, FakeOpener(extra=1))

    def test_no_departement_stops(self):
        with self.assertRaises(SystemExit):
            anfr_fetch.fetch(lambda row: None, lambda request, timeout: io.BytesIO(b'{"nhits": 0}'))

    def test_the_csv_reads_in_the_compact_script(self):
        lines = [";".join(anfr_fetch.COLUMNS)]
        anfr_fetch.fetch(lambda row: lines.append(";".join(row)), FakeOpener())
        compact, counts = anfr_compact.convert(io.StringIO("\n".join(lines) + "\n"), "2026-12-13")
        self.assertEqual(4, counts["kept"])


if __name__ == "__main__":
    unittest.main()
