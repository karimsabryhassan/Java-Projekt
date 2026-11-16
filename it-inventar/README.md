# IT-Inventar

Konsolenprogramm in Java 17 zur Verwaltung von IT-Geräten (Server, Clients, Switches, Router) mit eingebauten Netzwerk-Werkzeugen. Ohne externe Bibliotheken, nur JUnit 5 für die Tests.

## Funktionen

- Geräte anlegen, anzeigen, suchen, löschen und Status ändern
- Prüfung auf doppelte Hostnamen und IP-Adressen
- Subnetzrechner (CIDR): Netzadresse, Maske, Broadcast, Host-Bereich, Anzahl Hosts
- Geräte eines Subnetzes auflisten und nächste freie IP ermitteln
- Erreichbarkeit prüfen (Ping-ähnlich) und einzelnen TCP-Port testen
- Statistik pro Typ und Status, Austauschkandidaten ab 5 Jahren
- Speicherung als CSV-Datei (`daten/inventar.csv`, Beispieldaten liegen bei)

## Starten

Voraussetzung: JDK 17 oder neuer und Maven.

```bash
mvn package
java -jar target/it-inventar-1.0.0.jar
```

Ohne Maven:

```bash
javac -d out -sourcepath src/main/java src/main/java/de/karim/inventar/Main.java
java -cp out de.karim.inventar.Main
```

Optional kann der Pfad zur CSV-Datei als Argument übergeben werden. Falls Umlaute in der Windows-Konsole falsch aussehen, vorher `chcp 65001` ausführen.

## Tests

```bash
mvn test
```

## Aufbau

```
src/main/java/de/karim/inventar
├── Main.java                 Einstiegspunkt
├── model/                    Geraet (abstrakt), Server, Client, NetzwerkGeraet, Enums
├── netz/                     IPv4Adresse, Subnetz, ErreichbarkeitsPruefer
├── repository/               GeraeteRepository (Interface), CsvGeraeteRepository
├── service/                  InventarService (Fachlogik)
├── ui/                       KonsolenMenue (Ein-/Ausgabe)
└── exception/                InventarException
```

Die Schichten sind getrennt: Das Menü kennt nur den Service, der Service kennt nur das Repository-Interface. Dadurch lässt sich die CSV-Datei später gegen eine Datenbank tauschen, ohne Service oder Menü zu ändern.

## Verwendete Konzepte

- Vererbung, abstrakte Klassen und Polymorphie (`Geraet` und Unterklassen)
- Interfaces und Dependency Injection über den Konstruktor
- Records, Enums, `switch`-Ausdrücke, Textblöcke, Generics
- Streams, Lambdas und `Optional`
- Bit-Operationen für die Subnetzberechnung
- Datei-Ein-/Ausgabe mit `java.nio`, eigene Exception, Unit-Tests mit Test-Double

## Ideen zum Erweitern

- Speicherung in SQLite über JDBC (zweites Repository)
- Export als JSON
- Geräte bearbeiten (Standort, Benutzer)
- Mehrere Ports auf einmal prüfen, Ergebnis als Bericht speichern
