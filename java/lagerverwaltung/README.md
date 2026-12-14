# Lagerverwaltung (Java)

Eine kleine Lagerverwaltung als Konsolen-App. Entstanden als Übungsprojekt, um Java und objektorientierte Programmierung (OOP) praktisch anzuwenden – angelehnt an mein Schulprojekt zum Lagerverwaltungssystem (Packet Tracer + MySQL). Bewusst schlanker gehalten als [it-inventar](../../it-inventar): alles in drei Klassen, damit die OOP-Grundlagen gut sichtbar sind.

## Funktionen

- Artikel anlegen, suchen und löschen
- Ware ein- und auslagern (mit Prüfung, ob genug Bestand da ist)
- Artikel mit niedrigem Bestand anzeigen
- Gesamtwert des Lagers berechnen
- Beispieldaten werden beim Start geladen

## Aufbau

```
src/
├── main/java/de/karim/lager/
│   ├── Artikel.java   – ein Artikel (Kapselung, Validierung)
│   ├── Lager.java     – verwaltet alle Artikel (Map, Streams)
│   └── Main.java      – Konsolen-Menü
└── test/java/de/karim/lager/
    └── LagerTest.java – Unit-Tests mit JUnit 5
```

## Was ich dabei übe

| Thema | Wo im Code |
|---|---|
| Klassen, Objekte, Konstruktoren | `Artikel` |
| Kapselung (private Attribute, Getter) | `Artikel` |
| Exceptions und Eingabeprüfung | `Artikel`, `Main` |
| Collections (`Map`, `List`) | `Lager` |
| Streams und Lambdas | `Lager.niedrigerBestand()`, `Lager.gesamtwert()` |
| `switch`-Ausdrücke | `Main.starten()` |
| Unit-Tests | `LagerTest` |

## Starten

**In IntelliJ IDEA:** Ordner `java/lagerverwaltung` öffnen → IntelliJ erkennt das Maven-Projekt → `Main.java` öffnen → grünen Pfeil neben `main` klicken.

**Im Terminal** (Java 17 und Maven nötig):

```bash
cd java/lagerverwaltung
mvn test        # Tests ausführen
mvn package     # JAR bauen
java -jar target/lagerverwaltung-1.0.0.jar
```

## Ideen für später

- Daten in einer CSV-Datei oder MySQL-Datenbank speichern (JDBC)
- Kategorien und Lagerorte für Artikel
- Einfache grafische Oberfläche mit JavaFX
