import tempfile
import unittest
import zipfile
from datetime import datetime
from pathlib import Path

from backup import aufraeumen, sichern


class BackupTest(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.quelle = Path(self.tmp.name) / "daten"
        self.ziel = Path(self.tmp.name) / "sicherungen"
        (self.quelle / "unter").mkdir(parents=True)
        (self.quelle / "a.txt").write_text("hallo", encoding="utf-8")
        (self.quelle / "unter" / "b.txt").write_text("welt", encoding="utf-8")

    def tearDown(self):
        self.tmp.cleanup()

    def test_sichert_alle_dateien(self):
        archiv = sichern(self.quelle, self.ziel, datetime(2026, 11, 16, 10, 30, 0))
        self.assertEqual(archiv.name, "daten_2026-11-16_103000.zip")
        with zipfile.ZipFile(archiv) as zip_datei:
            self.assertEqual(sorted(zip_datei.namelist()), ["a.txt", "unter/b.txt"])

    def test_behaelt_nur_die_neuesten(self):
        for tag in (1, 2, 3, 4):
            sichern(self.quelle, self.ziel, datetime(2026, 11, tag))
        geloescht = aufraeumen(self.ziel, "daten", 2)
        self.assertEqual(len(geloescht), 2)
        rest = sorted(p.name for p in self.ziel.glob("*.zip"))
        self.assertEqual(rest, ["daten_2026-11-03_000000.zip", "daten_2026-11-04_000000.zip"])

    def test_fehlender_quellordner(self):
        with self.assertRaises(NotADirectoryError):
            sichern(self.quelle / "gibtsnicht", self.ziel)


if __name__ == "__main__":
    unittest.main()
