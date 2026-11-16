package de.karim.inventar.model;

import de.karim.inventar.netz.IPv4Adresse;

import java.time.LocalDate;

public class Client extends Geraet {

    private final String betriebssystem;
    private final String benutzer;

    public Client(int id, String hostname, IPv4Adresse ipAdresse, String standort, GeraeteStatus status,
                  LocalDate anschaffungsDatum, String betriebssystem, String benutzer) {
        super(id, hostname, ipAdresse, standort, status, anschaffungsDatum);
        this.betriebssystem = pruefeText(betriebssystem, "Betriebssystem");
        this.benutzer = pruefeText(benutzer, "Benutzer");
    }

    @Override
    public GeraeteTyp getTyp() {
        return GeraeteTyp.CLIENT;
    }

    @Override
    public String getDetails() {
        return betriebssystem + ", Benutzer: " + benutzer;
    }

    @Override
    public String[] getZusatzFelder() {
        return new String[]{betriebssystem, benutzer};
    }

    public String getBetriebssystem() {
        return betriebssystem;
    }

    public String getBenutzer() {
        return benutzer;
    }
}
