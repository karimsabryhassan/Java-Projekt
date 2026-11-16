import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

/**
 * Kleines Helpdesk-Ticketsystem für die Konsole.
 *
 * Start:  javac *.java
 *         java Main
 */
public class Main {

    public static void main(String[] args) throws IOException {
        TicketSystem system = new TicketSystem(Path.of("tickets.csv"));
        try (Scanner scanner = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n1 Offene Tickets  2 Alle Tickets  3 Neues Ticket  4 Status ändern  0 Ende");
                String auswahl = lies(scanner, "Auswahl");
                try {
                    switch (auswahl) {
                        case "1" -> zeige(system.offene());
                        case "2" -> zeige(system.alle());
                        case "3" -> {
                            String titel = lies(scanner, "Titel");
                            String melder = lies(scanner, "Gemeldet von");
                            Ticket.Prioritaet prio = Ticket.Prioritaet.valueOf(
                                    lies(scanner, "Priorität (HOCH, MITTEL, NIEDRIG)").toUpperCase());
                            System.out.println("Angelegt: " + system.anlegen(titel, melder, prio));
                        }
                        case "4" -> {
                            int id = Integer.parseInt(lies(scanner, "Ticket-ID"));
                            Ticket.Status status = Ticket.Status.valueOf(
                                    lies(scanner, "Status (OFFEN, IN_ARBEIT, ERLEDIGT)").toUpperCase());
                            system.statusSetzen(id, status);
                            System.out.println("Status geändert.");
                        }
                        case "0" -> {
                            return;
                        }
                        default -> System.out.println("Unbekannte Auswahl.");
                    }
                } catch (IllegalArgumentException e) {
                    // deckt auch NumberFormatException und unbekannte Enum-Werte ab
                    System.out.println("Ungültige Eingabe: " + e.getMessage());
                }
            }
        }
    }

    private static void zeige(List<Ticket> tickets) {
        if (tickets.isEmpty()) {
            System.out.println("Keine Tickets.");
        }
        tickets.forEach(System.out::println);
    }

    private static String lies(Scanner scanner, String frage) {
        System.out.print(frage + ": ");
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "0";
    }
}
