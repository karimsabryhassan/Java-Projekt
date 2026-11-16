package de.karim.inventar.model;

public enum GeraeteStatus {
    AKTIV("Aktiv"),
    WARTUNG("In Wartung"),
    DEFEKT("Defekt"),
    AUSGEMUSTERT("Ausgemustert");

    private final String anzeigeName;

    GeraeteStatus(String anzeigeName) {
        this.anzeigeName = anzeigeName;
    }

    public String getAnzeigeName() {
        return anzeigeName;
    }
}
