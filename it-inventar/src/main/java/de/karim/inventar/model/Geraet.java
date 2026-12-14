package de.karim.inventar.model;

import de.karim.inventar.exception.InventarException;
import de.karim.inventar.netz.IPv4Adresse;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

// Oberklasse für alle Geräte. Was alle gemeinsam haben steht hier,
// den Rest haben Server, Client und NetzwerkGeraet selbst.
public abstract class Geraet {

    private final int id;
    private final String hostname;
    private final IPv4Adresse ipAdresse;
    private final LocalDate anschaffungsDatum;
    private String standort;
    private GeraeteStatus status;

    protected Geraet(int id, String hostname, IPv4Adresse ipAdresse, String standort,
                     GeraeteStatus status, LocalDate anschaffungsDatum) {
        if (id <= 0) {
            throw new InventarException("Die ID muss größer als 0 sein.");
        }
        this.id = id;
        this.hostname = pruefeText(hostname, "Hostname").toLowerCase();
        this.ipAdresse = Objects.requireNonNull(ipAdresse, "IP-Adresse fehlt");
        this.standort = pruefeText(standort, "Standort");
        this.status = Objects.requireNonNull(status, "Status fehlt");
        this.anschaffungsDatum = Objects.requireNonNull(anschaffungsDatum, "Anschaffungsdatum fehlt");
    }

    // Pflichtfeld prüfen. ; und Zeilenumbruch sind verboten, sonst geht die CSV-Datei kaputt
    protected static String pruefeText(String wert, String feldName) {
        if (wert == null || wert.isBlank()) {
            throw new InventarException(feldName + " darf nicht leer sein.");
        }
        if (wert.contains(";") || wert.contains("\n") || wert.contains("\r")) {
            throw new InventarException(feldName + " darf kein Semikolon und keinen Zeilenumbruch enthalten.");
        }
        return wert.trim();
    }

    public abstract GeraeteTyp getTyp();

    // Zusatzinfos für die Anzeige, je nach Gerät anders
    public abstract String getDetails();

    // die zwei extra Spalten in der CSV (zusatz1 und zusatz2)
    public abstract String[] getZusatzFelder();

    public int alterInJahren(LocalDate stichtag) {
        return Period.between(anschaffungsDatum, stichtag).getYears();
    }

    public int getId() {
        return id;
    }

    public String getHostname() {
        return hostname;
    }

    public IPv4Adresse getIpAdresse() {
        return ipAdresse;
    }

    public LocalDate getAnschaffungsDatum() {
        return anschaffungsDatum;
    }

    public String getStandort() {
        return standort;
    }

    public void setStandort(String standort) {
        this.standort = pruefeText(standort, "Standort");
    }

    public GeraeteStatus getStatus() {
        return status;
    }

    public void setStatus(GeraeteStatus status) {
        this.status = Objects.requireNonNull(status, "Status fehlt");
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Geraet anderes && id == anderes.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return String.format("#%-3d %-7s %-18s %-15s %-14s %-12s %s",
                id, getTyp().getAnzeigeName(), hostname, ipAdresse, standort,
                status.getAnzeigeName(), getDetails());
    }
}
