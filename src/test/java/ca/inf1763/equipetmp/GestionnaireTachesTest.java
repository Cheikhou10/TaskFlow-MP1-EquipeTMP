
package ca.inf1763.equipetmp;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GestionnaireTachesTest {

    private GestionnaireTaches creerGestionnaire() {
        return new GestionnaireTaches("target/test-data/taches-test.csv");
    }

    @Test
    @DisplayName("Ajouter une tâche avec une priorité normale par défaut")
    void devraitAjouterUneTache() {
        // Arrange
        GestionnaireTaches gestionnaire = creerGestionnaire();

        // Act
        int id = gestionnaire.ajouterTache("Faire les tests", null);

        // Assert
        assertEquals(1, id);
        assertEquals(1, gestionnaire.getTaches().size());
        assertEquals("Faire les tests", gestionnaire.getTaches().get(0).getTitre());
        assertEquals(Priorite.NORMALE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Ajouter une tâche avec une priorité élevée accentuée")
    void devraitAccepterUnePrioriteEleveeAccentuee() {
        GestionnaireTaches gestionnaire = creerGestionnaire();

        gestionnaire.ajouterTache("Terminer le projet", "Élevée");

        assertEquals(Priorite.ELEVEE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Refuser un titre vide")
    void devraitRefuserUnTitreVide() {
        GestionnaireTaches gestionnaire = creerGestionnaire();

        assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache("   ", "Normale"));
    }

    @Test
    @DisplayName("Refuser un titre null")
    void devraitRefuserUnTitreNull() {
        GestionnaireTaches gestionnaire = creerGestionnaire();

        assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache(null, "Normale"));
    }

    @Test
    @DisplayName("Refuser une priorité invalide lors de l'ajout")
    void devraitRefuserUnePrioriteInvalide() {
        GestionnaireTaches gestionnaire = creerGestionnaire();

        assertThrows(IllegalArgumentException.class,
                () -> gestionnaire.ajouterTache("Nouvelle tâche", "Urgente"));

        assertTrue(gestionnaire.getTaches().isEmpty());
    }

    @Test
    @DisplayName("Accepter une priorité basse")
    void devraitAccepterUnePrioriteBasse() {
        GestionnaireTaches gestionnaire = creerGestionnaire();

        gestionnaire.ajouterTache("Faire les tests", "Basse");

        assertEquals(Priorite.BASSE,
                gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Accepter le mot haute comme priorité élevée")
    void devraitAccepterPrioriteHaute() {
        GestionnaireTaches gestionnaire = creerGestionnaire();

        gestionnaire.ajouterTache("Faire les tests", "Haute");

        assertEquals(Priorite.ELEVEE,
                gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Marquer une tâche existante comme terminée")
    void devraitMarquerUneTacheCommeTerminee() {
        GestionnaireTaches gestionnaire = creerGestionnaire();
        int id = gestionnaire.ajouterTache("Faire le rapport", "Normale");

        gestionnaire.marquerTerminee(id);

        assertEquals(Statut.TERMINEE, gestionnaire.getTaches().get(0).getStatut());
        assertTrue(gestionnaire.getTaches().get(0).isTerminee());
    }

    @Test
    @DisplayName("Ne pas terminer deux fois la même tâche")
    void neDevraitPasTerminerDeuxFoisUneTache() {
        GestionnaireTaches gestionnaire = creerGestionnaire();
        int id = gestionnaire.ajouterTache("Terminer le projet", "Normale");

        gestionnaire.marquerTerminee(id);
        gestionnaire.marquerTerminee(id);

        assertEquals(Statut.TERMINEE,
                gestionnaire.getTaches().get(0).getStatut());
    }

    @Test
    @DisplayName("Ne pas modifier les tâches avec un identifiant inexistant")
    void neDevraitPasModifierUneTacheInexistante() {
        GestionnaireTaches gestionnaire = creerGestionnaire();
        gestionnaire.ajouterTache("Tâche existante", "Normale");

        gestionnaire.marquerTerminee(99);

        assertEquals(Statut.A_FAIRE, gestionnaire.getTaches().get(0).getStatut());
    }

    @Test
    @DisplayName("Modifier la priorité d'une tâche existante")
    void devraitModifierLaPriorite() {
        GestionnaireTaches gestionnaire = creerGestionnaire();
        int id = gestionnaire.ajouterTache("Préparer le projet", "Normale");

        gestionnaire.modifierPriorite(id, "Elevee");

        assertEquals(Priorite.ELEVEE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Conserver la priorité si la nouvelle priorité est invalide")
    void devraitConserverLaPrioriteSiLaNouvelleEstInvalide() {
        GestionnaireTaches gestionnaire = creerGestionnaire();
        int id = gestionnaire.ajouterTache("Préparer le projet", "Normale");

        gestionnaire.modifierPriorite(id, "Urgente");

        assertEquals(Priorite.NORMALE, gestionnaire.getTaches().get(0).getPriorite());
    }

    @Test
    @DisplayName("Ajouter une échéance avec une date valide")
    void devraitAjouterUneEcheance() {
        GestionnaireTaches gestionnaire = creerGestionnaire();
        int id = gestionnaire.ajouterTache("Terminer le devoir", "Normale");

        gestionnaire.gererEcheance(id, "2026-12-15");

        assertEquals(LocalDate.of(2026, 12, 15),
                gestionnaire.getTaches().get(0).getEcheance());
    }

    @Test
    @DisplayName("Refuser une date invalide")
    void devraitRefuserUneDateInvalide() {
        GestionnaireTaches gestionnaire = creerGestionnaire();
        int id = gestionnaire.ajouterTache("Terminer le devoir", "Normale");

        gestionnaire.gererEcheance(id, "2026-02-30");

        assertEquals(null, gestionnaire.getTaches().get(0).getEcheance());
    }

    @Test
    @DisplayName("Retirer une échéance existante")
    void devraitRetirerUneEcheance() {
        GestionnaireTaches gestionnaire = creerGestionnaire();
        int id = gestionnaire.ajouterTache("Terminer le devoir", "Normale");
        gestionnaire.gererEcheance(id, "2026-12-15");

        gestionnaire.gererEcheance(id, "");

        assertEquals(null, gestionnaire.getTaches().get(0).getEcheance());
    }

    @Test
    @DisplayName("Refuser un chemin de données vide")
    void devraitRefuserUnCheminVide() {
        assertThrows(IllegalArgumentException.class,
                () -> new GestionnaireTaches(" "));
    }
}
