
package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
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
    void sauvegarderUneTache() throws IOException {
        Tache tache = new Tache(1, "Tester la sauvegarde");
        Path fichier = dossierTemporaire.resolve("taches.csv");

        PersistanceTaches.sauvegarder(List.of(tache), fichier);

        assertTrue(Files.exists(fichier));
        assertTrue(Files.size(fichier) > 0);
    }

    @Test
    @DisplayName("Créer automatiquement le dossier de sauvegarde")
    void creerDossierSauvegarde() {
        Tache tache = new Tache(1, "Créer un dossier");
        Path fichier = dossierTemporaire.resolve("nouveau/dossier/taches.csv");

        PersistanceTaches.sauvegarder(List.of(tache), fichier);

        assertTrue(Files.exists(fichier));
    }

    @Test
    @DisplayName("Sauvegarder et recharger correctement plusieurs tâches")
    void sauvegarderEtRecharger() {
        Path fichier = dossierTemporaire.resolve("taches.csv");

        Tache premiere = new Tache(1, "Réviser Java");
        premiere.setPriorite(Priorite.ELEVEE);
        premiere.setEcheance(LocalDate.of(2026, 12, 15));
        premiere.setTerminee(true);

        Tache deuxieme = new Tache(2, "Faire les exercices");

        PersistanceTaches.sauvegarder(List.of(premiere, deuxieme), fichier);
        List<Tache> rechargees = PersistanceTaches.charger(fichier);

        assertEquals(2, rechargees.size());

        Tache tacheRechargee = rechargees.get(0);

        assertAll(
                () -> assertEquals(1, tacheRechargee.getId()),
                () -> assertEquals("Réviser Java", tacheRechargee.getTitre()),
                () -> assertEquals(Priorite.ELEVEE, tacheRechargee.getPriorite()),
                () -> assertEquals(LocalDate.of(2026, 12, 15), tacheRechargee.getEcheance()),
                () -> assertTrue(tacheRechargee.isTerminee())
        );

        assertNull(rechargees.get(1).getEcheance());
        assertFalse(rechargees.get(1).isTerminee());
    }

    @Test
    @DisplayName("Retourner une liste vide si le fichier est absent")
    void fichierAbsent() {
        Path fichier = dossierTemporaire.resolve("inexistant.csv");

        List<Tache> resultat = PersistanceTaches.charger(fichier);

        assertNotNull(resultat);
        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Retourner une liste vide si le fichier est vide")
    void fichierVide() throws IOException {
        Path fichier = dossierTemporaire.resolve("vide.csv");
        Files.createFile(fichier);

        List<Tache> resultat = PersistanceTaches.charger(fichier);

        assertTrue(resultat.isEmpty());
    }

    @Test
    @DisplayName("Ignorer les lignes CSV au format invalide")
    void ignorerLigneInvalide() throws IOException {
        Path fichier = dossierTemporaire.resolve("malforme.csv");

        Files.writeString(fichier,
                "ligne invalide\n"
                + "1;Tâche valide;NORMALE;;false\n");

        List<Tache> resultat = PersistanceTaches.charger(fichier);

        assertEquals(1, resultat.size());
        assertEquals("Tâche valide", resultat.get(0).getTitre());
    }

    @Test
    @DisplayName("Ignorer les lignes vides du fichier CSV")
    void ignorerLignesVides() throws IOException {
        Path fichier = dossierTemporaire.resolve("taches-vides.csv");

        Files.writeString(fichier,
                "\n"
                + "1;Tâche valide;NORMALE;;false\n"
                + "\n");

        List<Tache> resultat = PersistanceTaches.charger(fichier);

        assertEquals(1, resultat.size());
        assertEquals("Tâche valide", resultat.get(0).getTitre());
    }
}
