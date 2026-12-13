import gzip
import io
import os
import subprocess
import sys
import tempfile
import unittest

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, os.path.dirname(HERE))
import anfr_compact  # noqa: E402


class AnfrCompactTest(unittest.TestCase):
    def lines(self):
        with open(os.path.join(HERE, "anfr-extrait.csv"), encoding="utf-8") as f:
            return anfr_compact.convert(f, "2026-12-03")

    def test_one_line_per_support_without_approved_projects(self):
        lines, counts = self.lines()
        self.assertEqual("toolmap-anfr\t1\t2026-12-03", lines[0])
        self.assertEqual(3, counts["supports"])
        self.assertEqual(
            "1722557\t45.87861\t6.88722\t21.5\tAiguille du Midi\t"
            "free|2024-05-31|5G NR 3500/200.240.340,LTE 700/200.240.340;sfr|2017-07-18|GSM 900/",
            lines[3],
        )

    def test_french_dates_and_missing_height(self):
        lines, _ = self.lines()
        self.assertEqual("900123\t45.10000\t5.90000\t30\tLe Sappey\tbouygues|2011-03-12|UMTS 2100/0.120.240", lines[1])
        self.assertEqual("900126\t45.30000\t5.70000\t\tSans hauteur\torange||LTE 1800/10", lines[2])

    def test_a_missing_column_stops(self):
        with self.assertRaises(anfr_compact.FormatError):
            anfr_compact.convert(io.StringIO("sup_id;statut\n1;En service\n"), "2026-12-03")

    def test_the_script_writes_a_gzip_file(self):
        with tempfile.TemporaryDirectory() as tmp:
            out = os.path.join(tmp, "a.tsv.gz")
            script = os.path.join(os.path.dirname(HERE), "anfr_compact.py")
            subprocess.run([sys.executable, script, os.path.join(HERE, "anfr-extrait.csv"), out, "2026-12-03"],
                           check=True)
            with gzip.open(out, "rt", encoding="utf-8") as f:
                self.assertEqual(4, len(f.read().splitlines()))


if __name__ == "__main__":
    unittest.main()
