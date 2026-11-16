import java.util.Scanner;

/**
 * Berechnet nutzbare Kapazität und Ausfallsicherheit für RAID 0, 1, 5, 6 und 10.
 *
 * Start:  java RaidRechner.java 5 4 2000     (Level, Anzahl Platten, Größe je Platte in GB)
 * Ohne Argumente fragt das Programm die Werte ab.
 */
public class RaidRechner {

    record Ergebnis(int level, int platten, double nutzbarGb, int ausfallsicher, double effizienzProzent) {

        @Override
        public String toString() {
            return String.format(
                    "RAID %d mit %d Platten: %.0f GB nutzbar (%.0f %% Effizienz), verkraftet %s",
                    level, platten, nutzbarGb, effizienzProzent,
                    ausfallsicher == 0 ? "keinen Plattenausfall" : "den Ausfall von " + ausfallsicher + " Platte(n)");
        }
    }

    public static void main(String[] args) {
        try {
            if (args.length == 3) {
                System.out.println(berechnen(Integer.parseInt(args[0]), Integer.parseInt(args[1]),
                        Double.parseDouble(args[2])));
                return;
            }
            try (Scanner scanner = new Scanner(System.in)) {
                System.out.print("RAID-Level (0, 1, 5, 6, 10): ");
                int level = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Anzahl Platten: ");
                int platten = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Größe je Platte in GB: ");
                double groesse = Double.parseDouble(scanner.nextLine().trim());
                System.out.println(berechnen(level, platten, groesse));
            }
        } catch (NumberFormatException e) {
            System.out.println("Bitte nur Zahlen eingeben.");
        } catch (IllegalArgumentException e) {
            System.out.println("Fehler: " + e.getMessage());
        }
    }

    static Ergebnis berechnen(int level, int platten, double groesseGb) {
        if (groesseGb <= 0) {
            throw new IllegalArgumentException("Die Plattengröße muss größer als 0 sein.");
        }
        double nutzbar;
        int ausfallsicher;
        switch (level) {
            case 0 -> {
                mindestens(platten, 2, level);
                nutzbar = platten * groesseGb;
                ausfallsicher = 0;
            }
            case 1 -> {
                mindestens(platten, 2, level);
                nutzbar = groesseGb;              // alle Platten spiegeln dieselben Daten
                ausfallsicher = platten - 1;
            }
            case 5 -> {
                mindestens(platten, 3, level);
                nutzbar = (platten - 1) * groesseGb;   // eine Platte Parität
                ausfallsicher = 1;
            }
            case 6 -> {
                mindestens(platten, 4, level);
                nutzbar = (platten - 2) * groesseGb;   // zwei Platten Parität
                ausfallsicher = 2;
            }
            case 10 -> {
                mindestens(platten, 4, level);
                if (platten % 2 != 0) {
                    throw new IllegalArgumentException("RAID 10 braucht eine gerade Anzahl Platten.");
                }
                nutzbar = platten / 2.0 * groesseGb;
                ausfallsicher = 1;                 // garantiert eine, im besten Fall eine pro Spiegel
            }
            default -> throw new IllegalArgumentException("Unbekanntes RAID-Level: " + level);
        }
        return new Ergebnis(level, platten, nutzbar, ausfallsicher, nutzbar / (platten * groesseGb) * 100);
    }

    private static void mindestens(int platten, int minimum, int level) {
        if (platten < minimum) {
            throw new IllegalArgumentException("RAID " + level + " braucht mindestens " + minimum + " Platten.");
        }
    }
}
