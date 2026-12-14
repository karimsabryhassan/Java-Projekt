package de.karim.inventar.netz;

import de.karim.inventar.exception.InventarException;

// IPv4-Adresse, gespeichert als eine 32-Bit-Zahl.
// Damit kann man Netz- und Broadcast-Adresse einfach mit & und | ausrechnen.
public record IPv4Adresse(int wert) implements Comparable<IPv4Adresse> {

    // "192.168.10.5" -> IPv4Adresse
    public static IPv4Adresse parse(String text) {
        if (text == null) {
            throw new InventarException("IP-Adresse fehlt.");
        }
        String[] oktette = text.trim().split("\\.", -1);
        if (oktette.length != 4) {
            throw new InventarException("Ungültige IPv4-Adresse: " + text);
        }
        int wert = 0;
        for (String oktett : oktette) {
            int zahl;
            try {
                zahl = Integer.parseInt(oktett);
            } catch (NumberFormatException e) {
                throw new InventarException("Ungültige IPv4-Adresse: " + text);
            }
            if (zahl < 0 || zahl > 255 || oktett.length() > 3) {
                throw new InventarException("Ungültige IPv4-Adresse: " + text);
            }
            wert = (wert << 8) | zahl;
        }
        return new IPv4Adresse(wert);
    }

    // int hat in Java ein Vorzeichen, deshalb für Vergleiche als long (0 bis 4.294.967.295)
    public long alsLong() {
        return Integer.toUnsignedLong(wert);
    }

    @Override
    public int compareTo(IPv4Adresse andere) {
        return Integer.compareUnsigned(wert, andere.wert);
    }

    @Override
    public String toString() {
        return ((wert >>> 24) & 0xFF) + "." + ((wert >>> 16) & 0xFF) + "."
                + ((wert >>> 8) & 0xFF) + "." + (wert & 0xFF);
    }
}
