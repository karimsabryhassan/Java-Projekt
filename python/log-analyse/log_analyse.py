"""Wertet SSH-Logins aus einer auth.log aus: fehlgeschlagene Versuche pro IP und Benutzer."""
import argparse
import re
from collections import Counter

MUSTER = re.compile(
    r"(?P<art>Failed|Accepted) password for (?:invalid user )?(?P<benutzer>\S+) "
    r"from (?P<ip>\d{1,3}(?:\.\d{1,3}){3})"
)


def auswerten(zeilen):
    """Liefert (fehlversuche_pro_ip, fehlversuche_pro_benutzer, erfolgreiche_logins)."""
    pro_ip, pro_benutzer, erfolgreich = Counter(), Counter(), []
    for zeile in zeilen:
        treffer = MUSTER.search(zeile)
        if not treffer:
            continue
        if treffer["art"] == "Failed":
            pro_ip[treffer["ip"]] += 1
            pro_benutzer[treffer["benutzer"]] += 1
        else:
            erfolgreich.append((treffer["benutzer"], treffer["ip"]))
    return pro_ip, pro_benutzer, erfolgreich


def verdaechtige_ips(pro_ip, schwelle):
    """Alle IPs mit mindestens so vielen Fehlversuchen wie schwelle, die meisten zuerst."""
    return [(ip, anzahl) for ip, anzahl in pro_ip.most_common() if anzahl >= schwelle]


def main():
    parser = argparse.ArgumentParser(description="SSH-Logins aus einer Logdatei auswerten")
    parser.add_argument("datei", help="Pfad zur Logdatei, z. B. beispiel.log")
    parser.add_argument("--schwelle", type=int, default=3, help="ab so vielen Fehlversuchen gilt eine IP als verdächtig")
    parser.add_argument("--top", type=int, default=5, help="Anzahl der angezeigten Benutzernamen")
    args = parser.parse_args()

    with open(args.datei, encoding="utf-8") as f:
        pro_ip, pro_benutzer, erfolgreich = auswerten(f)

    print(f"Fehlversuche gesamt: {sum(pro_ip.values())}")
    print(f"\nVerdächtige IPs (ab {args.schwelle} Fehlversuchen):")
    for ip, anzahl in verdaechtige_ips(pro_ip, args.schwelle):
        print(f"  {ip:<16} {anzahl}")
    print(f"\nTop {args.top} angegriffene Benutzernamen:")
    for benutzer, anzahl in pro_benutzer.most_common(args.top):
        print(f"  {benutzer:<16} {anzahl}")
    print("\nErfolgreiche Logins:")
    for benutzer, ip in erfolgreich:
        print(f"  {benutzer:<16} von {ip}")


if __name__ == "__main__":
    main()
