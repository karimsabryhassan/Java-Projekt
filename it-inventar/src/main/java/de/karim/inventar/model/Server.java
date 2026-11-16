package de.karim.inventar.model;

import de.karim.inventar.exception.InventarException;
import de.karim.inventar.netz.IPv4Adresse;

import java.time.LocalDate;

public class Server extends Geraet {

    private final String betriebssystem;
    private final int ramGb;

    public Server(int id, String hostname, IPv4Adresse ipAdresse, String standort, GeraeteStatus status,
                  LocalDate anschaffungsDatum, String betriebssystem, int ramGb) {
        super(id, hostname, ipAdresse, standort, status, anschaffungsDatum);
        if (ramGb <= 0) {
            throw new InventarException("RAM muss größer als 0 GB sein.");
        }
        this.betriebssystem = pruefeText(betriebssystem, "Betriebssystem");
        this.ramGb = ramGb;
    }

    @Override
    public GeraeteTyp getTyp() {
        return GeraeteTyp.SERVER;
    }

    @Override
    public String getDetails() {
        return betriebssystem + ", " + ramGb + " GB RAM";
    }

    @Override
    public String[] getZusatzFelder() {
        return new String[]{betriebssystem, String.valueOf(ramGb)};
    }

    public String getBetriebssystem() {
        return betriebssystem;
    }

    public int getRamGb() {
        return ramGb;
    }
}
