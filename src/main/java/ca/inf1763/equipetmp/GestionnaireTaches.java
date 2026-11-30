package ca.inf1763.equipetmp;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class GestionnaireTaches {
    private static final Logger LOG = LoggerFactory.getLogger(GestionnaireTaches.class);
    private final List<Tache> taches = new ArrayList<>();
    private int prochainId = 1;

    public int ajouterTache(String titre, String priorite) {
        if (titre == null || titre.trim().isEmpty()) {
if (titre == null || titre.trim().isEmpty()) {
    LOG.warn("Tentative d'ajout d'une tâche sans titre.");
    throw new IllegalArgumentException("Le titre est obligatoire et ne peut pas etre vide.");
}
            throw new IllegalArgumentException("Le titre est obligatoire et ne peut pas etre vide.");
        }
        titre = titre.trim();

        if (priorite == null || priorite.trim().isEmpty()) {
            priorite = "Normale";
        }

        String prioriteNormalisee = priorite.trim().toLowerCase(Locale.ROOT);
        prioriteNormalisee = prioriteNormalisee
                .replace("é", "e")
                .replace("è", "e")
                .replace("ê", "e")
                .replace("ë", "e");

        switch (prioriteNormalisee) {
            case "basse":
                priorite = "Basse";
                break;
            case "normale":
                priorite = "Normale";
                break;
            case "elevee":
            case "haute":
                priorite = "Elevee";
                break;
            default:
    LOG.warn("Tentative d'ajout avec une priorité invalide : {}", priorite);
    throw new IllegalArgumentException("Priorite invalide. Choisissez Basse, Normale ou Elevee.");        }

        Tache nouvelleTache = new Tache(prochainId++, titre);
        nouvelleTache.setPriorite(priorite);
        taches.add(nouvelleTache);
LOG.info("Tâche ajoutée avec succès. Identifiant : {}", nouvelleTache.getId());

        return nouvelleTache.getId();
    }

    public void afficherTaches() {
        if (taches.isEmpty()) {
            System.out.println("Aucune tache a afficher.");
            return;
        }
        System.out.println("Liste des taches :");
        for (Tache tache : taches) {
            System.out.println(tache);
        }
    }

    public void marquerTerminee(int id) {
        Tache tacheTrouvee = null;

        for (Tache tache : taches) {
            if (tache.getId() == id) {
                tacheTrouvee = tache;
                break;
            }
        }

        if (tacheTrouvee == null) {
if (tacheTrouvee == null) {
    LOG.warn("Impossible de terminer la tâche : identifiant {} introuvable.", id);
    System.out.println("Erreur : aucune tache ne possede l'identifiant #" + id + ".");
    return;
}
            System.out.println("Erreur : aucune tache ne possede l'identifiant #" + id + ".");
            return;
        }

        if (tacheTrouvee.isTerminee()) {
            System.out.println("La tache #" + id + " est deja terminee.");
            return;
        }

        tacheTrouvee.setTerminee(true);
LOG.warn("La tâche {} est déjà terminée.", id);
        System.out.println("La tache #" + id + " a ete marquee comme terminee.");
    }

    public void modifierPriorite(int id, String priorite) {
        Tache tacheTrouvee = null;
        for (Tache tache : taches) {
            if (tache.getId() == id) {
                tacheTrouvee = tache;
                break;
            }
        }

        if (tacheTrouvee == null) {
LOG.warn("Modification de priorité impossible : tâche {} introuvable.", id);
            System.out.println("Erreur : aucune tache ne possede l'identifiant #" + id + ".");
            return;
        }

        if (priorite == null || !(priorite.equalsIgnoreCase("Basse") || priorite.equalsIgnoreCase("Normale")
                || priorite.equalsIgnoreCase("Elevee"))) {
LOG.warn("Priorité invalide saisie pour la tâche {} : {}", id, priorite);
            System.out.println("Erreur : priorite invalide. Choisissez Basse, Normale ou Elevee.");
            return;
        }

        if (priorite.equalsIgnoreCase("Basse")) {
            priorite = "Basse";
        } else if (priorite.equalsIgnoreCase("Normale")) {
            priorite = "Normale";
        } else {
            priorite = "Elevee";
        }

        tacheTrouvee.setPriorite(priorite);
LOG.info("Priorité de la tâche {} modifiée : {}", id, priorite);

        System.out.println("La priorite de la tache #" + id + " a ete modifiee a " + priorite + ".");
    }

    public void gererEcheance(int id, String date) {
        Tache tacheTrouvee = null;

        for (Tache tache : taches) {
            if (tache.getId() == id) {
                tacheTrouvee = tache;
                break;
            }
        }

        if (tacheTrouvee == null) {
LOG.warn("Gestion de l'échéance impossible : tâche {} introuvable.", id);
            System.out.println("Erreur : aucune tache ne possede l'identifiant #" + id + ".");
            return;
        }

        if (date != null && date.isEmpty()) {
            tacheTrouvee.setEcheance(null);
LOG.info("Échéance retirée pour la tâche {}.", id);
            System.out.println("L'echeance de la tache #" + id + " a ete retiree.");
            return;
        }

        if (date == null || !date.matches("\\d{4}-\\d{2}-\\d{2}")) {
LOG.warn("Format de date invalide pour la tâche {} : {}", id, date);
            System.out.println("Erreur : la date doit etre au format AAAA-MM-JJ.");
            return;
        }

        DateTimeFormatter format = DateTimeFormatter
                .ofPattern("uuuu-MM-dd")
                .withResolverStyle(ResolverStyle.STRICT);

        LocalDate nouvelleDate;

        try {
            nouvelleDate = LocalDate.parse(date, format);
        } catch (DateTimeParseException e) {
LOG.warn("Date invalide pour la tâche {} : {}", id, date);
            System.out.println("Erreur : la date saisie est invalide.");
            return;
        }

        boolean avaitEcheance = tacheTrouvee.getEcheance() != null;
        tacheTrouvee.setEcheance(nouvelleDate);
LOG.info("Échéance définie pour la tâche {} : {}", id, nouvelleDate);

        if (avaitEcheance) {
            System.out.println("L'echeance de la tache #" + id + " a ete modifiee au " + nouvelleDate + ".");
        } else {
            System.out.println("L'echeance de la tache #" + id + " est fixee au " + nouvelleDate + ".");
        }
    }

    // Refactoring A.6 : On délègue la sauvegarde à la classe PersistanceTaches
    public void sauvegarder() {
        PersistanceTaches.sauvegarder(taches);
    }

    // Refactoring A.6 : On délègue le chargement à la classe PersistanceTaches
    public void recharger() {
        List<Tache> tachesChargees = PersistanceTaches.charger();
        this.taches.clear();
        this.taches.addAll(tachesChargees);

        int identifiantMaximum = 0;
        for (Tache t : this.taches) {
            if (t.getId() > identifiantMaximum) {
                identifiantMaximum = t.getId();
            }
        }
        this.prochainId = identifiantMaximum + 1;
    }

    public List<Tache> getTaches() {
        return taches;
    }

    public int getProchainId() {
        return prochainId;
    }

    public void setProchainId(int id) {
        this.prochainId = id;
    }
}