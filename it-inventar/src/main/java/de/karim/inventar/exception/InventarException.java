package de.karim.inventar.exception;

/** Fachlicher Fehler im Inventar (z. B. doppelte IP, ungültige Eingabe). */
public class InventarException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InventarException(String nachricht) {
        super(nachricht);
    }

    public InventarException(String nachricht, Throwable ursache) {
        super(nachricht, ursache);
    }
}
