package de.karim.inventar.repository;

import de.karim.inventar.exception.InventarException;
import de.karim.inventar.model.Client;
import de.karim.inventar.model.Geraet;
import de.karim.inventar.model.GeraeteStatus;
import de.karim.inventar.model.GeraeteTyp;
import de.karim.inventar.model.NetzwerkGeraet;
import de.karim.inventar.model.Server;
import de.karim.inventar.netz.IPv4Adresse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsvGeraeteRepositoryTest {

    @TempDir
    Path ordner;

    @Test
    void speichertUndLaedtAlleGeraeteTypen() {
        CsvGeraeteRepository repo = new CsvGeraeteRepository(ordner.resolve("unter/inventar.csv"));
        LocalDate datum = LocalDate.of(2022, 5, 1);
        List<Geraet> original = List.of(
                new Server(1, "srv01", IPv4Adresse.parse("10.0.0.10"), "RZ", GeraeteStatus.AKTIV, datum, "Debian 12", 16),
                new Client(2, "pc01", IPv4Adresse.parse("10.0.0.20"), "Büro", GeraeteStatus.WARTUNG, datum, "Windows 11", "karim"),
                new NetzwerkGeraet(3, GeraeteTyp.SWITCH, "sw01", IPv4Adresse.parse("10.0.0.2"), "RZ", GeraeteStatus.AKTIV, datum, 24, true));

        repo.speichereAlle(original);
        List<Geraet> geladen = repo.ladeAlle();

        assertEquals(3, geladen.size());
        for (int i = 0; i < original.size(); i++) {
            assertEquals(original.get(i).toString(), geladen.get(i).toString());
            assertEquals(original.get(i).getAnschaffungsDatum(), geladen.get(i).getAnschaffungsDatum());
        }
    }

    @Test
    void liefertLeereListeWennDateiFehlt() {
        assertTrue(new CsvGeraeteRepository(ordner.resolve("gibtsnicht.csv")).ladeAlle().isEmpty());
    }

    @Test
    void meldetFehlerhafteZeileMitZeilennummer() throws IOException {
        Path datei = ordner.resolve("kaputt.csv");
        Files.writeString(datei, "id;typ;hostname;ip;standort;status;anschaffung;zusatz1;zusatz2\n1;SERVER;srv01;999.0.0.1;RZ;AKTIV;2022-05-01;Debian;16\n");

        InventarException fehler = assertThrows(InventarException.class,
                () -> new CsvGeraeteRepository(datei).ladeAlle());
        assertTrue(fehler.getMessage().contains("Zeile 2"));
    }
}
