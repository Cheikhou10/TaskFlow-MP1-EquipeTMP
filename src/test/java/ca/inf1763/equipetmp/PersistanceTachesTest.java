
package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PersistanceTachesTest {

    @TempDir
    Path dossierTemporaire;

    @Test
    @DisplayName("Sauvegarder une tâche dans un fichier CSV")
    void sauvegarderUneTache() throws Exception {
        // Arrange
        Tache tache = new Tache(1, "Tester la sauvegarde");
        List<Tache> taches = List.of(tache);
        Path fichier = dossierTemporaire.resolve("taches.csv");

        // Act
        PersistanceTaches.sauvegarder(taches, fichier.toString());

        // Assert
        assertTrue(Files.exists(fichier));
        assertTrue(Files.size(fichier) > 0);
    }

    @Test
    @DisplayName("Créer automatiquement le dossier de sauvegarde")
    void creerDossierSauvegarde() {
        // Arrange
        Tache tache = new Tache(1, "Créer un dossier");
        List<Tache> taches = List.of(tache);
        Path fichier = dossierTemporaire.resolve("nouveau/dossier/taches.csv");

        // Act
        PersistanceTaches.sauvegarder(taches, fichier.toString());

        // Assert
        assertTrue(Files.exists(fichier));
    }

    @Test
    @DisplayName("Recharger correctement les tâches sauvegardées")
    void rechargerTaches() {
        // Arrange
        Tache tache = new Tache(1, "Tâche à recharger");
        tache.setPriorite(Priorite.ELEVEE);
        tache.setEcheance(LocalDate.of(2026, 12, 15));
        tache.setTerminee(true);

        Path fichier = dossierTemporaire.resolve("taches.csv");
        PersistanceTaches.sauvegarder(List.of(tache), fichier.toString());

        // Act
        List<Tache> resultat =
                PersistanceTaches.charger(fichier.toString());

        // Assert
        assertEquals(1, resultat.size());
        assertEquals(1, resultat.get(0).getId());
        assertEquals("Tâche à recharger", resultat.get(0).getTitre());
        assertEquals(Priorite.ELEVEE, resultat.get(0).getPriorite());
        assertEquals(LocalDate.of(2026, 12, 15),
                resultat.get(0).getEcheance());
        assertTrue(resultat.get(0).isTerminee());
    }

    @Test
    @DisplayName("Retourner une liste vide si le fichier est absent")
    void fichierAbsent() {
        // Arrange
        Path fichier = dossierTemporaire.resolve("inexistant.csv");

        // Act
        List<Tache> resultat =
                PersistanceTaches.charger(fichier.toString());

        // Assert
        assertNotNull(resultat);
        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Ignorer les lignes CSV au format invalide")
    void ignorerLigneInvalide() throws Exception {
        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.csv");

        Files.writeString(fichier,
                "ligne invalide\n"
                + "1;Tâche valide;NORMALE;;false\n");

        // Act
        List<Tache> resultat =
                PersistanceTaches.charger(fichier.toString());

        // Assert
        assertEquals(1, resultat.size());
        assertEquals("Tâche valide", resultat.get(0).getTitre());
    }

    @Test
    @DisplayName("Ignorer les lignes vides du fichier CSV")
    void ignorerLignesVides() throws Exception {
        // Arrange
        Path fichier = dossierTemporaire.resolve("taches.csv");

        Files.writeString(fichier,
                "\n"
                + "1;Tâche valide;NORMALE;;false\n"
                + "\n");

        // Act
        List<Tache> resultat =
                PersistanceTaches.charger(fichier.toString());

        // Assert
        assertEquals(1, resultat.size());
        assertEquals("Tâche valide", resultat.get(0).getTitre());
    }
}
