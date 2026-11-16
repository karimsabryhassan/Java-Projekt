package de.karim.inventar.service;

import de.karim.inventar.exception.InventarException;
import de.karim.inventar.model.Geraet;
import de.karim.inventar.model.GeraeteStatus;
import de.karim.inventar.model.GeraeteTyp;
import de.karim.inventar.netz.IPv4Adresse;
import de.karim.inventar.netz.Subnetz;
import de.karim.inventar.repository.GeraeteRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Geschäftslogik des Inventars: Anlegen, Suchen, Filtern, Auswerten. */
public class InventarService {

    private final GeraeteRepository repository;
    private final List<Geraet> geraete;

    public InventarService(GeraeteRepository repository) {
        this.repository = repository;
        this.geraete = new ArrayList<>(repository.ladeAlle());
    }

    /** Nächste freie ID (höchste vorhandene + 1). */
    public int naechsteId() {
        return geraete.stream().mapToInt(Geraet::getId).max().orElse(0) + 1;
    }

    public void hinzufuegen(Geraet neu) {
        for (Geraet vorhanden : geraete) {
            if (vorhanden.getId() == neu.getId()) {
                throw new InventarException("Die ID " + neu.getId() + " ist bereits vergeben.");
            }
            if (vorhanden.getHostname().equals(neu.getHostname())) {
                throw new InventarException("Der Hostname " + neu.getHostname() + " ist bereits vergeben.");
            }
            // Ausgemusterte Geräte geben ihre IP wieder frei.
            if (vorhanden.getStatus() != GeraeteStatus.AUSGEMUSTERT
                    && vorhanden.getIpAdresse().equals(neu.getIpAdresse())) {
                throw new InventarException("Die IP " + neu.getIpAdresse() + " wird bereits von "
                        + vorhanden.getHostname() + " verwendet.");
            }
        }
        geraete.add(neu);
        speichern();
    }

    public void entfernen(int id) {
        Geraet geraet = findeNachId(id)
                .orElseThrow(() -> new InventarException("Kein Gerät mit ID " + id + " gefunden."));
        geraete.remove(geraet);
        speichern();
    }

    public void statusAendern(int id, GeraeteStatus neuerStatus) {
        Geraet geraet = findeNachId(id)
                .orElseThrow(() -> new InventarException("Kein Gerät mit ID " + id + " gefunden."));
        geraet.setStatus(neuerStatus);
        speichern();
    }

    public Optional<Geraet> findeNachId(int id) {
        return geraete.stream().filter(g -> g.getId() == id).findFirst();
    }

    public List<Geraet> alle() {
        return geraete.stream().sorted(Comparator.comparingInt(Geraet::getId)).toList();
    }

    /** Sucht in Hostname, IP, Standort und Details (Groß-/Kleinschreibung egal). */
    public List<Geraet> suche(String begriff) {
        String b = begriff.toLowerCase().trim();
        return alle().stream()
                .filter(g -> g.getHostname().contains(b)
                        || g.getIpAdresse().toString().contains(b)
                        || g.getStandort().toLowerCase().contains(b)
                        || g.getDetails().toLowerCase().contains(b))
                .toList();
    }

    public List<Geraet> filterNachStatus(GeraeteStatus status) {
        return alle().stream().filter(g -> g.getStatus() == status).toList();
    }

    public List<Geraet> filterNachTyp(GeraeteTyp typ) {
        return alle().stream().filter(g -> g.getTyp() == typ).toList();
    }

    /** Alle Geräte, deren IP im Subnetz liegt, sortiert nach IP. */
    public List<Geraet> imSubnetz(Subnetz subnetz) {
        return geraete.stream()
                .filter(g -> subnetz.enthaelt(g.getIpAdresse()))
                .sorted(Comparator.comparing(Geraet::getIpAdresse))
                .toList();
    }

    /** Geräte, die am Stichtag mindestens so viele Jahre alt und noch nicht ausgemustert sind. */
    public List<Geraet> austauschKandidaten(int mindestAlterJahre, LocalDate stichtag) {
        return alle().stream()
                .filter(g -> g.getStatus() != GeraeteStatus.AUSGEMUSTERT)
                .filter(g -> g.alterInJahren(stichtag) >= mindestAlterJahre)
                .toList();
    }

    /** Erste freie Host-Adresse im Subnetz, die kein aktives Gerät belegt. */
    public Optional<IPv4Adresse> naechsteFreieIp(Subnetz subnetz) {
        List<Integer> belegt = geraete.stream()
                .filter(g -> g.getStatus() != GeraeteStatus.AUSGEMUSTERT)
                .map(g -> g.getIpAdresse().wert())
                .toList();
        long start = subnetz.getErsterHost().alsLong();
        long ende = subnetz.getLetzterHost().alsLong();
        for (long ip = start; ip <= ende; ip++) {
            if (!belegt.contains((int) ip)) {
                return Optional.of(new IPv4Adresse((int) ip));
            }
        }
        return Optional.empty();
    }

    public Map<GeraeteTyp, Long> anzahlProTyp() {
        Map<GeraeteTyp, Long> ergebnis = new EnumMap<>(GeraeteTyp.class);
        for (GeraeteTyp typ : GeraeteTyp.values()) {
            ergebnis.put(typ, geraete.stream().filter(g -> g.getTyp() == typ).count());
        }
        return ergebnis;
    }

    public Map<GeraeteStatus, Long> anzahlProStatus() {
        Map<GeraeteStatus, Long> ergebnis = new EnumMap<>(GeraeteStatus.class);
        for (GeraeteStatus status : GeraeteStatus.values()) {
            ergebnis.put(status, geraete.stream().filter(g -> g.getStatus() == status).count());
        }
        return ergebnis;
    }

    private void speichern() {
        repository.speichereAlle(alle());
    }
}
