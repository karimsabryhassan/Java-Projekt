package de.karim.inventar.ui;

import de.karim.inventar.exception.InventarException;
import de.karim.inventar.model.Client;
import de.karim.inventar.model.Geraet;
import de.karim.inventar.model.GeraeteStatus;
import de.karim.inventar.model.GeraeteTyp;
import de.karim.inventar.model.NetzwerkGeraet;
import de.karim.inventar.model.Server;
import de.karim.inventar.netz.ErreichbarkeitsPruefer;
import de.karim.inventar.netz.IPv4Adresse;
import de.karim.inventar.netz.Subnetz;
import de.karim.inventar.service.InventarService;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Textmenü für die Konsole. Enthält nur Ein-/Ausgabe, keine Fachlogik. */
public class KonsolenMenue {

    private final InventarService service;
    private final ErreichbarkeitsPruefer pruefer;
    private final Scanner scanner;

    public KonsolenMenue(InventarService service, ErreichbarkeitsPruefer pruefer, Scanner scanner) {
        this.service = service;
        this.pruefer = pruefer;
        this.scanner = scanner;
    }

    public void starten() {
        boolean laeuft = true;
        while (laeuft) {
            zeigeMenue();
            String auswahl = lies("Auswahl");
            try {
                switch (auswahl) {
                    case "1" -> zeigeListe(service.alle());
                    case "2" -> geraetAnlegen();
                    case "3" -> zeigeListe(service.suche(lies("Suchbegriff")));
                    case "4" -> statusAendern();
                    case "5" -> geraetEntfernen();
                    case "6" -> subnetzRechner();
                    case "7" -> geraeteImSubnetz();
                    case "8" -> erreichbarkeitPruefen();
                    case "9" -> statistik();
                    case "0" -> laeuft = false;
                    default -> System.out.println("Unbekannte Auswahl.");
                }
            } catch (InventarException e) {
                System.out.println("Fehler: " + e.getMessage());
            }
        }
        System.out.println("Auf Wiedersehen.");
    }

    private void zeigeMenue() {
        System.out.println("""

                ===== IT-Inventar =====
                1  Alle Geräte anzeigen
                2  Gerät anlegen
                3  Gerät suchen
                4  Status ändern
                5  Gerät entfernen
                6  Subnetz berechnen
                7  Geräte in einem Subnetz + nächste freie IP
                8  Erreichbarkeit prüfen (Ping / Port)
                9  Statistik und Austauschkandidaten
                0  Beenden""");
    }

    private void zeigeListe(List<Geraet> geraete) {
        if (geraete.isEmpty()) {
            System.out.println("Keine Geräte gefunden.");
            return;
        }
        geraete.forEach(System.out::println);
        System.out.println(geraete.size() + " Gerät(e)");
    }

    private void geraetAnlegen() {
        GeraeteTyp typ = liesEnum("Typ", GeraeteTyp.class);
        int id = service.naechsteId();
        String hostname = lies("Hostname");
        IPv4Adresse ip = IPv4Adresse.parse(lies("IP-Adresse"));
        String standort = lies("Standort");
        LocalDate anschaffung = liesDatum("Anschaffungsdatum (JJJJ-MM-TT, leer = heute)");

        Geraet geraet = switch (typ) {
            case SERVER -> new Server(id, hostname, ip, standort, GeraeteStatus.AKTIV, anschaffung,
                    lies("Betriebssystem"), liesZahl("RAM in GB"));
            case CLIENT -> new Client(id, hostname, ip, standort, GeraeteStatus.AKTIV, anschaffung,
                    lies("Betriebssystem"), lies("Benutzer"));
            case SWITCH, ROUTER -> new NetzwerkGeraet(id, typ, hostname, ip, standort, GeraeteStatus.AKTIV,
                    anschaffung, liesZahl("Anzahl Ports"), lies("Managed? (j/n)").equalsIgnoreCase("j"));
        };
        service.hinzufuegen(geraet);
        System.out.println("Angelegt: " + geraet);
    }

    private void statusAendern() {
        int id = liesZahl("ID");
        service.statusAendern(id, liesEnum("Neuer Status", GeraeteStatus.class));
        System.out.println("Status geändert.");
    }

    private void geraetEntfernen() {
        int id = liesZahl("ID");
        if (lies("Gerät #" + id + " wirklich löschen? (j/n)").equalsIgnoreCase("j")) {
            service.entfernen(id);
            System.out.println("Gelöscht.");
        }
    }

    private void subnetzRechner() {
        System.out.println(Subnetz.parse(lies("Subnetz (z. B. 192.168.10.0/24)")).bericht());
    }

    private void geraeteImSubnetz() {
        Subnetz subnetz = Subnetz.parse(lies("Subnetz (z. B. 192.168.10.0/24)"));
        zeigeListe(service.imSubnetz(subnetz));
        System.out.println("Nächste freie IP: "
                + service.naechsteFreieIp(subnetz).map(IPv4Adresse::toString).orElse("keine"));
    }

    private void erreichbarkeitPruefen() {
        int id = liesZahl("ID");
        Geraet geraet = service.findeNachId(id)
                .orElseThrow(() -> new InventarException("Kein Gerät mit ID " + id + " gefunden."));
        System.out.println(geraet.getHostname() + " (" + geraet.getIpAdresse() + ") ist "
                + (pruefer.istErreichbar(geraet.getIpAdresse()) ? "erreichbar" : "NICHT erreichbar"));
        String port = lies("TCP-Port prüfen (leer = überspringen)");
        if (!port.isBlank()) {
            try {
                int nummer = Integer.parseInt(port);
                System.out.println("Port " + nummer + " ist "
                        + (pruefer.istPortOffen(geraet.getIpAdresse(), nummer) ? "offen" : "geschlossen"));
            } catch (IllegalArgumentException e) {
                System.out.println("Ungültiger Port.");
            }
        }
    }

    private void statistik() {
        System.out.println("--- Geräte pro Typ ---");
        service.anzahlProTyp().forEach((typ, anzahl) ->
                System.out.printf("%-12s %d%n", typ.getAnzeigeName(), anzahl));
        System.out.println("--- Geräte pro Status ---");
        service.anzahlProStatus().forEach((status, anzahl) ->
                System.out.printf("%-12s %d%n", status.getAnzeigeName(), anzahl));
        System.out.println("--- Austauschkandidaten (5 Jahre und älter) ---");
        zeigeListe(service.austauschKandidaten(5, LocalDate.now()));
    }

    // ---------- Eingabe-Hilfsmethoden ----------

    private String lies(String frage) {
        System.out.print(frage + ": ");
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
    }

    private int liesZahl(String frage) {
        try {
            return Integer.parseInt(lies(frage));
        } catch (NumberFormatException e) {
            throw new InventarException("Bitte eine ganze Zahl eingeben.");
        }
    }

    private LocalDate liesDatum(String frage) {
        String eingabe = lies(frage);
        if (eingabe.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(eingabe);
        } catch (DateTimeParseException e) {
            throw new InventarException("Ungültiges Datum, erwartet wird JJJJ-MM-TT.");
        }
    }

    private <E extends Enum<E>> E liesEnum(String frage, Class<E> enumKlasse) {
        E[] werte = enumKlasse.getEnumConstants();
        StringBuilder optionen = new StringBuilder();
        for (int i = 0; i < werte.length; i++) {
            optionen.append(i + 1).append("=").append(werte[i].name()).append(i < werte.length - 1 ? ", " : "");
        }
        int nummer = liesZahl(frage + " (" + optionen + ")");
        if (nummer < 1 || nummer > werte.length) {
            throw new InventarException("Ungültige Auswahl.");
        }
        return werte[nummer - 1];
    }
}
