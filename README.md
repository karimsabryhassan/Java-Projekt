# Meine Programmier-Projekte

Hier sammle ich, was ich in meiner Ausbildung zum Fachinformatiker für Systemintegration programmiert habe. Größtenteils Java, ein paar Sachen in Python. Die Themen kommen meistens aus der Berufsschule oder aus dem Arbeitsalltag, z.B. Netzwerk, RAID, Logs und Backups.

## Projekte

| Projekt | Sprache | Was es macht |
|---|---|---|
| [it-inventar](it-inventar/) | Java | IT-Geräte verwalten, mit Subnetzrechner, Ping-Test und CSV-Speicherung. Mein größtes Projekt bisher |
| [java/lagerverwaltung](java/lagerverwaltung/) | Java | Artikel anlegen, ein- und auslagern, Lagerwert ausrechnen |
| [java/ticket-system](java/ticket-system/) | Java | Kleines Helpdesk-Ticketsystem, speichert die Tickets in einer Datei |
| [java/raid-rechner](java/raid-rechner/) | Java | Rechnet nutzbaren Speicher und Ausfallsicherheit für RAID 0, 1, 5, 6 und 10 aus |
| [java/zahlen-umrechner](java/zahlen-umrechner/) | Java | Dezimal, Binär, Hex und Oktal umrechnen, IPv4-Adressen in Binär |
| [python/log-analyse](python/log-analyse/) | Python | Sucht in SSH-Logs nach fehlgeschlagenen Logins pro IP und Benutzer |
| [python/backup-tool](python/backup-tool/) | Python | Packt einen Ordner als ZIP mit Datum im Namen und löscht alte Backups |
| [python/passwort-generator](python/passwort-generator/) | Python | Erzeugt Passwörter und schätzt, wie sicher ein Passwort ist |

## Starten

Man braucht Java 17 und Python 3. Für `it-inventar` und `java/lagerverwaltung` zusätzlich Maven, wie die gestartet werden steht in der README im jeweiligen Ordner.

Die kleinen Java-Programme laufen direkt ohne Kompilieren:

```bash
java java/raid-rechner/RaidRechner.java 5 4 2000
java java/zahlen-umrechner/ZahlenUmrechner.java 192.168.1.1
```

Das Ticket-System besteht aus mehreren Dateien, deshalb im Ordner erst `javac *.java` und dann `java Main`.

Python-Tests: in den Projektordner wechseln und `python -m unittest` ausführen.

Bei jedem Push laufen alle Tests automatisch über GitHub Actions (siehe `.github/workflows/tests.yml` und den Reiter "Actions").

## Spickzettel

Befehle, die ich immer wieder nachschlagen muss.

### Java

```bash
java -version                       # installierte Version prüfen
javac Main.java                     # eine Datei kompilieren
java Main                           # kompilierte Klasse starten
java Main.java                      # ab Java 11 direkt starten, ohne javac

mvn compile                         # Maven: kompilieren
mvn test                            # Tests ausführen
mvn package                         # JAR in target/ bauen
mvn clean                           # target/ löschen
java -jar target/programm.jar       # JAR starten
```

- Klassen `GrossGeschrieben`, Methoden und Variablen `kleinGeschrieben`, Konstanten `GROSS_MIT_UNTERSTRICH`
- Strings immer mit `a.equals(b)` vergleichen, nicht mit `==`
- Dateien und Scanner mit `try (...) { }` öffnen, dann werden sie automatisch geschlossen
- Lieber Breakpoint setzen und debuggen als überall `System.out.println`

### Python

```bash
python --version                    # Version prüfen
python skript.py                    # Skript starten
python -m venv .venv                # virtuelle Umgebung anlegen
.venv\Scripts\activate              # aktivieren (Windows)
source .venv/bin/activate           # aktivieren (Linux)
pip install requests                # Paket installieren
pip freeze > requirements.txt       # Abhängigkeiten festhalten
pip install -r requirements.txt     # Abhängigkeiten installieren
python -m unittest                  # Tests ausführen
```

- Funktionen und Variablen `klein_mit_unterstrich`, Klassen `GrossGeschrieben`
- Einrückung mit 4 Leerzeichen gehört zur Syntax
- f-Strings: `print(f"Hallo {name}")`
- Dateien mit `with open("datei.txt", encoding="utf-8") as f:` öffnen
- `if __name__ == "__main__":` als Startpunkt eines Skripts

### Git

```bash
git status                          # was hat sich geändert?
git add .                           # alle Änderungen vormerken
git commit -m "Nachricht"           # Commit erstellen
git push                            # zu GitHub hochladen
git pull                            # Änderungen holen
git switch -c feature/name          # neuen Branch anlegen und wechseln
git log --oneline                   # Verlauf kompakt
```
