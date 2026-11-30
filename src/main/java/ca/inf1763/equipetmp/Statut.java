package ca.inf1763.equipetmp;

public enum Statut {
    A_FAIRE("A faire"),
    TERMINEE("Terminee");

    private final String libelle;

    Statut(String libelle) {
        this.libelle = libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}