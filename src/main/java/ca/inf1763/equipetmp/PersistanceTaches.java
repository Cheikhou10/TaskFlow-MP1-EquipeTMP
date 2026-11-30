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

    private static final String DOSSIER_DATA = "data";
    private static final String FICHIER_CSV = "data/taches.csv";

    public static void sauvegarder(List<Tache> taches) {
        File dossier = new File(DOSSIER_DATA);
        if (!dossier.exists()) {
            dossier.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(FICHIER_CSV)) {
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

    public static List<Tache> charger() {
        List<Tache> taches = new ArrayList<>();
        File fichier = new File(FICHIER_CSV);

        if (!fichier.exists()) {
            LOG.info("Aucun fichier de données trouvé. Démarrage avec une liste vide.");
            System.out.println("Aucun fichier de donnees : demarrage avec une liste vide.");
            return taches;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fichier))) {
            String ligne;

            while ((ligne = reader.readLine()) != null) {
                ligne = ligne.trim();

                if (ligne.isEmpty())
                    continue;

                String[] colonnes = ligne.split(";", -1);

                if (colonnes.length < 5) {
                    LOG.warn("Ligne ignorée car son format est invalide.");
                    System.out.println("Ligne ignoree (format invalide) : " + ligne);
                    continue;
                }

                int identifiant = Integer.parseInt(colonnes[0]);
                String titre = colonnes[1];

                // --- C'EST ICI QUE FATOU A FAIT SA CORRECTION (B.2) ---
                String prioriteTexte = colonnes[2].trim().toUpperCase(Locale.ROOT);
                // On enlève les accents pour que l'ancien "ÉLEVÉE" redevienne "ELEVEE"
                prioriteTexte = prioriteTexte
                        .replace("É", "E")
                        .replace("È", "E")
                        .replace("Ê", "E")
                        .replace("Ë", "E");

                Priorite priorite = Priorite.valueOf(prioriteTexte);
                // ------------------------------------------------------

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