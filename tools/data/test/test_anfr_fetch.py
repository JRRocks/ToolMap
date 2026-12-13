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
    """The search API on two départements, the second over the limit for one query."""

    def __init__(self):
        self.asked = []

    def __call__(self, request, timeout):
        q = dict(urllib.parse.parse_qsl(urllib.parse.urlparse(request.full_url).query))
        self.asked.append(q)
        if q.get("facet") == "sta_nm_dpt":
            body = {"nhits": 4, "facet_groups": [{"name": "sta_nm_dpt", "facets": [
                {"name": "074", "count": 1}, {"name": "075", "count": anfr_fetch.LIMIT + 1}]}]}
        elif q.get("facet") == "adm_lb_nom":
            body = {"facet_groups": [{"name": "adm_lb_nom", "facets": [
                {"name": "ORANGE", "count": 2}, {"name": "SFR", "count": 1}]}]}
        elif q.get("refine.sta_nm_dpt") == "074":
            body = {"records": [record(1, "074", "FREE MOBILE")]}
        else:
            op = q["refine.adm_lb_nom"]
            body = {"records": [record(i, "075", op) for i in range(2 if op == "ORANGE" else 1)]}
        return io.BytesIO(json.dumps(body).encode())


class AnfrFetchTest(unittest.TestCase):
    def test_by_departement_then_by_operator(self):
        opener = FakeOpener()
        out = []
        self.assertEqual(4, anfr_fetch.fetch(out.append, opener))
        self.assertEqual(["FREE MOBILE", "1001", "LTE 800"], out[0][:3])
        asked = [q.get("refine.adm_lb_nom") for q in opener.asked if q.get("rows") == str(anfr_fetch.LIMIT)]
        self.assertEqual([None, "ORANGE", "SFR"], asked)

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
