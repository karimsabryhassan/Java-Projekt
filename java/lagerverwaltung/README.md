# Lagerverwaltung

Kleine Lagerverwaltung für die Konsole. Die Idee kommt von einem Schulprojekt, bei dem wir ein Lagerverwaltungssystem mit Packet Tracer und MySQL geplant haben. Hier habe ich den Teil mit den Artikeln und dem Bestand einfach mal in Java umgesetzt.

## Was es kann

- Artikel anlegen, suchen und löschen
- Ware einlagern und auslagern (man kann nicht mehr auslagern als da ist)
- Artikel mit wenig Bestand anzeigen (unter 5 Stück)
- Gesamtwert vom Lager ausrechnen
- beim Start werden ein paar Beispielartikel geladen

## Starten

In IntelliJ den Ordner `java/lagerverwaltung` öffnen, IntelliJ erkennt das Maven-Projekt dann selbst. Danach `Main.java` öffnen und auf den grünen Pfeil klicken.

Im Terminal (Java 17 und Maven):

```bash
cd java/lagerverwaltung
mvn test
mvn package
java -jar target/lagerverwaltung-1.0.0.jar
```

## Aufbau

- `Artikel` ist ein einzelner Artikel mit Nummer, Name, Preis und Bestand
- `Lager` verwaltet alle Artikel in einer Map, die Artikelnummer ist der Schlüssel
- `Main` ist das Menü
- `LagerTest` enthält die JUnit-Tests

## Was ich noch machen will

- Artikel in einer CSV-Datei oder in MySQL speichern, damit nach dem Beenden nichts weg ist
- Lagerplätze und Kategorien
- vielleicht eine Oberfläche mit JavaFX
