package de.karim.lager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LagerTest {

    private Lager lager;

    @BeforeEach
    void setUp() {
        lager = new Lager();
        lager.hinzufuegen(new Artikel("A-1", "Maus", 10.0, 10));
        lager.hinzufuegen(new Artikel("A-2", "Tastatur", 25.0, 2));
    }

    @Test
    void einlagernErhoehtBestand() {
        lager.einlagern("A-1", 5);
        assertEquals(15, lager.finden("A-1").orElseThrow().getBestand());
    }

    @Test
    void auslagernVerringertBestand() {
        lager.auslagern("A-1", 4);
        assertEquals(6, lager.finden("A-1").orElseThrow().getBestand());
    }

    @Test
    void auslagernMehrAlsVorhandenWirftFehler() {
        assertThrows(IllegalStateException.class, () -> lager.auslagern("A-2", 3));
    }

    @Test
    void doppelteArtikelnummerWirdAbgelehnt() {
        assertThrows(IllegalArgumentException.class,
                () -> lager.hinzufuegen(new Artikel("A-1", "Doppelt", 1.0, 1)));
    }

    @Test
    void gesamtwertWirdKorrektBerechnet() {
        // 10 x 10.0 + 2 x 25.0 = 150.0
        assertEquals(150.0, lager.gesamtwert(), 0.001);
    }

    @Test
    void niedrigerBestandFindetNurKnappeArtikel() {
        var knapp = lager.niedrigerBestand(5);
        assertEquals(1, knapp.size());
        assertEquals("A-2", knapp.get(0).getArtikelnummer());
    }

    @Test
    void negativerPreisIstNichtErlaubt() {
        assertThrows(IllegalArgumentException.class,
                () -> new Artikel("X", "Test", -1.0, 0));
    }
}
