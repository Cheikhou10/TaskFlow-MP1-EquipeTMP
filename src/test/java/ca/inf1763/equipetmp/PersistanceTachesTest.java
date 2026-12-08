package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PersistanceTachesTest {

    @TempDir
    Path dossierTemporaire;

    @Test
    @DisplayName("Les tâches sauvegardées peuvent être rechargées")
    void testSauvegarderEtRecharger() {
        Path fichier = dossierTemporaire.resolve("taches.csv");

        Tache premiere = new Tache(1, "Réviser Java");
        premiere.setPriorite(Priorite.ELEVEE);
        premiere.setEcheance(LocalDate.of(2026, 12, 15));
        premiere.setTerminee(true);

        Tache deuxieme = new Tache(2, "Faire les exercices");

        List<Tache> taches = List.of(premiere, deuxieme);

        PersistanceTaches.sauvegarder(taches, fichier);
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
    @DisplayName("Le chargement d'un fichier absent retourne une liste vide")
    void testChargerFichierAbsent() {
        Path fichier = dossierTemporaire.resolve("absent.csv");

        List<Tache> rechargees = PersistanceTaches.charger(fichier);

        assertTrue(rechargees.isEmpty());
    }

    @Test
    @DisplayName("Le chargement d'un fichier vide retourne une liste vide")
    void testChargerFichierVide() throws IOException {
        Path fichier = dossierTemporaire.resolve("vide.csv");
        Files.createFile(fichier);

        List<Tache> rechargees = PersistanceTaches.charger(fichier);

        assertTrue(rechargees.isEmpty());
    }

    @Test
    @DisplayName("Les lignes CSV mal formées sont ignorées")
    void testIgnorerLigneInvalide() throws IOException {
        Path fichier = dossierTemporaire.resolve("malforme.csv");

        List<String> lignes = new ArrayList<>();
        lignes.add("ligne invalide");
        lignes.add("1;Réviser Java;Normale;2026-12-15;false");

        Files.write(fichier, lignes);

        List<Tache> rechargees = PersistanceTaches.charger(fichier);

        assertEquals(1, rechargees.size());
        assertEquals("Réviser Java", rechargees.get(0).getTitre());
    }
}
