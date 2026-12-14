# IT-Inventar

Konsolenprogramm in Java, mit dem man IT-Geräte verwalten kann (Server, Clients, Switches, Router). Dazu gibt es ein paar Netzwerk-Funktionen, die ich aus der Berufsschule kenne, z.B. einen Subnetzrechner. Außer JUnit für die Tests werden keine Bibliotheken gebraucht.

## Was es kann

- Geräte anlegen, anzeigen, suchen, löschen und den Status ändern
- prüft, ob ein Hostname oder eine IP schon vergeben ist
- Subnetzrechner: aus z.B. `192.168.10.0/24` werden Netzadresse, Maske, Broadcast, erster/letzter Host und Anzahl Hosts
- alle Geräte in einem Subnetz anzeigen und die nächste freie IP finden
- testen, ob ein Gerät erreichbar ist (ähnlich wie Ping) oder ob ein bestimmter Port offen ist
- Statistik nach Typ und Status, Geräte älter als 5 Jahre werden als Austauschkandidaten angezeigt
- gespeichert wird in `daten/inventar.csv`, da liegen auch schon Beispieldaten drin

## Starten

Man braucht JDK 17 (oder neuer) und Maven.

```bash
mvn package
java -jar target/it-inventar-1.0.0.jar
```

Geht auch ohne Maven:

```bash
javac -d out -sourcepath src/main/java src/main/java/de/karim/inventar/Main.java
java -cp out de.karim.inventar.Main
```

Man kann auch einen anderen Pfad zur CSV-Datei als Argument mitgeben. Wenn die Umlaute in der Windows-Konsole kaputt aussehen, vorher `chcp 65001` eingeben.

Tests laufen mit `mvn test`.

## Aufbau

```
src/main/java/de/karim/inventar
├── Main.java          Startpunkt
├── model/             Geraet (abstrakt), Server, Client, NetzwerkGeraet, Enums
├── netz/              IPv4Adresse, Subnetz, ErreichbarkeitsPruefer
├── repository/        Speichern und Laden (Interface + CSV)
├── service/           InventarService, hier ist die eigentliche Logik
├── ui/                KonsolenMenue
└── exception/         InventarException
```

Ich habe das Programm in Schichten aufgeteilt. Das Menü spricht nur mit dem Service und der Service nur mit dem Repository-Interface. Wenn ich später eine Datenbank statt der CSV-Datei nehmen will, muss ich nur ein neues Repository schreiben.

## Was ich dabei gelernt habe

- Vererbung und abstrakte Klassen (`Geraet` mit Unterklassen)
- Interfaces, damit man die Speicherung austauschen kann
- Records, Enums und `switch`-Ausdrücke
- Streams und `Optional`
- Subnetting mit Bit-Operationen statt nur auf Papier
- Dateien lesen und schreiben mit `java.nio`
- Unit-Tests mit JUnit 5

## Ideen für später

- Speicherung in einer Datenbank (SQLite oder MySQL über JDBC)
- Geräte bearbeiten, nicht nur Status ändern
- Export als JSON
- mehrere Ports auf einmal prüfen
