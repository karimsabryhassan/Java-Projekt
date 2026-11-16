import java.time.LocalDate;

/** Ein Helpdesk-Ticket. */
public class Ticket {

    public enum Prioritaet { HOCH, MITTEL, NIEDRIG }

    public enum Status { OFFEN, IN_ARBEIT, ERLEDIGT }

    private final int id;
    private final String titel;
    private final String melder;
    private final Prioritaet prioritaet;
    private final LocalDate erstellt;
    private Status status;

    public Ticket(int id, String titel, String melder, Prioritaet prioritaet, Status status, LocalDate erstellt) {
        if (titel == null || titel.isBlank() || titel.contains(";")) {
            throw new IllegalArgumentException("Der Titel darf nicht leer sein und kein Semikolon enthalten.");
        }
        if (melder == null || melder.isBlank() || melder.contains(";")) {
            throw new IllegalArgumentException("Der Melder darf nicht leer sein und kein Semikolon enthalten.");
        }
        this.id = id;
        this.titel = titel.trim();
        this.melder = melder.trim();
        this.prioritaet = prioritaet;
        this.status = status;
        this.erstellt = erstellt;
    }

    public int getId() {
        return id;
    }

    public Prioritaet getPrioritaet() {
        return prioritaet;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    /** Eine Zeile für die Speicherdatei. */
    public String alsZeile() {
        return String.join(";", String.valueOf(id), titel, melder, prioritaet.name(), status.name(),
                erstellt.toString());
    }

    public static Ticket ausZeile(String zeile) {
        String[] f = zeile.split(";", -1);
        if (f.length != 6) {
            throw new IllegalArgumentException("Ungültige Zeile: " + zeile);
        }
        return new Ticket(Integer.parseInt(f[0]), f[1], f[2], Prioritaet.valueOf(f[3]), Status.valueOf(f[4]),
                LocalDate.parse(f[5]));
    }

    @Override
    public String toString() {
        return String.format("#%-3d %-8s %-10s %s  %-30s (%s)", id, prioritaet, status, erstellt, titel, melder);
    }
}
