"""Erzeugt sichere Passwörter und schätzt die Stärke eines Passworts."""
import argparse
import math
import secrets
import string

SONDERZEICHEN = "!#$%&*+-=?@_"


def generieren(laenge=16, sonderzeichen=True):
    """Zufälliges Passwort mit mindestens einem Zeichen aus jeder Zeichengruppe."""
    gruppen = [string.ascii_lowercase, string.ascii_uppercase, string.digits]
    if sonderzeichen:
        gruppen.append(SONDERZEICHEN)
    if laenge < len(gruppen):
        raise ValueError(f"Die Länge muss mindestens {len(gruppen)} sein.")
    # secrets statt random: kryptografisch sicherer Zufall
    zeichen = [secrets.choice(gruppe) for gruppe in gruppen]
    alle = "".join(gruppen)
    zeichen += [secrets.choice(alle) for _ in range(laenge - len(gruppen))]
    secrets.SystemRandom().shuffle(zeichen)
    return "".join(zeichen)


def entropie_bits(passwort):
    """Grobe Schätzung: Länge mal log2 der Größe des genutzten Zeichenvorrats."""
    vorrat = 0
    if any(z.islower() for z in passwort):
        vorrat += 26
    if any(z.isupper() for z in passwort):
        vorrat += 26
    if any(z.isdigit() for z in passwort):
        vorrat += 10
    if any(not z.isalnum() for z in passwort):
        vorrat += 32
    return len(passwort) * math.log2(vorrat) if vorrat else 0.0


def bewerten(passwort):
    bits = entropie_bits(passwort)
    if bits < 40:
        return "schwach"
    if bits < 70:
        return "mittel"
    return "stark"


def main():
    parser = argparse.ArgumentParser(description="Passwörter erzeugen oder prüfen")
    parser.add_argument("--laenge", type=int, default=16)
    parser.add_argument("--anzahl", type=int, default=1)
    parser.add_argument("--ohne-sonderzeichen", action="store_true")
    parser.add_argument("--pruefen", metavar="PASSWORT", help="Stärke eines vorhandenen Passworts schätzen")
    args = parser.parse_args()

    if args.pruefen:
        print(f"{bewerten(args.pruefen)} (ca. {entropie_bits(args.pruefen):.0f} Bit)")
        return
    for _ in range(args.anzahl):
        passwort = generieren(args.laenge, not args.ohne_sonderzeichen)
        print(f"{passwort}   {bewerten(passwort)}, ca. {entropie_bits(passwort):.0f} Bit")


if __name__ == "__main__":
    main()
