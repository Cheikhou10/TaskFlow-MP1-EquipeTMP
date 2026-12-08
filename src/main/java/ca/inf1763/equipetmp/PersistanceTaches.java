
package ca.inf1763.equipetmp;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PersistanceTaches {
    private static final Logger LOG = LoggerFactory.getLogger(PersistanceTaches.class);

    private static final String FICHIER_CSV = "data/taches.csv";

    // Méthode conservée pour assurer la compatibilité avec le code existant.
    public static void sauvegarder(List<Tache> taches) {
        sauvegarder(taches, FICHIER_CSV);
    }

    // Nouvelle méthode utilisant un chemin configurable.
    public static void sauvegarder(List<Tache> taches, String chemin) {
        File fichier = new File(chemin);
        File dossier = fichier.getParentFile();

        if (dossier != null && !dossier.exists() && !dossier.mkdirs()) {
            LOG.error("Impossible de créer le dossier de sauvegarde.");
            System.out.println("Erreur : impossible de creer le dossier de sauvegarde.");
            return;
        }

        try (PrintWriter writer = new PrintWriter(fichier)) {
            for (Tache tache : taches) {
                String echeance = (tache.getEcheance() == null)
                        ? ""
                        : tache.getEcheance().toString();

                writer.println(
                        tache.getId() + ";" +
                        tache.getTitre() + ";" +
                        tache.getPriorite().toString() + ";" +
                        echeance + ";" +
                        tache.isTerminee());
            }

            System.out.println("Sauvegarde reussie : " + taches.size() + " tache(s).");
            LOG.info("Sauvegarde réussie : {} tâche(s).", taches.size());

        } catch (IOException e) {
            LOG.error("Échec de la sauvegarde des tâches.", e);
            System.out.println("Echec de la sauvegarde : " + e.getMessage());
        }
    }

    // Méthode conservée pour assurer la compatibilité avec le code existant.
    public static List<Tache> charger() {
        return charger(FICHIER_CSV);
    }

    // Nouvelle méthode utilisant un chemin configurable.
    public static List<Tache> charger(String chemin) {
        List<Tache> taches = new ArrayList<>();
        File fichier = new File(chemin);

        if (!fichier.exists()) {
            LOG.info("Aucun fichier de données trouvé. Démarrage avec une liste vide.");
            System.out.println("Aucun fichier de donnees : demarrage avec une liste vide.");
            return taches;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {
            String ligne;

            while ((ligne = reader.readLine()) != null) {
                ligne = ligne.trim();

                if (ligne.isEmpty()) {
                    continue;
                }

                String[] colonnes = ligne.split(";", -1);

                if (colonnes.length < 5) {
                    LOG.warn("Ligne ignorée car son format est invalide.");
                    System.out.println("Ligne ignoree (format invalide) : " + ligne);
                    continue;
                }

                int identifiant = Integer.parseInt(colonnes[0]);
                String titre = colonnes[1];

                Priorite priorite = Priorite.valueOf(
                        colonnes[2].trim().toUpperCase(Locale.ROOT));

                String echeanceTexte = colonnes[3];
                boolean terminee = Boolean.parseBoolean(colonnes[4]);

                Tache tache = new Tache(identifiant, titre);
                tache.setPriorite(priorite);

                if (!echeanceTexte.isEmpty()) {
                    tache.setEcheance(LocalDate.parse(echeanceTexte));
                }

                tache.setTerminee(terminee);
                taches.add(tache);
            }

            System.out.println("Donnees rechargees : " + taches.size() + " tache(s).");
            LOG.info("Chargement réussi : {} tâche(s).", taches.size());

        } catch (Exception e) {
            LOG.error("Impossible de lire le fichier de données.", e);
            System.out.println("Fichier illisible : " + e.getMessage());
        }

        return taches;
    }
}
