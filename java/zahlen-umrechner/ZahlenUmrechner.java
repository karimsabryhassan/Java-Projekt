import java.util.Scanner;

/**
 * Rechnet Zahlen zwischen Dezimal, Binär, Hexadezimal und Oktal um
 * und zeigt IPv4-Adressen in Binärschreibweise.
 *
 * Start:  java ZahlenUmrechner.java 255 0xFF 0b1010 192.168.1.1
 * Ohne Argumente startet der interaktive Modus.
 */
public class ZahlenUmrechner {

    public static void main(String[] args) {
        if (args.length > 0) {
            for (String eingabe : args) {
                System.out.println(umrechnen(eingabe));
            }
            return;
        }
        try (Scanner scanner = new Scanner(System.in)) {
            System.out.println("Zahl (255, 0xFF, 0b1010, 0o17) oder IPv4-Adresse eingeben, leer = Ende");
            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine()) {
                    break;
                }
                String eingabe = scanner.nextLine().trim();
                if (eingabe.isEmpty()) {
                    break;
                }
                System.out.println(umrechnen(eingabe));
            }
        }
    }

    static String umrechnen(String eingabe) {
        try {
            if (eingabe.contains(".")) {
                return eingabe + " = " + ipBinaer(eingabe);
            }
            long zahl = parse(eingabe);
            return String.format("Dezimal: %d | Binär: %s | Hex: %s | Oktal: %s",
                    zahl, gruppiert(Long.toBinaryString(zahl)),
                    Long.toHexString(zahl).toUpperCase(), Long.toOctalString(zahl));
        } catch (IllegalArgumentException e) {
            return "Ungültige Eingabe: " + eingabe;
        }
    }

    /** Erkennt die Basis am Präfix: 0x = hexadezimal, 0b = binär, 0o = oktal, sonst dezimal. */
    static long parse(String text) {
        String t = text.toLowerCase().replace("_", "");
        long zahl;
        if (t.startsWith("0x")) {
            zahl = Long.parseLong(t.substring(2), 16);
        } else if (t.startsWith("0b")) {
            zahl = Long.parseLong(t.substring(2), 2);
        } else if (t.startsWith("0o")) {
            zahl = Long.parseLong(t.substring(2), 8);
        } else {
            zahl = Long.parseLong(t);
        }
        if (zahl < 0) {
            throw new IllegalArgumentException("Nur positive Zahlen");
        }
        return zahl;
    }

    /** Füllt links mit Nullen auf volle 4er-Gruppen auf: 101010 wird 0010 1010. */
    static String gruppiert(String binaer) {
        int fehlend = (4 - binaer.length() % 4) % 4;
        String voll = "0".repeat(fehlend) + binaer;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < voll.length(); i += 4) {
            if (i > 0) {
                sb.append(' ');
            }
            sb.append(voll, i, i + 4);
        }
        return sb.toString();
    }

    /** 192.168.1.1 wird 11000000.10101000.00000001.00000001 */
    static String ipBinaer(String ip) {
        String[] oktette = ip.split("\\.", -1);
        if (oktette.length != 4) {
            throw new IllegalArgumentException("Keine IPv4-Adresse");
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 4; i++) {
            int wert = Integer.parseInt(oktette[i]);
            if (wert < 0 || wert > 255) {
                throw new IllegalArgumentException("Oktett außerhalb 0-255");
            }
            String bits = Integer.toBinaryString(wert);
            sb.append("0".repeat(8 - bits.length())).append(bits);
            if (i < 3) {
                sb.append('.');
            }
        }
        return sb.toString();
    }
}
