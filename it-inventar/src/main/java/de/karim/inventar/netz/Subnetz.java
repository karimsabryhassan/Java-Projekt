package de.karim.inventar.netz;

import de.karim.inventar.exception.InventarException;

/**
 * Ein IPv4-Subnetz in CIDR-Schreibweise, z. B. 192.168.10.0/24.
 * Berechnet Netzadresse, Broadcast, Subnetzmaske und Host-Bereich.
 */
public final class Subnetz {

    private final IPv4Adresse netzAdresse;
    private final int praefix;

    private Subnetz(IPv4Adresse netzAdresse, int praefix) {
        this.netzAdresse = netzAdresse;
        this.praefix = praefix;
    }

    /** Akzeptiert auch Host-Adressen wie "192.168.10.77/24" und rechnet auf die Netzadresse zurück. */
    public static Subnetz parse(String cidr) {
        if (cidr == null || !cidr.contains("/")) {
            throw new InventarException("CIDR-Schreibweise erwartet, z. B. 192.168.10.0/24");
        }
        String[] teile = cidr.trim().split("/", -1);
        if (teile.length != 2) {
            throw new InventarException("Ungültiges Subnetz: " + cidr);
        }
        int praefix;
        try {
            praefix = Integer.parseInt(teile[1]);
        } catch (NumberFormatException e) {
            throw new InventarException("Ungültige Präfixlänge: " + teile[1]);
        }
        if (praefix < 0 || praefix > 32) {
            throw new InventarException("Die Präfixlänge muss zwischen 0 und 32 liegen.");
        }
        IPv4Adresse ip = IPv4Adresse.parse(teile[0]);
        return new Subnetz(new IPv4Adresse(ip.wert() & maskenWert(praefix)), praefix);
    }

    private static int maskenWert(int praefix) {
        // Sonderfall /0: ein Shift um 32 Bit würde in Java nichts verschieben.
        return praefix == 0 ? 0 : -1 << (32 - praefix);
    }

    public IPv4Adresse getNetzAdresse() {
        return netzAdresse;
    }

    public int getPraefix() {
        return praefix;
    }

    public IPv4Adresse getSubnetzMaske() {
        return new IPv4Adresse(maskenWert(praefix));
    }

    public IPv4Adresse getBroadcast() {
        return new IPv4Adresse(netzAdresse.wert() | ~maskenWert(praefix));
    }

    /** Anzahl nutzbarer Host-Adressen. /31 (Punkt-zu-Punkt, RFC 3021) hat 2, /32 hat 1. */
    public long getAnzahlHosts() {
        if (praefix == 32) {
            return 1;
        }
        if (praefix == 31) {
            return 2;
        }
        return (1L << (32 - praefix)) - 2;
    }

    public IPv4Adresse getErsterHost() {
        return praefix >= 31 ? netzAdresse : new IPv4Adresse(netzAdresse.wert() + 1);
    }

    public IPv4Adresse getLetzterHost() {
        return praefix >= 31 ? getBroadcast() : new IPv4Adresse(getBroadcast().wert() - 1);
    }

    public boolean enthaelt(IPv4Adresse ip) {
        return (ip.wert() & maskenWert(praefix)) == netzAdresse.wert();
    }

    public String bericht() {
        return String.format("""
                Netzadresse:   %s/%d
                Subnetzmaske:  %s
                Broadcast:     %s
                Erster Host:   %s
                Letzter Host:  %s
                Nutzbare Hosts: %d""",
                netzAdresse, praefix, getSubnetzMaske(), getBroadcast(),
                getErsterHost(), getLetzterHost(), getAnzahlHosts());
    }

    @Override
    public String toString() {
        return netzAdresse + "/" + praefix;
    }
}
