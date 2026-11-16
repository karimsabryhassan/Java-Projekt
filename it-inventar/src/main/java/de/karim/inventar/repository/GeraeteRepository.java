package de.karim.inventar.repository;

import de.karim.inventar.model.Geraet;

import java.util.List;

/**
 * Schnittstelle für die Speicherung. Der Service kennt nur dieses Interface,
 * dadurch ließe sich die CSV-Datei später z. B. durch eine Datenbank ersetzen.
 */
public interface GeraeteRepository {

    List<Geraet> ladeAlle();

    void speichereAlle(List<Geraet> geraete);
}
