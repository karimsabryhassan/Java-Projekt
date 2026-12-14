package de.karim.lager;

import java.util.Objects;

/** Ein Artikel im Lager mit Nummer, Name, Preis und Bestand. */
public class Artikel {

    private final String artikelnummer;
    private final String name;
    private final double preis;
    private int bestand;

    public Artikel(String artikelnummer, String name, double preis, int bestand) {
        if (artikelnummer == null || artikelnummer.isBlank()) {
            throw new IllegalArgumentException("Artikelnummer darf nicht leer sein.");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name darf nicht leer sein.");
        }
        if (preis < 0) {
            throw new IllegalArgumentException("Preis darf nicht negativ sein.");
        }
        if (bestand < 0) {
            throw new IllegalArgumentException("Bestand darf nicht negativ sein.");
        }
        this.artikelnummer = artikelnummer.trim();
        this.name = name.trim();
        this.preis = preis;
        this.bestand = bestand;
    }

    public String getArtikelnummer() {
        return artikelnummer;
    }

    public String getName() {
        return name;
    }

    public double getPreis() {
        return preis;
    }

    public int getBestand() {
        return bestand;
    }

    // Preis * Bestand
    public double getLagerwert() {
        return preis * bestand;
    }

    public void einlagern(int menge) {
        if (menge <= 0) {
            throw new IllegalArgumentException("Menge muss größer als 0 sein.");
        }
        bestand += menge;
    }

    public void auslagern(int menge) {
        if (menge <= 0) {
            throw new IllegalArgumentException("Menge muss größer als 0 sein.");
        }
        if (menge > bestand) {
            throw new IllegalStateException(
                    "Nicht genug Bestand: vorhanden " + bestand + ", angefragt " + menge + ".");
        }
        bestand -= menge;
    }

    @Override
    public String toString() {
        return String.format("%-8s %-22s %8.2f EUR  Bestand: %4d", artikelnummer, name, preis, bestand);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Artikel other)) return false;
        return artikelnummer.equals(other.artikelnummer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(artikelnummer);
    }
}
