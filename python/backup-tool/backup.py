"""Sichert einen Ordner als ZIP mit Zeitstempel und löscht alte Sicherungen."""
import argparse
import zipfile
from datetime import datetime
from pathlib import Path


def sichern(quelle, ziel, jetzt=None):
    """Packt `quelle` in eine ZIP-Datei unter `ziel` und gibt deren Pfad zurück."""
    quelle, ziel = Path(quelle), Path(ziel)
    if not quelle.is_dir():
        raise NotADirectoryError(f"Quellordner nicht gefunden: {quelle}")
    ziel.mkdir(parents=True, exist_ok=True)
    stempel = (jetzt or datetime.now()).strftime("%Y-%m-%d_%H%M%S")
    archiv = ziel / f"{quelle.name}_{stempel}.zip"
    with zipfile.ZipFile(archiv, "w", zipfile.ZIP_DEFLATED) as zip_datei:
        for datei in sorted(quelle.rglob("*")):
            if datei.is_file():
                zip_datei.write(datei, datei.relative_to(quelle))
    return archiv


def aufraeumen(ziel, name, behalten):
    """Behält die `behalten` neuesten Sicherungen von `name` und löscht den Rest."""
    sicherungen = sorted(Path(ziel).glob(f"{name}_*.zip"))
    zu_loeschen = sicherungen[:-behalten] if behalten > 0 else sicherungen
    for alt in zu_loeschen:
        alt.unlink()
    return zu_loeschen


def main():
    parser = argparse.ArgumentParser(description="Ordner als ZIP sichern")
    parser.add_argument("quelle", help="Ordner, der gesichert werden soll")
    parser.add_argument("ziel", help="Ordner für die Sicherungen")
    parser.add_argument("--behalten", type=int, default=5, help="Anzahl der Sicherungen, die bleiben")
    args = parser.parse_args()

    archiv = sichern(args.quelle, args.ziel)
    print(f"Gesichert: {archiv} ({archiv.stat().st_size / 1024:.1f} KiB)")
    for alt in aufraeumen(args.ziel, Path(args.quelle).name, args.behalten):
        print(f"Gelöscht:  {alt}")


if __name__ == "__main__":
    main()
