package ca.inf1763.equipetmp;

import java.time.LocalDate;

public class Tache {
    private final int id;
    private final String titre;
    private Priorite priorite;
    private LocalDate echeance;
    private Statut statut;

    public Tache(int id, String titre) {
        this.id = id;
        this.titre = titre;
        this.priorite = Priorite.NORMALE;
        this.echeance = null;
        this.statut = Statut.A_FAIRE;
    }

    public int getId() {
        return id;
    }

    public String getTitre() {
        return titre;
    }

    public Priorite getPriorite() {
        return priorite;
    }

    public void setPriorite(Priorite priorite) {
        this.priorite = priorite;
    }

    public LocalDate getEcheance() {
        return echeance;
    }

    public void setEcheance(LocalDate echeance) {
        this.echeance = echeance;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    public boolean isTerminee() {
        return statut == Statut.TERMINEE;
    }

    public void setTerminee(boolean terminee) {
        this.statut = terminee
                ? Statut.TERMINEE
                : Statut.A_FAIRE;
    }

    @Override
    public String toString() {
        String echeanceTexte = (echeance == null)
                ? "aucune" : echeance.toString();

        return "#" + id + " | " + titre + " | "
                + priorite + " | " + echeanceTexte
                + " | " + statut;
    }
}