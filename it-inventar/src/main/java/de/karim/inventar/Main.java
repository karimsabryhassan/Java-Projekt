package de.karim.inventar;

import de.karim.inventar.exception.InventarException;
import de.karim.inventar.netz.ErreichbarkeitsPruefer;
import de.karim.inventar.repository.CsvGeraeteRepository;
import de.karim.inventar.service.InventarService;
import de.karim.inventar.ui.KonsolenMenue;

import java.nio.file.Path;
import java.util.Scanner;

/**
 * Einstiegspunkt. Optionales Argument: Pfad zur CSV-Datei (Standard: daten/inventar.csv).
 */
public class Main {

    public static void main(String[] args) {
        Path datei = Path.of(args.length > 0 ? args[0] : "daten/inventar.csv");
        try (Scanner scanner = new Scanner(System.in)) {
            InventarService service = new InventarService(new CsvGeraeteRepository(datei));
            System.out.println("Inventar geladen aus: " + datei.toAbsolutePath());
            new KonsolenMenue(service, new ErreichbarkeitsPruefer(1500), scanner).starten();
        } catch (InventarException e) {
            System.err.println("Programm konnte nicht starten: " + e.getMessage());
            System.exit(1);
        }
    }
}
