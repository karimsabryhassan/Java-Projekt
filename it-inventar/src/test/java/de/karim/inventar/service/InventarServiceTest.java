package de.karim.inventar.service;

import de.karim.inventar.exception.InventarException;
import de.karim.inventar.model.Client;
import de.karim.inventar.model.Geraet;
import de.karim.inventar.model.GeraeteStatus;
import de.karim.inventar.model.GeraeteTyp;
import de.karim.inventar.model.Server;
import de.karim.inventar.netz.IPv4Adresse;
import de.karim.inventar.netz.Subnetz;
import de.karim.inventar.repository.GeraeteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InventarServiceTest {

    // Fake-Repository, speichert nur im Arbeitsspeicher. So fassen die Tests keine echte Datei an.
    private static class SpeicherRepository implements GeraeteRepository {
        List<Geraet> gespeichert = new ArrayList<>();

        @Override
        public List<Geraet> ladeAlle() {
            return new ArrayList<>(gespeichert);
        }

        @Override
        public void speichereAlle(List<Geraet> geraete) {
            gespeichert = new ArrayList<>(geraete);
        }
    }

    private SpeicherRepository repository;
    private InventarService service;

    private static Server server(int id, String host, String ip, LocalDate datum) {
        return new Server(id, host, IPv4Adresse.parse(ip), "RZ", GeraeteStatus.AKTIV, datum, "Debian 12", 16);
    }

    @BeforeEach
    void vorbereiten() {
        repository = new SpeicherRepository();
        service = new InventarService(repository);
        service.hinzufuegen(server(1, "srv01", "192.168.10.1", LocalDate.of(2018, 1, 1)));
        service.hinzufuegen(server(2, "srv02", "192.168.10.2", LocalDate.of(2024, 1, 1)));
        service.hinzufuegen(new Client(3, "pc01", IPv4Adresse.parse("192.168.20.5"), "Büro",
                GeraeteStatus.AKTIV, LocalDate.of(2023, 6, 1), "Windows 11", "karim"));
    }

    @Test
    void speichertNachJederAenderung() {
        assertEquals(3, repository.gespeichert.size());
        service.entfernen(2);
        assertEquals(2, repository.gespeichert.size());
    }

    @Test
    void vergibtFortlaufendeIds() {
        assertEquals(4, service.naechsteId());
    }

    @Test
    void verhindertDoppelteHostnamenUndIps() {
        assertThrows(InventarException.class,
                () -> service.hinzufuegen(server(4, "SRV01", "192.168.10.99", LocalDate.now())));
        assertThrows(InventarException.class,
                () -> service.hinzufuegen(server(4, "srv04", "192.168.10.1", LocalDate.now())));
    }

    @Test
    void ausgemusterteGeraeteGebenIhreIpFrei() {
        service.statusAendern(1, GeraeteStatus.AUSGEMUSTERT);
        service.hinzufuegen(server(4, "srv04", "192.168.10.1", LocalDate.now()));
        assertEquals(4, service.alle().size());
    }

    @Test
    void suchtUndFiltert() {
        assertEquals(2, service.suche("SRV").size());
        assertEquals(1, service.suche("karim").size());
        assertEquals(2, service.filterNachTyp(GeraeteTyp.SERVER).size());
        assertEquals(3, service.filterNachStatus(GeraeteStatus.AKTIV).size());
    }

    @Test
    void findetGeraeteImSubnetzUndNaechsteFreieIp() {
        Subnetz netz = Subnetz.parse("192.168.10.0/24");

        assertEquals(2, service.imSubnetz(netz).size());
        assertEquals("192.168.10.3", service.naechsteFreieIp(netz).orElseThrow().toString());
        assertTrue(service.naechsteFreieIp(Subnetz.parse("192.168.10.1/32")).isEmpty());
    }

    @Test
    void ermitteltAustauschkandidatenUndStatistik() {
        List<Geraet> alt = service.austauschKandidaten(5, LocalDate.of(2026, 1, 1));

        assertEquals(1, alt.size());
        assertEquals("srv01", alt.get(0).getHostname());
        assertEquals(2L, service.anzahlProTyp().get(GeraeteTyp.SERVER));
        assertEquals(0L, service.anzahlProTyp().get(GeraeteTyp.ROUTER));
    }

    @Test
    void meldetUnbekannteId() {
        assertThrows(InventarException.class, () -> service.entfernen(99));
    }
}
