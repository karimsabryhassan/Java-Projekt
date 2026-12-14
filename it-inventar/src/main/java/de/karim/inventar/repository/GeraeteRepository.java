package de.karim.inventar.repository;

import de.karim.inventar.model.Geraet;

import java.util.List;

// Interface fürs Speichern. Der Service kennt nur das hier,
// so kann ich später statt der CSV-Datei auch eine Datenbank nehmen.
public interface GeraeteRepository {

    List<Geraet> ladeAlle();

    void speichereAlle(List<Geraet> geraete);
}
