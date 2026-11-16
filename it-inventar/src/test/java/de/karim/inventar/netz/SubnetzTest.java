package de.karim.inventar.netz;

import de.karim.inventar.exception.InventarException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SubnetzTest {

    @Test
    void berechnetKlassischesSlash24() {
        Subnetz netz = Subnetz.parse("192.168.10.77/24");

        assertEquals("192.168.10.0", netz.getNetzAdresse().toString());
        assertEquals("255.255.255.0", netz.getSubnetzMaske().toString());
        assertEquals("192.168.10.255", netz.getBroadcast().toString());
        assertEquals("192.168.10.1", netz.getErsterHost().toString());
        assertEquals("192.168.10.254", netz.getLetzterHost().toString());
        assertEquals(254, netz.getAnzahlHosts());
    }

    @Test
    void berechnetSlash26MitteImOktett() {
        Subnetz netz = Subnetz.parse("10.0.5.130/26");

        assertEquals("10.0.5.128", netz.getNetzAdresse().toString());
        assertEquals("255.255.255.192", netz.getSubnetzMaske().toString());
        assertEquals("10.0.5.191", netz.getBroadcast().toString());
        assertEquals(62, netz.getAnzahlHosts());
    }

    @Test
    void behandeltSonderfaelle() {
        assertEquals(2, Subnetz.parse("10.0.0.0/31").getAnzahlHosts());
        assertEquals(1, Subnetz.parse("10.0.0.5/32").getAnzahlHosts());
        assertEquals("0.0.0.0", Subnetz.parse("172.16.4.1/0").getNetzAdresse().toString());
        assertEquals("255.255.255.255", Subnetz.parse("200.1.2.3/0").getBroadcast().toString());
    }

    @Test
    void prueftZugehoerigkeit() {
        Subnetz netz = Subnetz.parse("192.168.10.0/24");

        assertTrue(netz.enthaelt(IPv4Adresse.parse("192.168.10.200")));
        assertFalse(netz.enthaelt(IPv4Adresse.parse("192.168.11.1")));
    }

    @Test
    void lehntUngueltigeEingabenAb() {
        assertThrows(InventarException.class, () -> Subnetz.parse("192.168.10.0"));
        assertThrows(InventarException.class, () -> Subnetz.parse("192.168.10.0/33"));
        assertThrows(InventarException.class, () -> Subnetz.parse("192.168.300.0/24"));
        assertThrows(InventarException.class, () -> IPv4Adresse.parse("1.2.3"));
        assertThrows(InventarException.class, () -> IPv4Adresse.parse("a.b.c.d"));
    }
}
