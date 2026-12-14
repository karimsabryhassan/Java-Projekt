package de.karim.lager;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Verwaltet alle Artikel. Die Artikel liegen in einer Map,
 * Schluessel ist die Artikelnummer (wie ein Primaerschluessel in SQL).
 */
public class Lager {

    private final Map<String, Artikel> artikel = new LinkedHashMap<>();

    public void hinzufuegen(Artikel neuerArtikel) {
        if (artikel.containsKey(neuerArtikel.getArtikelnummer())) {
            throw new IllegalArgumentException(
                    "Artikelnummer " + neuerArtikel.getArtikelnummer() + " gibt es schon.");
        }
        artikel.put(neuerArtikel.getArtikelnummer(), neuerArtikel);
    }

    public Optional<Artikel> finden(String artikelnummer) {
        return Optional.ofNullable(artikel.get(artikelnummer));
    }

    public boolean entfernen(String artikelnummer) {
        return artikel.remove(artikelnummer) != null;
    }

    public void einlagern(String artikelnummer, int menge) {
        holeOderFehler(artikelnummer).einlagern(menge);
    }

    public void auslagern(String artikelnummer, int menge) {
        holeOderFehler(artikelnummer).auslagern(menge);
    }

    /** Alle Artikel, sortiert nach Name. */
    public List<Artikel> alleArtikel() {
        List<Artikel> liste = new ArrayList<>(artikel.values());
        liste.sort(Comparator.comparing(Artikel::getName, String.CASE_INSENSITIVE_ORDER));
        return liste;
    }

    /** Artikel, deren Bestand unter der Mindestmenge liegt. */
    public List<Artikel> niedrigerBestand(int mindestmenge) {
        return artikel.values().stream()
                .filter(a -> a.getBestand() < mindestmenge)
                .sorted(Comparator.comparingInt(Artikel::getBestand))
                .toList();
    }

    /** Gesamtwert aller Artikel im Lager. */
    public double gesamtwert() {
        return artikel.values().stream()
                .mapToDouble(Artikel::getLagerwert)
                .sum();
    }

    public int anzahlArtikel() {
        return artikel.size();
    }

    private Artikel holeOderFehler(String artikelnummer) {
        return finden(artikelnummer).orElseThrow(
                () -> new IllegalArgumentException("Artikel " + artikelnummer + " nicht gefunden."));
    }
}
