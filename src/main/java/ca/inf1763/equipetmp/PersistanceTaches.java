
package ca.inf1763.equipetmp;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PersistanceTaches {
    private static final Logger LOG = LoggerFactory.getLogger(PersistanceTaches.class);

    private static final String FICHIER_CSV = "data/taches.csv";

    // Sauvegarde normale utilisée par l'application.
    public static void sauvegarder(List<Tache> taches) {
        sauvegarder(taches, Paths.get(FICHIER_CSV));
    }

    // Compatibilité avec les méthodes utilisant un chemin String.
    public static void sauvegarder(List<Tache> taches, String chemin) {
        sauvegarder(taches, Paths.get(chemin));
    }

    // Sauvegarde dans un chemin fourni.
    public static void sauvegarder(List<Tache> taches, Path fichier) {
        try {
            Path dossier = fichier.getParent();

            if (dossier != null) {
                Files.createDirectories(dossier);
            }

            try (BufferedWriter writer =
                    Files.newBufferedWriter(fichier, StandardCharsets.UTF_8)) {

                for (Tache tache : taches) {
                    String echeance = (tache.getEcheance() == null)
                            ? ""
                            : tache.getEcheance().toString();

                    writer.write(
                            tache.getId() + ";"
                            + tache.getTitre() + ";"
                            + tache.getPriorite() + ";"
                            + echeance + ";"
                            + tache.isTerminee());

                    writer.newLine();
                }
            }

            System.out.println("Sauvegarde reussie : " + taches.size() + " tache(s).");
            LOG.info("Sauvegarde réussie : {} tâche(s).", taches.size());

        } catch (IOException e) {
            LOG.error("Échec de la sauvegarde des tâches.", e);
            System.out.println("Echec de la sauvegarde : " + e.getMessage());
        }
    }

    // Chargement normal utilisé par l'application.
    public static List<Tache> charger() {
        return charger(Paths.get(FICHIER_CSV));
    }

    // Compatibilité avec les méthodes utilisant un chemin String.
    public static List<Tache> charger(String chemin) {
        return charger(Paths.get(chemin));
    }

    // Chargement depuis un chemin fourni.
    public static List<Tache> charger(Path fichier) {
        List<Tache> taches = new ArrayList<>();

        if (!Files.exists(fichier)) {
            LOG.info("Aucun fichier de données trouvé. Démarrage avec une liste vide.");
            System.out.println("Aucun fichier de donnees : demarrage avec une liste vide.");
            return taches;
        }

        try (BufferedReader reader =
                Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {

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

                try {
                    int identifiant = Integer.parseInt(colonnes[0].trim());
                    String titre = colonnes[1];

                    String prioriteTexte = colonnes[2].trim()
                            .toUpperCase(Locale.ROOT)
                            .replace("É", "E")
                            .replace("È", "E")
                            .replace("Ê", "E")
                            .replace("Ë", "E");

                    Priorite priorite = Priorite.valueOf(prioriteTexte);

                    String echeanceTexte = colonnes[3].trim();
                    boolean terminee = Boolean.parseBoolean(colonnes[4].trim());

                    Tache tache = new Tache(identifiant, titre);
                    tache.setPriorite(priorite);

                    if (!echeanceTexte.isEmpty()) {
                        tache.setEcheance(LocalDate.parse(echeanceTexte));
                    }

                    tache.setTerminee(terminee);
                    taches.add(tache);

                } catch (RuntimeException e) {
                    LOG.warn("Ligne ignorée car elle contient des données invalides : {}", ligne);
                    System.out.println("Ligne ignoree (donnees invalides) : " + ligne);
                }
            }

            System.out.println("Donnees rechargees : " + taches.size() + " tache(s).");
            LOG.info("Chargement réussi : {} tâche(s).", taches.size());

        } catch (IOException e) {
            LOG.error("Impossible de lire le fichier de données.", e);
            System.out.println("Fichier illisible : " + e.getMessage());
        }

        return taches;
    }
}
