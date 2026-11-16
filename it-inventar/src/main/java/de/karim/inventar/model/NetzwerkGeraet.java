package de.karim.inventar.model;

import de.karim.inventar.exception.InventarException;
import de.karim.inventar.netz.IPv4Adresse;

import java.time.LocalDate;

/** Switch oder Router. */
public class NetzwerkGeraet extends Geraet {

    private final GeraeteTyp typ;
    private final int anzahlPorts;
    private final boolean managed;

    public NetzwerkGeraet(int id, GeraeteTyp typ, String hostname, IPv4Adresse ipAdresse, String standort,
                          GeraeteStatus status, LocalDate anschaffungsDatum, int anzahlPorts, boolean managed) {
        super(id, hostname, ipAdresse, standort, status, anschaffungsDatum);
        if (typ != GeraeteTyp.SWITCH && typ != GeraeteTyp.ROUTER) {
            throw new InventarException("Ein Netzwerkgerät muss Switch oder Router sein.");
        }
        if (anzahlPorts <= 0) {
            throw new InventarException("Die Port-Anzahl muss größer als 0 sein.");
        }
        this.typ = typ;
        this.anzahlPorts = anzahlPorts;
        this.managed = managed;
    }

    @Override
    public GeraeteTyp getTyp() {
        return typ;
    }

    @Override
    public String getDetails() {
        return anzahlPorts + " Ports, " + (managed ? "managed" : "unmanaged");
    }

    @Override
    public String[] getZusatzFelder() {
        return new String[]{String.valueOf(anzahlPorts), String.valueOf(managed)};
    }

    public int getAnzahlPorts() {
        return anzahlPorts;
    }

    public boolean isManaged() {
        return managed;
    }
}
