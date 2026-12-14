package de.karim.lager;

import java.util.List;
import java.util.Scanner;

/**
 * Konsolen-Menue fuer die Lagerverwaltung.
 * Starten in IntelliJ: Rechtsklick auf Main -> Run 'Main.main()'.
 */
public class Main {

    private static final int MINDESTMENGE = 5;

    private final Lager lager = new Lager();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new Main().starten();
    }

    private void starten() {
        beispielDatenLaden();
        System.out.println("=== Lagerverwaltung ===");

        boolean laeuft = true;
        while (laeuft) {
            menueAnzeigen();
            String auswahl = scanner.nextLine().trim();
            try {
                switch (auswahl) {
                    case "1" -> artikelAnzeigen(lager.alleArtikel());
                    case "2" -> artikelAnlegen();
                    case "3" -> bestandAendern(true);
                    case "4" -> bestandAendern(false);
                    case "5" -> artikelSuchen();
                    case "6" -> artikelLoeschen();
                    case "7" -> niedrigenBestandAnzeigen();
                    case "8" -> System.out.printf("Gesamtwert des Lagers: %.2f EUR%n", lager.gesamtwert());
                    case "0" -> laeuft = false;
                    default -> System.out.println("Unbekannte Auswahl.");
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Fehler: " + e.getMessage());
            }
        }
        System.out.println("Tschuess!");
    }

    private void menueAnzeigen() {
        System.out.println();
        System.out.println("1) Alle Artikel anzeigen");
        System.out.println("2) Artikel anlegen");
        System.out.println("3) Einlagern");
        System.out.println("4) Auslagern");
        System.out.println("5) Artikel suchen");
        System.out.println("6) Artikel loeschen");
        System.out.println("7) Niedriger Bestand (< " + MINDESTMENGE + ")");
        System.out.println("8) Gesamtwert");
        System.out.println("0) Beenden");
        System.out.print("> ");
    }

    private void artikelAnzeigen(List<Artikel> liste) {
        if (liste.isEmpty()) {
            System.out.println("Keine Artikel vorhanden.");
            return;
        }
        liste.forEach(System.out::println);
    }

    private void artikelAnlegen() {
        String nummer = eingabe("Artikelnummer: ");
        String name = eingabe("Name: ");
        double preis = zahlEingabe("Preis in EUR: ");
        int bestand = (int) zahlEingabe("Anfangsbestand: ");
        lager.hinzufuegen(new Artikel(nummer, name, preis, bestand));
        System.out.println("Artikel angelegt.");
    }

    private void bestandAendern(boolean einlagern) {
        String nummer = eingabe("Artikelnummer: ");
        int menge = (int) zahlEingabe("Menge: ");
        if (einlagern) {
            lager.einlagern(nummer, menge);
        } else {
            lager.auslagern(nummer, menge);
        }
        lager.finden(nummer).ifPresent(a -> System.out.println("Neuer Bestand: " + a.getBestand()));
    }

    private void artikelSuchen() {
        String nummer = eingabe("Artikelnummer: ");
        lager.finden(nummer).ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Nicht gefunden."));
    }

    private void artikelLoeschen() {
        String nummer = eingabe("Artikelnummer: ");
        System.out.println(lager.entfernen(nummer) ? "Geloescht." : "Nicht gefunden.");
    }

    private void niedrigenBestandAnzeigen() {
        artikelAnzeigen(lager.niedrigerBestand(MINDESTMENGE));
    }

    private String eingabe(String text) {
        System.out.print(text);
        return scanner.nextLine().trim();
    }

    private double zahlEingabe(String text) {
        while (true) {
            String wert = eingabe(text).replace(',', '.');
            try {
                return Double.parseDouble(wert);
            } catch (NumberFormatException e) {
                System.out.println("Bitte eine Zahl eingeben.");
            }
        }
    }

    private void beispielDatenLaden() {
        lager.hinzufuegen(new Artikel("A-100", "Netzwerkkabel Cat6 2m", 4.99, 120));
        lager.hinzufuegen(new Artikel("A-200", "Switch 8 Port", 39.90, 12));
        lager.hinzufuegen(new Artikel("A-300", "SSD 1 TB", 69.00, 3));
        lager.hinzufuegen(new Artikel("A-400", "USB-C Dockingstation", 89.50, 7));
    }
}
