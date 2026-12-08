package ca.inf1763.equipetmp;

public enum Priorite {
    BASSE("Basse"),
    NORMALE("Normale"),
    ELEVEE("Elevee");

    private final String libelle;

    Priorite(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}