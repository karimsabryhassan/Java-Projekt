import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Verwaltet die Tickets und speichert sie nach jeder Änderung in einer Textdatei. */
public class TicketSystem {

    private final Path datei;
    private final List<Ticket> tickets = new ArrayList<>();

    public TicketSystem(Path datei) throws IOException {
        this.datei = datei;
        if (Files.exists(datei)) {
            for (String zeile : Files.readAllLines(datei, StandardCharsets.UTF_8)) {
                if (!zeile.isBlank()) {
                    tickets.add(Ticket.ausZeile(zeile));
                }
            }
        }
    }

    public Ticket anlegen(String titel, String melder, Ticket.Prioritaet prioritaet) throws IOException {
        int id = tickets.stream().mapToInt(Ticket::getId).max().orElse(0) + 1;
        Ticket ticket = new Ticket(id, titel, melder, prioritaet, Ticket.Status.OFFEN, LocalDate.now());
        tickets.add(ticket);
        speichern();
        return ticket;
    }

    public void statusSetzen(int id, Ticket.Status status) throws IOException {
        Ticket ticket = tickets.stream().filter(t -> t.getId() == id).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Kein Ticket mit ID " + id));
        ticket.setStatus(status);
        speichern();
    }

    /** Nicht erledigte Tickets, wichtigste zuerst, bei gleicher Priorität das ältere zuerst. */
    public List<Ticket> offene() {
        return tickets.stream()
                .filter(t -> t.getStatus() != Ticket.Status.ERLEDIGT)
                .sorted(Comparator.comparing(Ticket::getPrioritaet).thenComparingInt(Ticket::getId))
                .toList();
    }

    public List<Ticket> alle() {
        return List.copyOf(tickets);
    }

    private void speichern() throws IOException {
        Files.write(datei, tickets.stream().map(Ticket::alsZeile).toList(), StandardCharsets.UTF_8);
    }
}
