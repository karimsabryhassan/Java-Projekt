package de.karim.inventar.model;

public enum GeraeteTyp {
    SERVER("Server"),
    CLIENT("Client"),
    SWITCH("Switch"),
    ROUTER("Router");

    private final String anzeigeName;

    GeraeteTyp(String anzeigeName) {
        this.anzeigeName = anzeigeName;
    }

    public String getAnzeigeName() {
        return anzeigeName;
    }
}
