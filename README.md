# Karims Programmier-Projekte

Hier sind Karims Programmier-Projekte, dazu eine kleine Übersicht mit Tipps und Befehlen zu Java und Python.

## Projekte

| Projekt | Sprache | Beschreibung |
|---|---|---|
| [it-inventar](it-inventar/) | Java 17 | IT-Inventarverwaltung für die Konsole mit Subnetzrechner, Erreichbarkeitsprüfung und CSV-Speicherung |

## Java – Tipps und Befehle

```bash
java -version                       # installierte Version prüfen
javac Main.java                     # eine Datei kompilieren
java Main                           # kompilierte Klasse starten
java Main.java                      # ab Java 11: direkt starten, ohne javac

mvn compile                         # Maven: kompilieren
mvn test                            # Tests ausführen
mvn package                         # JAR in target/ bauen
mvn clean                           # target/ löschen
java -jar target/programm.jar       # JAR starten
```

- **Namen:** Klassen `GrossGeschrieben`, Methoden und Variablen `kleinGeschrieben`, Konstanten `GROSS_MIT_UNTERSTRICH`.
- **Strings vergleichen** immer mit `a.equals(b)`, nie mit `==`.
- **`final`** für alles, was sich nicht ändern soll.
- **Listen:** `List<String> liste = new ArrayList<>();`, unveränderlich: `List.of("a", "b")`.
- **Dateien und Scanner** mit `try (...) { }` öffnen, dann werden sie automatisch geschlossen.
- **Fehlersuche:** Breakpoint setzen und debuggen statt viele `System.out.println`.

## Python – Tipps und Befehle

```bash
python --version                    # Version prüfen
python skript.py                    # Skript starten
python -m venv .venv                # virtuelle Umgebung anlegen
.venv\Scripts\activate              # aktivieren (Windows)
source .venv/bin/activate           # aktivieren (Linux/macOS)
pip install requests                # Paket installieren
pip freeze > requirements.txt       # Abhängigkeiten festhalten
pip install -r requirements.txt     # Abhängigkeiten installieren
python -m pytest                    # Tests ausführen
```

- **Namen:** Funktionen und Variablen `klein_mit_unterstrich`, Klassen `GrossGeschrieben`.
- **Einrückung** mit 4 Leerzeichen gehört zur Syntax.
- **f-Strings:** `print(f"Hallo {name}")`.
- **Dateien** mit `with open("datei.txt", encoding="utf-8") as f:` öffnen.
- **List Comprehension:** `[x * 2 for x in zahlen if x > 0]`.
- **`if __name__ == "__main__":`** für den Startpunkt eines Skripts.

## Git – das Wichtigste

```bash
git status                          # was hat sich geändert?
git add .                           # alle Änderungen vormerken
git commit -m "Nachricht"           # Commit erstellen
git push                            # zu GitHub hochladen
git pull                            # Änderungen holen
git switch -c feature/name          # neuen Branch anlegen und wechseln
git log --oneline                   # Verlauf kompakt
```
