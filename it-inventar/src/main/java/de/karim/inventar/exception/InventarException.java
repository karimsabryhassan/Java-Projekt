package de.karim.inventar.exception;

// eigene Exception, z.B. bei doppelter IP oder falscher Eingabe
public class InventarException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public InventarException(String nachricht) {
        super(nachricht);
    }

    public InventarException(String nachricht, Throwable ursache) {
        super(nachricht, ursache);
    }
}
