package de.karim.inventar.repository;

import de.karim.inventar.exception.InventarException;
import de.karim.inventar.model.Client;
import de.karim.inventar.model.Geraet;
import de.karim.inventar.model.GeraeteStatus;
import de.karim.inventar.model.GeraeteTyp;
import de.karim.inventar.model.NetzwerkGeraet;
import de.karim.inventar.model.Server;
import de.karim.inventar.netz.IPv4Adresse;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Speichert das Inventar als CSV-Datei (Trennzeichen: Semikolon).
 * Spalten: id;typ;hostname;ip;standort;status;anschaffung;zusatz1;zusatz2
 */
public class CsvGeraeteRepository implements GeraeteRepository {

    private static final String KOPFZEILE = "id;typ;hostname;ip;standort;status;anschaffung;zusatz1;zusatz2";
    private static final int SPALTEN = 9;

    private final Path datei;

    public CsvGeraeteRepository(Path datei) {
        this.datei = datei;
    }

    @Override
    public List<Geraet> ladeAlle() {
        List<Geraet> geraete = new ArrayList<>();
        if (!Files.exists(datei)) {
            return geraete;
        }
        List<String> zeilen;
        try {
            zeilen = Files.readAllLines(datei, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new InventarException("Datei konnte nicht gelesen werden: " + datei, e);
        }
        for (int i = 0; i < zeilen.size(); i++) {
            String zeile = zeilen.get(i);
            if (zeile.isBlank() || zeile.startsWith("id;")) {
                continue;
            }
            try {
                geraete.add(ausZeile(zeile));
            } catch (RuntimeException e) {
                throw new InventarException("Fehler in " + datei + ", Zeile " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return geraete;
    }

    @Override
    public void speichereAlle(List<Geraet> geraete) {
        List<String> zeilen = new ArrayList<>();
        zeilen.add(KOPFZEILE);
        for (Geraet geraet : geraete) {
            zeilen.add(zuZeile(geraet));
        }
        try {
            if (datei.getParent() != null) {
                Files.createDirectories(datei.getParent());
            }
            Files.write(datei, zeilen, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new InventarException("Datei konnte nicht geschrieben werden: " + datei, e);
        }
    }

    private String zuZeile(Geraet g) {
        String[] zusatz = g.getZusatzFelder();
        return String.join(";",
                String.valueOf(g.getId()), g.getTyp().name(), g.getHostname(), g.getIpAdresse().toString(),
                g.getStandort(), g.getStatus().name(), g.getAnschaffungsDatum().toString(),
                zusatz[0], zusatz[1]);
    }

    private Geraet ausZeile(String zeile) {
        String[] f = zeile.split(";", -1);
        if (f.length != SPALTEN) {
            throw new InventarException("Erwartet " + SPALTEN + " Spalten, gefunden: " + f.length);
        }
        int id = Integer.parseInt(f[0]);
        GeraeteTyp typ = GeraeteTyp.valueOf(f[1]);
        IPv4Adresse ip = IPv4Adresse.parse(f[3]);
        GeraeteStatus status = GeraeteStatus.valueOf(f[5]);
        LocalDate anschaffung = LocalDate.parse(f[6]);

        return switch (typ) {
            case SERVER -> new Server(id, f[2], ip, f[4], status, anschaffung, f[7], Integer.parseInt(f[8]));
            case CLIENT -> new Client(id, f[2], ip, f[4], status, anschaffung, f[7], f[8]);
            case SWITCH, ROUTER -> new NetzwerkGeraet(id, typ, f[2], ip, f[4], status, anschaffung,
                    Integer.parseInt(f[7]), Boolean.parseBoolean(f[8]));
        };
    }
}
